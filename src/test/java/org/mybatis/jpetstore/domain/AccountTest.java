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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The Class AccountTest.
 */
class AccountTest {

  /** The account. */
  private Account account;

  /**
   * Sets up the test fixture.
   */
  @BeforeEach
  void setUp() {
    account = new Account();
  }

  /**
   * Test set and get username.
   */
  @Test
  void testSetAndGetUsername() {
    // arrange
    String username = "testuser";

    // act
    account.setUsername(username);

    // assert
    assertThat(account.getUsername()).isEqualTo(username);
  }

  /**
   * Test set and get password.
   */
  @Test
  void testSetAndGetPassword() {
    // arrange
    String password = "secret123";

    // act
    account.setPassword(password);

    // assert
    assertThat(account.getPassword()).isEqualTo(password);
  }

  /**
   * Test set and get email.
   */
  @Test
  void testSetAndGetEmail() {
    // arrange
    String email = "test@example.com";

    // act
    account.setEmail(email);

    // assert
    assertThat(account.getEmail()).isEqualTo(email);
  }

  /**
   * Test set and get first name.
   */
  @Test
  void testSetAndGetFirstName() {
    // arrange
    String firstName = "John";

    // act
    account.setFirstName(firstName);

    // assert
    assertThat(account.getFirstName()).isEqualTo(firstName);
  }

  /**
   * Test set and get last name.
   */
  @Test
  void testSetAndGetLastName() {
    // arrange
    String lastName = "Doe";

    // act
    account.setLastName(lastName);

    // assert
    assertThat(account.getLastName()).isEqualTo(lastName);
  }

  /**
   * Test set and get status.
   */
  @Test
  void testSetAndGetStatus() {
    // arrange
    String status = "OK";

    // act
    account.setStatus(status);

    // assert
    assertThat(account.getStatus()).isEqualTo(status);
  }

  /**
   * Test set and get address1.
   */
  @Test
  void testSetAndGetAddress1() {
    // arrange
    String address1 = "123 Main St";

    // act
    account.setAddress1(address1);

    // assert
    assertThat(account.getAddress1()).isEqualTo(address1);
  }

  /**
   * Test set and get address2.
   */
  @Test
  void testSetAndGetAddress2() {
    // arrange
    String address2 = "Apt 4B";

    // act
    account.setAddress2(address2);

    // assert
    assertThat(account.getAddress2()).isEqualTo(address2);
  }

  /**
   * Test set and get city.
   */
  @Test
  void testSetAndGetCity() {
    // arrange
    String city = "Springfield";

    // act
    account.setCity(city);

    // assert
    assertThat(account.getCity()).isEqualTo(city);
  }

  /**
   * Test set and get state.
   */
  @Test
  void testSetAndGetState() {
    // arrange
    String state = "CA";

    // act
    account.setState(state);

    // assert
    assertThat(account.getState()).isEqualTo(state);
  }

  /**
   * Test set and get zip.
   */
  @Test
  void testSetAndGetZip() {
    // arrange
    String zip = "90210";

    // act
    account.setZip(zip);

    // assert
    assertThat(account.getZip()).isEqualTo(zip);
  }

  /**
   * Test set and get country.
   */
  @Test
  void testSetAndGetCountry() {
    // arrange
    String country = "USA";

    // act
    account.setCountry(country);

    // assert
    assertThat(account.getCountry()).isEqualTo(country);
  }

  /**
   * Test set and get phone.
   */
  @Test
  void testSetAndGetPhone() {
    // arrange
    String phone = "555-1234";

    // act
    account.setPhone(phone);

    // assert
    assertThat(account.getPhone()).isEqualTo(phone);
  }

  /**
   * Test set and get favourite category id.
   */
  @Test
  void testSetAndGetFavouriteCategoryId() {
    // arrange
    String categoryId = "FISH";

    // act
    account.setFavouriteCategoryId(categoryId);

    // assert
    assertThat(account.getFavouriteCategoryId()).isEqualTo(categoryId);
  }

  /**
   * Test set and get language preference.
   */
  @Test
  void testSetAndGetLanguagePreference() {
    // arrange
    String langPref = "english";

    // act
    account.setLanguagePreference(langPref);

    // assert
    assertThat(account.getLanguagePreference()).isEqualTo(langPref);
  }

