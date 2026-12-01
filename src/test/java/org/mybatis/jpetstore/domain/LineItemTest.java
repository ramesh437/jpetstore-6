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
 * Comprehensive unit tests for the LineItem domain class.
 */
class LineItemTest {

  /** A helper item used across tests. */
  private Item item;

  /**
   * Sets up a fresh Item before each test.
   */
  @BeforeEach
  void setUp() {
    item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new BigDecimal("10.00"));
  }

  // -------------------------------------------------------------------------
  // Default constructor
  // -------------------------------------------------------------------------

  /**
   * defaultConstructor_createsLineItemWithDefaultValues.
   */
  @Test
  void defaultConstructor_createsLineItemWithDefaultValues() {
    LineItem lineItem = new LineItem();
    assertNotNull(lineItem);
    assertEquals(0, lineItem.getOrderId());
    assertEquals(0, lineItem.getLineNumber());
    assertEquals(0, lineItem.getQuantity());
    assertNull(lineItem.getItemId());
    assertNull(lineItem.getUnitPrice());
    assertNull(lineItem.getItem());
    assertNull(lineItem.getTotal());
  }

  // -------------------------------------------------------------------------
  // Parameterised constructor (lineNumber, CartItem)
  // -------------------------------------------------------------------------

  /**
   * parameterisedConstructor_populatesFieldsFromCartItem.
   */
  @Test
  void parameterisedConstructor_populatesFieldsFromCartItem() {
    CartItem cartItem = new CartItem();
    cartItem.setItem(item);
    cartItem.setQuantity(3);

    LineItem lineItem = new LineItem(1, cartItem);

    assertEquals(1, lineItem.getLineNumber());
    assertEquals(3, lineItem.getQuantity());
    assertEquals("EST-1", lineItem.getItemId());
    assertThat(lineItem.getUnitPrice()).isEqualByComparingTo(new BigDecimal("10.00"));
    assertThat(lineItem.getItem()).isSameAs(item);
    assertThat(lineItem.getTotal()).isEqualByComparingTo(new BigDecimal("30.00"));
  }

  /**
   * parameterisedConstructor_withDifferentLineNumbers_storesCorrectLineNumber.
   */
  @Test
  void parameterisedConstructor_withDifferentLineNumbers_storesCorrectLineNumber() {
    CartItem cartItem = new CartItem();
    cartItem.setItem(item);
    cartItem.setQuantity(1);

    LineItem lineItem = new LineItem(5, cartItem);
    assertEquals(5, lineItem.getLineNumber());
  }

  // -------------------------------------------------------------------------
  // orderId
  // -------------------------------------------------------------------------

  /**
   * setOrderId_and_getOrderId_roundTrip.
   */
  @Test
  void setOrderId_and_getOrderId_roundTrip() {
    LineItem lineItem = new LineItem();
    lineItem.setOrderId(42);
    assertEquals(42, lineItem.getOrderId());
  }

  // -------------------------------------------------------------------------
  // lineNumber
  // -------------------------------------------------------------------------

  /**
   * setLineNumber_and_getLineNumber_roundTrip.
   */
  @Test
  void setLineNumber_and_getLineNumber_roundTrip() {
    LineItem lineItem = new LineItem();
    lineItem.setLineNumber(3);
    assertEquals(3, lineItem.getLineNumber());
  }

  // -------------------------------------------------------------------------
  // itemId
  // -------------------------------------------------------------------------

  /**
   * setItemId_and_getItemId_roundTrip.
   */
  @Test
  void setItemId_and_getItemId_roundTrip() {
    LineItem lineItem = new LineItem();
    lineItem.setItemId("EST-1");
    assertEquals("EST-1", lineItem.getItemId());
  }

  // -------------------------------------------------------------------------
  // unitPrice
  // -------------------------------------------------------------------------

  /**
   * setUnitPrice_and_getUnitPrice_roundTrip.
   */
  @Test
  void setUnitPrice_and_getUnitPrice_roundTrip() {
    LineItem lineItem = new LineItem();
    lineItem.setUnitPrice(new BigDecimal("9.99"));
    assertThat(lineItem.getUnitPrice()).isEqualByComparingTo(new BigDecimal("9.99"));
  }

  // -------------------------------------------------------------------------
  // setItem / getItem  (triggers calculateTotal)
  // -------------------------------------------------------------------------

  /**
   * setItem_withValidItem_calculatesTotal.
   */
  @Test
  void setItem_withValidItem_calculatesTotal() {
    LineItem lineItem = new LineItem();
    lineItem.setQuantity(2);
    lineItem.setItem(item);

    assertThat(lineItem.getItem()).isSameAs(item);
    assertThat(lineItem.getTotal()).isEqualByComparingTo(new BigDecimal("20.00"));
  }

  /**
   * setItem_withNull_totalBecomesNull.
   */
  @Test
  void setItem_withNull_totalBecomesNull() {
    LineItem lineItem = new LineItem();
    lineItem.setItem(item);
    lineItem.setItem(null);

    assertNull(lineItem.getItem());
    assertNull(lineItem.getTotal());
  }

  // -------------------------------------------------------------------------
  // setQuantity / getQuantity  (triggers calculateTotal)
  // -------------------------------------------------------------------------

  /**
   * setQuantity_updatesQuantityAndRecalculatesTotal.
   */
  @Test
  void setQuantity_updatesQuantityAndRecalculatesTotal() {
    LineItem lineItem = new LineItem();
    lineItem.setItem(item);
    lineItem.setQuantity(4);

    assertEquals(4, lineItem.getQuantity());
    assertThat(lineItem.getTotal()).isEqualByComparingTo(new BigDecimal("40.00"));
  }

  /**
   * setQuantity_withoutItem_totalRemainsNull.
   */
  @Test
  void setQuantity_withoutItem_totalRemainsNull() {
    LineItem lineItem = new LineItem();
    lineItem.setQuantity(5);

    assertEquals(5, lineItem.getQuantity());
    assertNull(lineItem.getTotal());
  }

  /**
   * setQuantity_toZero_totalIsZero.
   */
  @Test
  void setQuantity_toZero_totalIsZero() {
    LineItem lineItem = new LineItem();
    lineItem.setItem(item);
    lineItem.setQuantity(0);

    assertThat(lineItem.getTotal()).isEqualByComparingTo(BigDecimal.ZERO);
  }

  // -------------------------------------------------------------------------
  // getTotal
  // -------------------------------------------------------------------------

  /**
   * getTotal_withItemAndQuantity_returnsCorrectTotal.
   */
  @Test
  void getTotal_withItemAndQuantity_returnsCorrectTotal() {
    CartItem cartItem = new CartItem();
    cartItem.setItem(item);
    cartItem.setQuantity(5);

    LineItem lineItem = new LineItem(1, cartItem);
    assertThat(lineItem.getTotal()).isEqualByComparingTo(new BigDecimal("50.00"));
  }

  // -------------------------------------------------------------------------
  // Serializable
  // -------------------------------------------------------------------------

  /**
   * lineItem_isSerializable.
   */
  @Test
  void lineItem_isSerializable() {
    LineItem lineItem = new LineItem();
    assertThat(lineItem).isInstanceOf(java.io.Serializable.class);
  }
}
