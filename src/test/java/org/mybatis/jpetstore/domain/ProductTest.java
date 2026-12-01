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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Comprehensive unit tests for the Product domain class.
 */
class ProductTest {

  /** The product under test. */
  private Product product;

  /**
   * Sets up a fresh Product before each test.
   */
  @BeforeEach
  void setUp() {
    product = new Product();
  }

  // -------------------------------------------------------------------------
  // Default state
  // -------------------------------------------------------------------------

  /**
   * defaultConstructor_createsProductWithNullFields.
   */
  @Test
  void defaultConstructor_createsProductWithNullFields() {
    Product p = new Product();
    assertNotNull(p);
    assertNull(p.getProductId());
    assertNull(p.getCategoryId());
    assertNull(p.getName());
    assertNull(p.getDescription());
  }

  // -------------------------------------------------------------------------
  // setProductId / getProductId  (trims whitespace)
  // -------------------------------------------------------------------------

  /**
   * setProductId_withPaddedString_trimmedValueIsStored.
   */
  @Test
  void setProductId_withPaddedString_trimmedValueIsStored() {
    product.setProductId("  FI-SW-01  ");
    assertEquals("FI-SW-01", product.getProductId());
  }

  /**
   * setProductId_withExactString_storedAsIs.
   */
  @Test
  void setProductId_withExactString_storedAsIs() {
    product.setProductId("FI-SW-01");
    assertEquals("FI-SW-01", product.getProductId());
  }

  // -------------------------------------------------------------------------
  // categoryId
  // -------------------------------------------------------------------------

  /**
   * setCategoryId_and_getCategoryId_roundTrip.
   */
  @Test
  void setCategoryId_and_getCategoryId_roundTrip() {
    product.setCategoryId("FISH");
    assertEquals("FISH", product.getCategoryId());
  }

  /**
   * setCategoryId_withNull_storesNull.
   */
  @Test
  void setCategoryId_withNull_storesNull() {
    product.setCategoryId(null);
    assertNull(product.getCategoryId());
  }

  // -------------------------------------------------------------------------
  // name
  // -------------------------------------------------------------------------

  /**
   * setName_and_getName_roundTrip.
   */
  @Test
  void setName_and_getName_roundTrip() {
    product.setName("Angelfish");
    assertEquals("Angelfish", product.getName());
  }

  /**
   * setName_withNull_storesNull.
   */
  @Test
  void setName_withNull_storesNull() {
    product.setName(null);
    assertNull(product.getName());
  }

  // -------------------------------------------------------------------------
  // description
  // -------------------------------------------------------------------------

  /**
   * setDescription_and_getDescription_roundTrip.
   */
  @Test
  void setDescription_and_getDescription_roundTrip() {
    product.setDescription("Salt Water fish from Australia");
    assertEquals("Salt Water fish from Australia", product.getDescription());
  }

  /**
   * setDescription_withNull_storesNull.
   */
  @Test
  void setDescription_withNull_storesNull() {
    product.setDescription(null);
    assertNull(product.getDescription());
  }

  // -------------------------------------------------------------------------
  // toString
  // -------------------------------------------------------------------------

  /**
   * toString_returnsName.
   */
  @Test
  void toString_returnsName() {
    product.setName("Angelfish");
    assertEquals("Angelfish", product.toString());
  }

  /**
   * toString_withNullName_returnsNull.
   */
  @Test
  void toString_withNullName_returnsNull() {
    assertNull(product.toString());
  }

  // -------------------------------------------------------------------------
  // Full population
  // -------------------------------------------------------------------------

  /**
   * fullyPopulatedProduct_allGettersReturnExpectedValues.
   */
  @Test
  void fullyPopulatedProduct_allGettersReturnExpectedValues() {
    product.setProductId("FI-SW-01");
    product.setCategoryId("FISH");
    product.setName("Angelfish");
    product.setDescription("Salt Water fish from Australia");

    assertThat(product.getProductId()).isEqualTo("FI-SW-01");
    assertThat(product.getCategoryId()).isEqualTo("FISH");
    assertThat(product.getName()).isEqualTo("Angelfish");
    assertThat(product.getDescription()).isEqualTo("Salt Water fish from Australia");
  }

  // -------------------------------------------------------------------------
  // Serializable
  // -------------------------------------------------------------------------

  /**
   * product_isSerializable.
   */
  @Test
  void product_isSerializable() {
    assertThat(product).isInstanceOf(java.io.Serializable.class);
  }
}
