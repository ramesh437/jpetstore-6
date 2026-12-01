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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link Account}.
 */
class AccountTest {

  private Account account;

  @BeforeEach
  void setUp() {
    account = new Account();
  }

  @Test
  void testDefaultConstructor_createsNonNullInstance() {
    assertThat(account).isNotNull();
  }

  @Test
  void testSetAndGetUsername() {
    account.setUsername("john_doe");
    assertThat(account.getUsername()).isEqualTo("john_doe");
  }

  @Test
  void testSetAndGetPassword() {
    account.setPassword("secret123");
    assertThat(account.getPassword()).isEqualTo("secret123");
  }

  @Test
  void testSetAndGetEmail() {
    account.setEmail("john@example.com");
    assertThat(account.getEmail()).isEqualTo("john@example.com");
  }

  @Test
  void testSetAndGetFirstName() {
    account.setFirstName("John");
    assertThat(account.getFirstName()).isEqualTo("John");
  }

  @Test
  void testSetAndGetLastName() {
    account.setLastName("Doe");
    assertThat(account.getLastName()).isEqualTo("Doe");
  }

  @Test
  void testSetAndGetStatus() {
    account.setStatus("OK");
    assertThat(account.getStatus()).isEqualTo("OK");
  }

  @Test
  void testSetAndGetAddress1() {
    account.setAddress1("123 Main St");
    assertThat(account.getAddress1()).isEqualTo("123 Main St");
  }

  @Test
  void testSetAndGetAddress2() {
    account.setAddress2("Apt 4B");
    assertThat(account.getAddress2()).isEqualTo("Apt 4B");
  }

  @Test
  void testSetAndGetCity() {
    account.setCity("Springfield");
    assertThat(account.getCity()).isEqualTo("Springfield");
  }

  @Test
  void testSetAndGetState() {
    account.setState("IL");
    assertThat(account.getState()).isEqualTo("IL");
  }

  @Test
  void testSetAndGetZip() {
    account.setZip("62701");
    assertThat(account.getZip()).isEqualTo("62701");
  }

  @Test
  void testSetAndGetCountry() {
    account.setCountry("USA");
    assertThat(account.getCountry()).isEqualTo("USA");
  }

  @Test
  void testSetAndGetPhone() {
    account.setPhone("555-1234");
    assertThat(account.getPhone()).isEqualTo("555-1234");
  }

  @Test
  void testSetAndGetFavouriteCategoryId() {
    account.setFavouriteCategoryId("FISH");
    assertThat(account.getFavouriteCategoryId()).isEqualTo("FISH");
  }

  @Test
  void testSetAndGetLanguagePreference() {
    account.setLanguagePreference("english");
    assertThat(account.getLanguagePreference()).isEqualTo("english");
  }

  @Test
  void testSetAndIsListOption_true() {
    account.setListOption(true);
    assertThat(account.isListOption()).isTrue();
  }

  @Test
  void testSetAndIsListOption_false() {
    account.setListOption(false);
    assertThat(account.isListOption()).isFalse();
  }

  @Test
  void testSetAndIsBannerOption_true() {
    account.setBannerOption(true);
    assertThat(account.isBannerOption()).isTrue();
  }

  @Test
  void testSetAndIsBannerOption_false() {
    account.setBannerOption(false);
    assertThat(account.isBannerOption()).isFalse();
  }

  @Test
  void testSetAndGetBannerName() {
    account.setBannerName("banner_fish.gif");
    assertThat(account.getBannerName()).isEqualTo("banner_fish.gif");
  }

  @Test
  void testDefaultValues_areNull() {
    assertThat(account.getUsername()).isNull();
    assertThat(account.getPassword()).isNull();
    assertThat(account.getEmail()).isNull();
    assertThat(account.getFirstName()).isNull();
    assertThat(account.getLastName()).isNull();
  }

  @Test
  void testDefaultBooleanValues_areFalse() {
    assertThat(account.isListOption()).isFalse();
    assertThat(account.isBannerOption()).isFalse();
  }

  @Test
  void testSetUsername_null() {
    account.setUsername(null);
    assertThat(account.getUsername()).isNull();
  }

  @Test
  void testSetPassword_emptyString() {
    account.setPassword("");
    assertThat(account.getPassword()).isEmpty();
  }

  @Test
  void testFullAccountPopulation() {
    account.setUsername("testuser");
    account.setPassword("pass");
    account.setEmail("test@test.com");
    account.setFirstName("Test");
    account.setLastName("User");
    account.setStatus("OK");
    account.setAddress1("1 Test Ave");
    account.setAddress2("");
    account.setCity("Testville");
    account.setState("TX");
    account.setZip("12345");
    account.setCountry("USA");
    account.setPhone("800-555-0000");
    account.setFavouriteCategoryId("DOGS");
    account.setLanguagePreference("english");
    account.setListOption(true);
    account.setBannerOption(true);
    account.setBannerName("banner_dogs.gif");

    assertThat(account.getUsername()).isEqualTo("testuser");
    assertThat(account.getPassword()).isEqualTo("pass");
    assertThat(account.getEmail()).isEqualTo("test@test.com");
    assertThat(account.getFirstName()).isEqualTo("Test");
    assertThat(account.getLastName()).isEqualTo("User");
    assertThat(account.getStatus()).isEqualTo("OK");
    assertThat(account.getAddress1()).isEqualTo("1 Test Ave");
    assertThat(account.getAddress2()).isEmpty();
    assertThat(account.getCity()).isEqualTo("Testville");
    assertThat(account.getState()).isEqualTo("TX");
    assertThat(account.getZip()).isEqualTo("12345");
    assertThat(account.getCountry()).isEqualTo("USA");
    assertThat(account.getPhone()).isEqualTo("800-555-0000");
    assertThat(account.getFavouriteCategoryId()).isEqualTo("DOGS");
    assertThat(account.getLanguagePreference()).isEqualTo("english");
    assertThat(account.isListOption()).isTrue();
    assertThat(account.isBannerOption()).isTrue();
    assertThat(account.getBannerName()).isEqualTo("banner_dogs.gif");
  }
}