  /**
   * Test set and get list option true.
   */
  @Test
  void testSetAndGetListOptionTrue() {
    // act
    account.setListOption(true);

    // assert
    assertThat(account.isListOption()).isTrue();
  }

  /**
   * Test set and get list option false.
   */
  @Test
  void testSetAndGetListOptionFalse() {
    // act
    account.setListOption(false);

    // assert
    assertThat(account.isListOption()).isFalse();
  }

  /**
   * Test set and get banner option true.
   */
  @Test
  void testSetAndGetBannerOptionTrue() {
    // act
    account.setBannerOption(true);

    // assert
    assertThat(account.isBannerOption()).isTrue();
  }

  /**
   * Test set and get banner option false.
   */
  @Test
  void testSetAndGetBannerOptionFalse() {
    // act
    account.setBannerOption(false);

    // assert
    assertThat(account.isBannerOption()).isFalse();
  }

  /**
   * Test set and get banner name.
   */
  @Test
  void testSetAndGetBannerName() {
    // arrange
    String bannerName = "<image src=\"/jpetstore/images/banner_fish.gif\">";

    // act
    account.setBannerName(bannerName);

    // assert
    assertThat(account.getBannerName()).isEqualTo(bannerName);
  }

  /**
   * Test default values are null or false.
   */
  @Test
  void testDefaultValuesAreNullOrFalse() {
    // assert
    assertThat(account.getUsername()).isNull();
    assertThat(account.getPassword()).isNull();
    assertThat(account.getEmail()).isNull();
    assertThat(account.getFirstName()).isNull();
    assertThat(account.getLastName()).isNull();
    assertThat(account.getStatus()).isNull();
    assertThat(account.getAddress1()).isNull();
    assertThat(account.getAddress2()).isNull();
    assertThat(account.getCity()).isNull();
    assertThat(account.getState()).isNull();
    assertThat(account.getZip()).isNull();
    assertThat(account.getCountry()).isNull();
    assertThat(account.getPhone()).isNull();
    assertThat(account.getFavouriteCategoryId()).isNull();
    assertThat(account.getLanguagePreference()).isNull();
    assertThat(account.isListOption()).isFalse();
    assertThat(account.isBannerOption()).isFalse();
    assertThat(account.getBannerName()).isNull();
  }

  /**
   * Test full account population.
   */
  @Test
  void testFullAccountPopulation() {
    // arrange & act
    account.setUsername("j2ee");
    account.setPassword("j2ee");
    account.setEmail("j2ee@example.com");
    account.setFirstName("John");
    account.setLastName("Doe");
    account.setStatus("OK");
    account.setAddress1("901 San Antonio Road");
    account.setAddress2("MS UCUP02-207");
    account.setCity("Palo Alto");
    account.setState("CA");
    account.setZip("94303");
    account.setCountry("USA");
    account.setPhone("555-555-5555");
    account.setFavouriteCategoryId("DOGS");
    account.setLanguagePreference("english");
    account.setListOption(true);
    account.setBannerOption(true);
    account.setBannerName("<image src=\"/jpetstore/images/banner_dogs.gif\">");

    // assert
    assertThat(account.getUsername()).isEqualTo("j2ee");
    assertThat(account.getPassword()).isEqualTo("j2ee");
    assertThat(account.getEmail()).isEqualTo("j2ee@example.com");
    assertThat(account.getFirstName()).isEqualTo("John");
    assertThat(account.getLastName()).isEqualTo("Doe");
    assertThat(account.getStatus()).isEqualTo("OK");
    assertThat(account.getAddress1()).isEqualTo("901 San Antonio Road");
    assertThat(account.getAddress2()).isEqualTo("MS UCUP02-207");
    assertThat(account.getCity()).isEqualTo("Palo Alto");
    assertThat(account.getState()).isEqualTo("CA");
    assertThat(account.getZip()).isEqualTo("94303");
    assertThat(account.getCountry()).isEqualTo("USA");
    assertThat(account.getPhone()).isEqualTo("555-555-5555");
    assertThat(account.getFavouriteCategoryId()).isEqualTo("DOGS");
    assertThat(account.getLanguagePreference()).isEqualTo("english");
    assertThat(account.isListOption()).isTrue();
    assertThat(account.isBannerOption()).isTrue();
    assertThat(account.getBannerName()).isEqualTo("<image src=\"/jpetstore/images/banner_dogs.gif\">");
  }
}
