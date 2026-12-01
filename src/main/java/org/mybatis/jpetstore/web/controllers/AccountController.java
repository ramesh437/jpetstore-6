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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.mybatis.jpetstore.domain.Account;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.service.AccountService;
import org.mybatis.jpetstore.service.CatalogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * The Class AccountController.
 *
 * <p>Session management is externalized to Amazon ElastiCache (Redis) via Spring Session.
 * The {@link HttpSession} interface is used as normal; Spring Session transparently
 * stores and retrieves session data from Redis, enabling stateless, horizontally-scalable
 * container deployments on EKS without sticky sessions.
 *
 * <p>Required configuration:
 * <ul>
 *   <li>spring-session-data-redis dependency in pom.xml</li>
 *   <li>{@link org.mybatis.jpetstore.web.configuration.RedisSessionConfig} bean</li>
 *   <li>springSessionRepositoryFilter registered in web.xml</li>
 *   <li>REDIS_HOST / REDIS_PORT environment variables pointing to ElastiCache endpoint</li>
 * </ul>
 */
@Controller
@RequestMapping("/account")
public class AccountController {

  /** The signon view. */
  private static final String SIGNON_VIEW = "account/SignonForm";
  /** The new account view. */
  private static final String NEW_ACCOUNT_VIEW = "account/NewAccountForm";
  /** The edit account view. */
  private static final String EDIT_ACCOUNT_VIEW = "account/EditAccountForm";

  /** The language list. */
  private static final List<String> LANGUAGE_LIST = Collections.unmodifiableList(Arrays.asList("english", "japanese"));
  /** The category list. */
  private static final List<String> CATEGORY_LIST = Collections
      .unmodifiableList(Arrays.asList("FISH", "DOGS", "REPTILES", "CATS", "BIRDS"));

  /** The account service. */
  @Autowired
  private AccountService accountService;
  /** The catalog service. */
  @Autowired
  private CatalogService catalogService;

  /**
   * Signon form.
   *
   * @return the string
   */
  @GetMapping({ "", "/" })
  public String signonForm() {
    return SIGNON_VIEW;
  }

  /**
   * Signon.
   *
   * <p>Stores account data in the externalized Redis-backed session via Spring Session.
   * The {@link HttpSession} parameter is injected by Spring MVC; Spring Session
   * intercepts all session operations and delegates to the configured Redis store
   * (Amazon ElastiCache), ensuring session data survives container restarts and is
   * shared across all horizontal replicas.
   *
   * @param username
   *          the username
   * @param password
   *          the password
   * @param session
   *          the Redis-backed HttpSession (managed by Spring Session + ElastiCache)
   * @param model
   *          the model
   *
   * @return the string
   */
  @PostMapping("/signon")
  public String signon(@RequestParam("username") String username, @RequestParam("password") String password,
      HttpSession session, Model model) {
    Account account = accountService.getAccount(username, password);
    if (account == null) {
      model.addAttribute("message", "Invalid username or password.  Signon failed.");
      return SIGNON_VIEW;
    }
    account.setPassword(null);
    List<Product> myList = catalogService.getProductListByCategory(account.getFavouriteCategoryId());
    // Session attribute stored in Amazon ElastiCache (Redis) via Spring Session
    session.setAttribute("accountBean", new AccountSession(account, myList, true));
    return "redirect:/catalog";
  }

  /**
   * Signoff.
   *
   * <p>Invalidates the Redis-backed session via Spring Session, removing all session
   * data from Amazon ElastiCache.
   *
   * @param session
   *          the Redis-backed HttpSession (managed by Spring Session + ElastiCache)
   *
   * @return the string
   */
  @GetMapping("/signoff")
  public String signoff(HttpSession session) {
    // Invalidates the Redis-backed session in Amazon ElastiCache via Spring Session
    session.invalidate();
    return "redirect:/catalog";
  }

  /**
   * New account form.
   *
   * @param model
   *          the model
   *
   * @return the string
   */
  @GetMapping("/new")
  public String newAccountForm(Model model) {
    model.addAttribute("languages", LANGUAGE_LIST);
    model.addAttribute("categories", CATEGORY_LIST);
    model.addAttribute("account", new Account());
    return NEW_ACCOUNT_VIEW;
  }

  /**
   * New account.
   *
   * @param account
   *          the account
   *
   * @return the string
   */
  @PostMapping("/new")
  public String newAccount(@ModelAttribute Account account) {
    accountService.insertAccount(account);
    return "redirect:/catalog";
  }

  /**
   * Edit account form.
   *
   * <p>Reads account data from the Redis-backed session via Spring Session.
   *
   * @param session
   *          the Redis-backed HttpSession (managed by Spring Session + ElastiCache)
   * @param model
   *          the model
   *
   * @return the string
   */
  @GetMapping("/edit")
  public String editAccountForm(HttpSession session, Model model) {
    // Session attribute retrieved from Amazon ElastiCache (Redis) via Spring Session
    AccountSession accountSession = (AccountSession) session.getAttribute("accountBean");
    if (accountSession != null) {
      model.addAttribute("account", accountSession.getAccount());
    }
    model.addAttribute("languages", LANGUAGE_LIST);
    model.addAttribute("categories", CATEGORY_LIST);
    return EDIT_ACCOUNT_VIEW;
  }

  /**
   * Edit account.
   *
   * <p>Updates account data in the Redis-backed session via Spring Session.
   *
   * @param account
   *          the account
   * @param session
   *          the Redis-backed HttpSession (managed by Spring Session + ElastiCache)
   *
   * @return the string
   */
  @PostMapping("/edit")
  public String editAccount(@ModelAttribute Account account, HttpSession session) {
    accountService.updateAccount(account);
    Account updatedAccount = accountService.getAccount(account.getUsername());
    List<Product> myList = catalogService.getProductListByCategory(updatedAccount.getFavouriteCategoryId());
    // Session attribute updated in Amazon ElastiCache (Redis) via Spring Session
    session.setAttribute("accountBean", new AccountSession(updatedAccount, myList, true));
    return "redirect:/account/edit";
  }

  /**
   * Inner class to hold account session data, compatible with JSP ${sessionScope.accountBean.*} references.
   * Implements {@link java.io.Serializable} as required for Redis serialization by Spring Session.
   */
  public static class AccountSession implements java.io.Serializable {
    /** The serial version uid. */
    private static final long serialVersionUID = 1L;
    /** The account. */
    private final Account account;
    /** The my list. */
    private final List<Product> myList;
    /** The authenticated. */
    private final boolean authenticated;

    /**
     * Instantiates a new account session.
     *
     * @param account
     *          the account
     * @param myList
     *          the my list
     * @param authenticated
     *          the authenticated
     */
    public AccountSession(Account account, List<Product> myList, boolean authenticated) {
      this.account = account;
      this.myList = myList;
      this.authenticated = authenticated;
    }

    /**
     * Gets the account.
     *
     * @return the account
     */
    public Account getAccount() {
      return account;
    }

    /**
     * Gets the my list.
     *
     * @return the my list
     */
    public List<Product> getMyList() {
      return myList;
    }

    /**
     * Checks if is authenticated.
     *
     * @return true, if successful
     */
    public boolean isAuthenticated() {
      return authenticated && account != null && account.getUsername() != null;
    }
  }
}
