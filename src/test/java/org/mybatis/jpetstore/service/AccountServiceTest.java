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

import java.io.IOException;

import com.google.api.gax.rpc.ApiException;
import com.google.cloud.secretmanager.v1.SecretManagerServiceClient;
import com.google.cloud.secretmanager.v1.SecretVersionName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Account;
import org.mybatis.jpetstore.mapper.AccountMapper;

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
   * Reads the test account password from Google Secret Manager (GCP_PROJECT_ID, TEST_ACCOUNT_PASSWORD_SECRET).
   *
   * @return the secret payload
   */
  private static String readTestAccountPassword() {
    String projectId = System.getenv("GCP_PROJECT_ID");
    String secretId = System.getenv("TEST_ACCOUNT_PASSWORD_SECRET");
    if (projectId == null || secretId == null) {
      throw new IllegalStateException("GCP_PROJECT_ID and TEST_ACCOUNT_PASSWORD_SECRET are not set");
    }
    try (SecretManagerServiceClient client = SecretManagerServiceClient.create()) {
      return client.accessSecretVersion(SecretVersionName.of(projectId, secretId, "latest")).getPayload().getData()
          .toStringUtf8();
    } catch (IOException | ApiException e) {
      throw new IllegalStateException("Could not read the test account password from Secret Manager", e);
    }
  }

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
    String password = readTestAccountPassword();

    // when
    Account expectedAccount = new Account();
    when(accountMapper.getAccountByUsernameAndPassword(username, password)).thenReturn(expectedAccount);
    Account account = accountService.getAccount(username, password);

    // then
    assertThat(account).isSameAs(expectedAccount);
  }

}
