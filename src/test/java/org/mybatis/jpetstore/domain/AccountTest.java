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
package org.mybatis.jpetstore.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Comprehensive unit tests for the Account domain class.
 */
class AccountTest {

  /** The account under test. */
  private Account account;

  /**
   * Sets up a fresh Account before each test.
   */
  @BeforeEach
  void setUp() {
    account = new Account();
  }

  // -------------------------------------------------------------------------
  // Constructor
  // -------------------------------------------------------------------------

  /**
   * Default constructor creates account with null fields and false booleans.
   */
  @Test
  void defaultConstructor_createsAccountWithNullFieldsAndFalseBooleans() {
    Account a = new Account();
    assertNotNull(a);
    assertNull(a.getUsername());
    assertNull(a.getPassword());
    assertNull(a.getEmail());
    assertNull(a.getFirstName());
    assertNull(a.getLastName());
    assertNull(a.getStatus());
    assertNull(a.getAddress1());
    assertNull(a.getAddress2());
    assertNull(a.getCity());
    assertNull(a.getState());
    assertNull(a.getZip());
    assertNull(a.getCountry());
    assertNull(a.getPhone());
    assertNull(a.getFavouriteCategoryId());
    assertNull(a.getLanguagePreference());
    assertFalse(a.isListOption());
    assertFalse(a.isBannerOption());
    assertNull(a.getBannerName());
  }

  // -------------------------------------------------------------------------
  // Username
  // -------------------------------------------------------------------------

  /**
   * setUsername_and_getUsername_roundTrip.
   */
  @Test
  void setUsername_and_getUsername_roundTrip() {
    account.setUsername("j2ee");
    assertEquals("j2ee", account.getUsername());
  }

  /**
   * setUsername_withNull_storesNull.
   */
  @Test
  void setUsername_withNull_storesNull() {
    account.setUsername(null);
    assertNull(account.getUsername());
  }

  /**
   * setUsername_withEmptyString_storesEmpty.
   */
  @Test
  void setUsername_withEmptyString_storesEmpty() {
    account.setUsername("");
    assertEquals("", account.getUsername());
  }

  // -------------------------------------------------------------------------
  // Password
  // -------------------------------------------------------------------------

  /**
   * setPassword_and_getPassword_roundTrip.
   */
  @Test
  void setPassword_and_getPassword_roundTrip() {
    account.setPassword("secret");
    assertEquals("secret", account.getPassword());
  }

  /**
   * setPassword_withNull_storesNull.
   */
  @Test
  void setPassword_withNull_storesNull() {
    account.setPassword(null);
    assertNull(account.getPassword());
  }

  // -------------------------------------------------------------------------
  // Email
  // -------------------------------------------------------------------------

  /**
   * setEmail_and_getEmail_roundTrip.
   */
  @Test
  void setEmail_and_getEmail_roundTrip() {
    account.setEmail("user@example.com");
    assertEquals("user@example.com", account.getEmail());
  }

  // -------------------------------------------------------------------------
  // First / Last Name
  // -------------------------------------------------------------------------

  /**
   * setFirstName_and_getFirstName_roundTrip.
   */
  @Test
  void setFirstName_and_getFirstName_roundTrip() {
    account.setFirstName("John");
    assertEquals("John", account.getFirstName());
  }

  /**
   * setLastName_and_getLastName_roundTrip.
   */
  @Test
  void setLastName_and_getLastName_roundTrip() {
    account.setLastName("Doe");
    assertEquals("Doe", account.getLastName());
  }

  // -------------------------------------------------------------------------
  // Status
  // -------------------------------------------------------------------------

  /**
   * setStatus_and_getStatus_roundTrip.
   */
  @Test
  void setStatus_and_getStatus_roundTrip() {
    account.setStatus("OK");
    assertEquals("OK", account.getStatus());
  }

  // -------------------------------------------------------------------------
  // Address fields
  // -------------------------------------------------------------------------

  /**
   * setAddress1_and_getAddress1_roundTrip.
   */
  @Test
  void setAddress1_and_getAddress1_roundTrip() {
    account.setAddress1("123 Main St");
    assertEquals("123 Main St", account.getAddress1());
  }

  /**
   * setAddress2_and_getAddress2_roundTrip.
   */
  @Test
  void setAddress2_and_getAddress2_roundTrip() {
    account.setAddress2("Apt 4B");
    assertEquals("Apt 4B", account.getAddress2());
  }

  /**
   * setCity_and_getCity_roundTrip.
   */
  @Test
  void setCity_and_getCity_roundTrip() {
    account.setCity("Springfield");
    assertEquals("Springfield", account.getCity());
  }

  /**
   * setState_and_getState_roundTrip.
   */
  @Test
  void setState_and_getState_roundTrip() {
    account.setState("CA");
    assertEquals("CA", account.getState());
  }

  /**
   * setZip_and_getZip_roundTrip.
   */
  @Test
  void setZip_and_getZip_roundTrip() {
    account.setZip("90210");
    assertEquals("90210", account.getZip());
  }

