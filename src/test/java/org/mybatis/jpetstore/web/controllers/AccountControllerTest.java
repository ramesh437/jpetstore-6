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
package org.mybatis.jpetstore.web.controllers;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Account;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.service.AccountService;
import org.mybatis.jpetstore.service.CatalogService;
import org.springframework.ui.Model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AccountController}.
 */
@ExtendWith(MockitoExtension.class)
class AccountControllerTest {

  @Mock
  private AccountService accountService;

  @Mock
  private CatalogService catalogService;

  @Mock
  private HttpSession session;

  @Mock
  private Model model;

  @InjectMocks
  private AccountController accountController;

  private Account account;

  @BeforeEach
  void setUp() {
    account = new Account();
    account.setUsername("testuser");
    account.setPassword("password");
    account.setFirstName("Test");
    account.setLastName("User");
    account.setFavouriteCategoryId("FISH");
  }

  @Test
  void testSignonForm_returnsSignonView() {
    String view = accountController.signonForm();
    assertThat(view).isEqualTo("account/SignonForm");
  }

  @Test
  void testSignon_validCredentials_redirectsToCatalog() {
    when(accountService.getAccount("testuser", "password")).thenReturn(account);
    when(catalogService.getProductListByCategory("FISH")).thenReturn(Collections.emptyList());

    String view = accountController.signon("testuser", "password", session, model);

    assertThat(view).isEqualTo("redirect:/catalog");
    verify(session).setAttribute(eq("accountBean"), any(AccountController.AccountSession.class));
  }

  @Test
  void testSignon_invalidCredentials_returnsSignonView() {
    when(accountService.getAccount("testuser", "wrongpass")).thenReturn(null);

    String view = accountController.signon("testuser", "wrongpass", session, model);

    assertThat(view).isEqualTo("account/SignonForm");
    verify(model).addAttribute(eq("message"), anyString());
  }

  @Test
  void testSignon_clearsPassword() {
    when(accountService.getAccount("testuser", "password")).thenReturn(account);
    when(catalogService.getProductListByCategory("FISH")).thenReturn(Collections.emptyList());

    accountController.signon("testuser", "password", session, model);

    assertThat(account.getPassword()).isNull();
  }

  @Test
  void testSignoff_invalidatesSessionAndRedirects() {
    String view = accountController.signoff(session);
    assertThat(view).isEqualTo("redirect:/catalog");
    verify(session).invalidate();
  }

  @Test
  void testNewAccountForm_addsAttributesAndReturnsView() {
    String view = accountController.newAccountForm(model);
    assertThat(view).isEqualTo("account/NewAccountForm");
    verify(model).addAttribute(eq("languages"), anyList());
    verify(model).addAttribute(eq("categories"), anyList());
    verify(model).addAttribute(eq("account"), any(Account.class));
  }

  @Test
  void testNewAccount_insertsAndRedirects() {
    doNothing().when(accountService).insertAccount(account);
    String view = accountController.newAccount(account);
    assertThat(view).isEqualTo("redirect:/catalog");
    verify(accountService).insertAccount(account);
  }

  @Test
  void testEditAccountForm_withSession_addsAccountToModel() {
    AccountController.AccountSession accountSession = new AccountController.AccountSession(account, Collections.emptyList(), true);
    when(session.getAttribute("accountBean")).thenReturn(accountSession);

    String view = accountController.editAccountForm(session, model);

    assertThat(view).isEqualTo("account/EditAccountForm");
    verify(model).addAttribute(eq("account"), eq(account));
  }

  @Test
  void testEditAccountForm_withoutSession_returnsEditView() {
    when(session.getAttribute("accountBean")).thenReturn(null);
    String view = accountController.editAccountForm(session, model);
    assertThat(view).isEqualTo("account/EditAccountForm");
    verify(model, never()).addAttribute(eq("account"), any(Account.class));
  }

  @Test
  void testEditAccount_updatesAndRedirects() {
    Account updatedAccount = new Account();
    updatedAccount.setUsername("testuser");
    updatedAccount.setFavouriteCategoryId("DOGS");

    doNothing().when(accountService).updateAccount(account);
    when(accountService.getAccount("testuser")).thenReturn(updatedAccount);
    when(catalogService.getProductListByCategory("DOGS")).thenReturn(Collections.emptyList());

    String view = accountController.editAccount(account, session);

    assertThat(view).isEqualTo("redirect:/account/edit");
    verify(accountService).updateAccount(account);
    verify(accountService).getAccount("testuser");
    verify(session).setAttribute(eq("accountBean"), any(AccountController.AccountSession.class));
  }

  // AccountSession inner class tests
  @Test
  void testAccountSession_isAuthenticated_withValidAccount() {
    AccountController.AccountSession accountSession = new AccountController.AccountSession(account, Collections.emptyList(), true);
    assertThat(accountSession.isAuthenticated()).isTrue();
  }

  @Test
  void testAccountSession_isAuthenticated_withNullAccount() {
    AccountController.AccountSession accountSession = new AccountController.AccountSession(null, Collections.emptyList(), true);
    assertThat(accountSession.isAuthenticated()).isFalse();
  }

  @Test
  void testAccountSession_isAuthenticated_withNullUsername() {
    Account noUsername = new Account();
    AccountController.AccountSession accountSession = new AccountController.AccountSession(noUsername, Collections.emptyList(), true);
    assertThat(accountSession.isAuthenticated()).isFalse();
  }

  @Test
  void testAccountSession_isAuthenticated_notAuthenticated() {
    AccountController.AccountSession accountSession = new AccountController.AccountSession(account, Collections.emptyList(), false);
    assertThat(accountSession.isAuthenticated()).isFalse();
  }

  @Test
  void testAccountSession_getAccount_returnsAccount() {
    AccountController.AccountSession accountSession = new AccountController.AccountSession(account, Collections.emptyList(), true);
    assertThat(accountSession.getAccount()).isEqualTo(account);
  }

  @Test
  void testAccountSession_getMyList_returnsList() {
    List<Product> products = Arrays.asList(new Product());
    AccountController.AccountSession accountSession = new AccountController.AccountSession(account, products, true);
    assertThat(accountSession.getMyList()).hasSize(1);
  }
}
