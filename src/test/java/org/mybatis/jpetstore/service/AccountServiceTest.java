/*
 *    Copyright 2010-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package org.mybatis.jpetstore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Account;
import org.mybatis.jpetstore.mapper.AccountMapper;

import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

/**
 * The Class AccountServiceTest.
 */
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

  /** The account mapper. */
  @Mock
  private AccountMapper accountMapper;

  /** The account service. */
  @InjectMocks
  private AccountService accountService;

  /**
   * Should call the mapper to insert an account.
   */
  @Test
  void shouldCallTheMapperToInsertAnAccount() {
    // given
    Account account = new Account();

    // when
    accountService.insertAccount(account);

    // then
    verify(accountMapper).insertAccount(account);
    verify(accountMapper).insertProfile(account);
    verify(accountMapper).insertSignon(account);
  }

  /**
   * Should call the mapper to update an account.
   */
  @Test
  void shouldCallTheMapperToUpdateAnAccount() {
    // given
    Account account = new Account();
    account.setPassword("foo");

    // when
    accountService.updateAccount(account);

    // then
    verify(accountMapper).updateAccount(account);
    verify(accountMapper).updateProfile(account);
    verify(accountMapper).updateSignon(account);
  }

  /**
   * Should not call the mapper to update signon when password is null.
   */
  @Test
  void shouldNotCallTheMapperToUpdateSignonWhenPasswordIsNull() {
    // given
    Account account = new Account();
    account.setPassword(null);

    // when
    accountService.updateAccount(account);

    // then
    verify(accountMapper).updateAccount(account);
    verify(accountMapper).updateProfile(account);
    verify(accountMapper, never()).updateSignon(account);
  }

  /**
   * Should not call the mapper to update signon when password is empty.
   */
  @Test
  void shouldNotCallTheMapperToUpdateSignonWhenPasswordIsEmpty() {
    // given
    Account account = new Account();
    account.setPassword("");

    // when
    accountService.updateAccount(account);

    // then
    verify(accountMapper).updateAccount(account);
    verify(accountMapper).updateProfile(account);
    verify(accountMapper, never()).updateSignon(account);
  }

  /**
   * Should call the mapper to get account an username.
   */
  @Test
  void shouldCallTheMapperToGetAccountAnUsername() {
    // given
    String username = "bar";
    Account expectedAccount = new Account();
    when(accountMapper.getAccountByUsername(username)).thenReturn(expectedAccount);

    // when
    Account account = accountService.getAccount(username);

    // then
    assertThat(account).isSameAs(expectedAccount);
  }

  /**
   * Should call the mapper to get account an username and password.
   */
  @Test
  void shouldCallTheMapperToGetAccountAnUsernameAndPassword() {
    // given
    String username = "bar";
    String password = getSecretPassword();

    // when
    Account expectedAccount = new Account();
    when(accountMapper.getAccountByUsernameAndPassword(username, password)).thenReturn(expectedAccount);
    Account account = accountService.getAccount(username, password);

    // then
    assertThat(account).isSameAs(expectedAccount);
  }

  /**
   * Reads the password for the bar account from AWS Secrets Manager. The secret named by the DB_SECRET_NAME environment
   * variable holds a JSON object with a "password" entry. The value is never logged.
   */
  private String getSecretPassword() {
    try {
      String secretName = System.getenv("DB_SECRET_NAME");
      if (secretName == null || secretName.isBlank()) {
        return null;
      }
      SecretsManagerClient secretsClient = SecretsManagerClient.create();
      try {
        GetSecretValueResponse response = secretsClient
            .getSecretValue(GetSecretValueRequest.builder().secretId(secretName).build());
        JsonNode secretJson = new ObjectMapper().readTree(response.secretString());
        JsonNode passwordNode = secretJson.get("password");
        return passwordNode == null ? null : passwordNode.asText();
      } finally {
        secretsClient.close();
      }
    } catch (SdkException | com.fasterxml.jackson.core.JsonProcessingException e) {
      return null;
    }
  }
}
