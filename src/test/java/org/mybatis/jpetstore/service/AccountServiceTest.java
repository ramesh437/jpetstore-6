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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Account;
import org.mybatis.jpetstore.mapper.AccountMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AccountService}.
 */
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

  @Mock
  private AccountMapper accountMapper;

  @InjectMocks
  private AccountService accountService;

  private Account account;

  @BeforeEach
  void setUp() {
    account = new Account();
    account.setUsername("testuser");
    account.setPassword("password123");
    account.setEmail("test@example.com");
    account.setFirstName("Test");
    account.setLastName("User");
  }

  @Test
  void testGetAccount_byUsername_returnsAccount() {
    when(accountMapper.getAccountByUsername("testuser")).thenReturn(account);
    Account result = accountService.getAccount("testuser");
    assertThat(result).isNotNull();
    assertThat(result.getUsername()).isEqualTo("testuser");
    verify(accountMapper, times(1)).getAccountByUsername("testuser");
  }

  @Test
  void testGetAccount_byUsername_notFound_returnsNull() {
    when(accountMapper.getAccountByUsername("unknown")).thenReturn(null);
    Account result = accountService.getAccount("unknown");
    assertThat(result).isNull();
    verify(accountMapper, times(1)).getAccountByUsername("unknown");
  }

  @Test
  void testGetAccount_byUsernameAndPassword_returnsAccount() {
    when(accountMapper.getAccountByUsernameAndPassword("testuser", "password123")).thenReturn(account);
    Account result = accountService.getAccount("testuser", "password123");
    assertThat(result).isNotNull();
    assertThat(result.getUsername()).isEqualTo("testuser");
    verify(accountMapper, times(1)).getAccountByUsernameAndPassword("testuser", "password123");
  }

  @Test
  void testGetAccount_byUsernameAndPassword_wrongPassword_returnsNull() {
    when(accountMapper.getAccountByUsernameAndPassword("testuser", "wrongpass")).thenReturn(null);
    Account result = accountService.getAccount("testuser", "wrongpass");
    assertThat(result).isNull();
    verify(accountMapper, times(1)).getAccountByUsernameAndPassword("testuser", "wrongpass");
  }

  @Test
  void testInsertAccount_callsAllMapperMethods() {
    doNothing().when(accountMapper).insertAccount(account);
    doNothing().when(accountMapper).insertProfile(account);
    doNothing().when(accountMapper).insertSignon(account);

    accountService.insertAccount(account);

    verify(accountMapper, times(1)).insertAccount(account);
    verify(accountMapper, times(1)).insertProfile(account);
    verify(accountMapper, times(1)).insertSignon(account);
  }

  @Test
  void testUpdateAccount_withNonEmptyPassword_callsUpdateSignon() {
    account.setPassword("newpassword");
    doNothing().when(accountMapper).updateAccount(account);
    doNothing().when(accountMapper).updateProfile(account);
    doNothing().when(accountMapper).updateSignon(account);

    accountService.updateAccount(account);

    verify(accountMapper, times(1)).updateAccount(account);
    verify(accountMapper, times(1)).updateProfile(account);
    verify(accountMapper, times(1)).updateSignon(account);
  }

  @Test
  void testUpdateAccount_withEmptyPassword_doesNotCallUpdateSignon() {
    account.setPassword("");
    doNothing().when(accountMapper).updateAccount(account);
    doNothing().when(accountMapper).updateProfile(account);

    accountService.updateAccount(account);

    verify(accountMapper, times(1)).updateAccount(account);
    verify(accountMapper, times(1)).updateProfile(account);
    verify(accountMapper, never()).updateSignon(account);
  }

  @Test
  void testUpdateAccount_withNullPassword_doesNotCallUpdateSignon() {
    account.setPassword(null);
    doNothing().when(accountMapper).updateAccount(account);
    doNothing().when(accountMapper).updateProfile(account);

    accountService.updateAccount(account);

    verify(accountMapper, times(1)).updateAccount(account);
    verify(accountMapper, times(1)).updateProfile(account);
    verify(accountMapper, never()).updateSignon(account);
  }

  @Test
  void testGetAccount_byUsername_callsMapperOnce() {
    when(accountMapper.getAccountByUsername("user1")).thenReturn(account);
    accountService.getAccount("user1");
    verify(accountMapper, times(1)).getAccountByUsername("user1");
  }

  @Test
  void testInsertAccount_verifyNoExtraInteractions() {
    doNothing().when(accountMapper).insertAccount(account);
    doNothing().when(accountMapper).insertProfile(account);
    doNothing().when(accountMapper).insertSignon(account);

    accountService.insertAccount(account);

    verifyNoMoreInteractions(accountMapper);
  }
}
