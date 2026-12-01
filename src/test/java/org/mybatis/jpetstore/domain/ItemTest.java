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

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Comprehensive unit tests for the Item domain class.
 */
class ItemTest {

  /** The item under test. */
  private Item item;

  /**
   * Sets up a fresh Item before each test.
   */
  @BeforeEach
  void setUp() {
    item = new Item();
  }

  // -------------------------------------------------------------------------
  // Default state
  // -------------------------------------------------------------------------

  /**
   * defaultConstructor_createsItemWithNullFields.
   */
  @Test
  void defaultConstructor_createsItemWithNullFields() {
    Item i = new Item();
    assertNotNull(i);
    assertNull(i.getItemId());
    assertNull(i.getListPrice());
    assertNull(i.getUnitCost());
    assertEquals(0, i.getSupplierId());
    assertNull(i.getStatus());
    assertNull(i.getAttribute1());
    assertNull(i.getAttribute2());
    assertNull(i.getAttribute3());
    assertNull(i.getAttribute4());
    assertNull(i.getAttribute5());
    assertNull(i.getProduct());
    assertEquals(0, i.getQuantity());
  }

  // -------------------------------------------------------------------------
  // setItemId / getItemId  (trims whitespace)
  // -------------------------------------------------------------------------

  /**
   * setItemId_withPaddedString_trimmedValueIsStored.
   */
  @Test
  void setItemId_withPaddedString_trimmedValueIsStored() {
    item.setItemId("  EST-1  ");
    assertEquals("EST-1", item.getItemId());
  }

  /**
   * setItemId_withExactString_storedAsIs.
   */
  @Test
  void setItemId_withExactString_storedAsIs() {
    item.setItemId("EST-1");
    assertEquals("EST-1", item.getItemId());
  }

  // -------------------------------------------------------------------------
  // listPrice
  // -------------------------------------------------------------------------

  /**
   * setListPrice_and_getListPrice_roundTrip.
   */
  @Test
  void setListPrice_and_getListPrice_roundTrip() {
    item.setListPrice(new BigDecimal("12.99"));
    assertThat(item.getListPrice()).isEqualByComparingTo(new BigDecimal("12.99"));
  }

  /**
   * setListPrice_withNull_storesNull.
   */
  @Test
  void setListPrice_withNull_storesNull() {
    item.setListPrice(null);
    assertNull(item.getListPrice());
  }

  // -------------------------------------------------------------------------
  // unitCost
  // -------------------------------------------------------------------------

  /**
   * setUnitCost_and_getUnitCost_roundTrip.
   */
  @Test
  void setUnitCost_and_getUnitCost_roundTrip() {
    item.setUnitCost(new BigDecimal("5.50"));
    assertThat(item.getUnitCost()).isEqualByComparingTo(new BigDecimal("5.50"));
  }

  // -------------------------------------------------------------------------
  // supplierId
  // -------------------------------------------------------------------------

  /**
   * setSupplierId_and_getSupplierId_roundTrip.
   */
  @Test
  void setSupplierId_and_getSupplierId_roundTrip() {
    item.setSupplierId(42);
    assertEquals(42, item.getSupplierId());
  }

  // -------------------------------------------------------------------------
  // status
  // -------------------------------------------------------------------------

  /**
   * setStatus_and_getStatus_roundTrip.
   */
  @Test
  void setStatus_and_getStatus_roundTrip() {
    item.setStatus("P");
    assertEquals("P", item.getStatus());
  }

  // -------------------------------------------------------------------------
  // attributes
  // -------------------------------------------------------------------------

  /**
   * setAttribute1_and_getAttribute1_roundTrip.
   */
  @Test
  void setAttribute1_and_getAttribute1_roundTrip() {
    item.setAttribute1("Large");
    assertEquals("Large", item.getAttribute1());
  }

  /**
   * setAttribute2_and_getAttribute2_roundTrip.
   */
  @Test
  void setAttribute2_and_getAttribute2_roundTrip() {
    item.setAttribute2("Blue");
    assertEquals("Blue", item.getAttribute2());
  }

  /**
   * setAttribute3_and_getAttribute3_roundTrip.
   */
  @Test
  void setAttribute3_and_getAttribute3_roundTrip() {
    item.setAttribute3("Cotton");
    assertEquals("Cotton", item.getAttribute3());
  }

  /**
   * setAttribute4_and_getAttribute4_roundTrip.
   */
  @Test
  void setAttribute4_and_getAttribute4_roundTrip() {
    item.setAttribute4("Slim");
    assertEquals("Slim", item.getAttribute4());
  }

  /**
   * setAttribute5_and_getAttribute5_roundTrip.
   */
  @Test
  void setAttribute5_and_getAttribute5_roundTrip() {
    item.setAttribute5("Organic");
    assertEquals("Organic", item.getAttribute5());
  }

  // -------------------------------------------------------------------------
  // product
  // -------------------------------------------------------------------------

  /**
   * setProduct_and_getProduct_roundTrip.
   */
  @Test
  void setProduct_and_getProduct_roundTrip() {
    Product product = new Product();
    product.setProductId("FI-SW-01");
    item.setProduct(product);
    assertThat(item.getProduct()).isSameAs(product);
  }

  // -------------------------------------------------------------------------
  // quantity
  // -------------------------------------------------------------------------

  /**
   * setQuantity_and_getQuantity_roundTrip.
   */
  @Test
  void setQuantity_and_getQuantity_roundTrip() {
    item.setQuantity(100);
    assertEquals(100, item.getQuantity());
  }

  /**
   * setQuantity_toZero_returnsZero.
   */
  @Test
  void setQuantity_toZero_returnsZero() {
    item.setQuantity(0);
    assertEquals(0, item.getQuantity());
  }

  // -------------------------------------------------------------------------
  // toString
  // -------------------------------------------------------------------------

  /**
   * toString_returnsItemIdAndProductId.
   */
  @Test
  void toString_returnsItemIdAndProductId() {
    Product product = new Product();
    product.setProductId("FI-SW-01");
    item.setItemId("EST-1");
    item.setProduct(product);

    assertEquals("(EST-1-FI-SW-01)", item.toString());
  }

  // -------------------------------------------------------------------------
  // Serializable
  // -------------------------------------------------------------------------

  /**
   * item_isSerializable.
   */
  @Test
  void item_isSerializable() {
    assertThat(item).isInstanceOf(java.io.Serializable.class);
  }
}