  /**
   * setCountry_and_getCountry_roundTrip.
   */
  @Test
  void setCountry_and_getCountry_roundTrip() {
    account.setCountry("USA");
    assertEquals("USA", account.getCountry());
  }

  /**
   * setPhone_and_getPhone_roundTrip.
   */
  @Test
  void setPhone_and_getPhone_roundTrip() {
    account.setPhone("555-1234");
    assertEquals("555-1234", account.getPhone());
  }

  // -------------------------------------------------------------------------
  // Preferences
  // -------------------------------------------------------------------------

  /**
   * setFavouriteCategoryId_and_getFavouriteCategoryId_roundTrip.
   */
  @Test
  void setFavouriteCategoryId_and_getFavouriteCategoryId_roundTrip() {
    account.setFavouriteCategoryId("FISH");
    assertEquals("FISH", account.getFavouriteCategoryId());
  }

  /**
   * setLanguagePreference_and_getLanguagePreference_roundTrip.
   */
  @Test
  void setLanguagePreference_and_getLanguagePreference_roundTrip() {
    account.setLanguagePreference("english");
    assertEquals("english", account.getLanguagePreference());
  }

  // -------------------------------------------------------------------------
  // Boolean options
  // -------------------------------------------------------------------------

  /**
   * setListOption_true_isListOptionReturnsTrue.
   */
  @Test
  void setListOption_true_isListOptionReturnsTrue() {
    account.setListOption(true);
    assertTrue(account.isListOption());
  }

  /**
   * setListOption_false_isListOptionReturnsFalse.
   */
  @Test
  void setListOption_false_isListOptionReturnsFalse() {
    account.setListOption(false);
    assertFalse(account.isListOption());
  }

  /**
   * setBannerOption_true_isBannerOptionReturnsTrue.
   */
  @Test
  void setBannerOption_true_isBannerOptionReturnsTrue() {
    account.setBannerOption(true);
    assertTrue(account.isBannerOption());
  }

  /**
   * setBannerOption_false_isBannerOptionReturnsFalse.
   */
  @Test
  void setBannerOption_false_isBannerOptionReturnsFalse() {
    account.setBannerOption(false);
    assertFalse(account.isBannerOption());
  }

  // -------------------------------------------------------------------------
  // Banner name
  // -------------------------------------------------------------------------

  /**
   * setBannerName_and_getBannerName_roundTrip.
   */
  @Test
  void setBannerName_and_getBannerName_roundTrip() {
    account.setBannerName("<image src=\"/images/banner_dogs.gif\">");
    assertEquals("<image src=\"/images/banner_dogs.gif\">", account.getBannerName());
  }

  // -------------------------------------------------------------------------
  // Full population
  // -------------------------------------------------------------------------

  /**
   * fullyPopulatedAccount_allGettersReturnExpectedValues.
   */
  @Test
  void fullyPopulatedAccount_allGettersReturnExpectedValues() {
    account.setUsername("j2ee");
    account.setPassword("j2ee");
    account.setEmail("j2ee@example.com");
    account.setFirstName("John");
    account.setLastName("Doe");
    account.setStatus("OK");
    account.setAddress1("901 San Antonio Road");
    account.setAddress2("Suite 100");
    account.setCity("Palo Alto");
    account.setState("CA");
    account.setZip("94303");
    account.setCountry("USA");
    account.setPhone("555-555-5555");
    account.setFavouriteCategoryId("DOGS");
    account.setLanguagePreference("english");
    account.setListOption(true);
    account.setBannerOption(true);
    account.setBannerName("<image src=\"/images/banner_dogs.gif\">");

    assertThat(account.getUsername()).isEqualTo("j2ee");
    assertThat(account.getPassword()).isEqualTo("j2ee");
    assertThat(account.getEmail()).isEqualTo("j2ee@example.com");
    assertThat(account.getFirstName()).isEqualTo("John");
    assertThat(account.getLastName()).isEqualTo("Doe");
    assertThat(account.getStatus()).isEqualTo("OK");
    assertThat(account.getAddress1()).isEqualTo("901 San Antonio Road");
    assertThat(account.getAddress2()).isEqualTo("Suite 100");
    assertThat(account.getCity()).isEqualTo("Palo Alto");
    assertThat(account.getState()).isEqualTo("CA");
    assertThat(account.getZip()).isEqualTo("94303");
    assertThat(account.getCountry()).isEqualTo("USA");
    assertThat(account.getPhone()).isEqualTo("555-555-5555");
    assertThat(account.getFavouriteCategoryId()).isEqualTo("DOGS");
    assertThat(account.getLanguagePreference()).isEqualTo("english");
    assertThat(account.isListOption()).isTrue();
    assertThat(account.isBannerOption()).isTrue();
    assertThat(account.getBannerName()).isEqualTo("<image src=\"/images/banner_dogs.gif\">");
  }

  /**
   * account_isSerializable.
   */
  @Test
  void account_isSerializable() {
    assertThat(account).isInstanceOf(java.io.Serializable.class);
  }
}
