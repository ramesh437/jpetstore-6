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

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Comprehensive unit tests for the CartItem domain class.
 */
class CartItemTest {

  /** The item used in tests. */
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
  // Default state
  // -------------------------------------------------------------------------

  /**
   * defaultConstructor_createsCartItemWithNullItemAndZeroQuantity.
   */
  @Test
  void defaultConstructor_createsCartItemWithNullItemAndZeroQuantity() {
    CartItem cartItem = new CartItem();
    assertNotNull(cartItem);
    assertNull(cartItem.getItem());
    assertEquals(0, cartItem.getQuantity());
    assertFalse(cartItem.isInStock());
    assertNull(cartItem.getTotal());
  }

  // -------------------------------------------------------------------------
  // setItem / getItem
  // -------------------------------------------------------------------------

  /**
   * setItem_withValidItem_storesItemAndCalculatesTotal.
   */
  @Test
  void setItem_withValidItem_storesItemAndCalculatesTotal() {
    CartItem cartItem = new CartItem();
    cartItem.setQuantity(3);
    cartItem.setItem(item);

    assertThat(cartItem.getItem()).isSameAs(item);
    assertThat(cartItem.getTotal()).isEqualByComparingTo(new BigDecimal("30.00"));
  }

  /**
   * setItem_withNull_totalBecomesNull.
   */
  @Test
  void setItem_withNull_totalBecomesNull() {
    CartItem cartItem = new CartItem();
    cartItem.setItem(item);
    cartItem.setItem(null);

    assertNull(cartItem.getItem());
    assertNull(cartItem.getTotal());
  }

  // -------------------------------------------------------------------------
  // setQuantity / getQuantity
  // -------------------------------------------------------------------------

  /**
   * setQuantity_updatesQuantityAndRecalculatesTotal.
   */
  @Test
  void setQuantity_updatesQuantityAndRecalculatesTotal() {
    CartItem cartItem = new CartItem();
    cartItem.setItem(item);
    cartItem.setQuantity(5);

    assertEquals(5, cartItem.getQuantity());
    assertThat(cartItem.getTotal()).isEqualByComparingTo(new BigDecimal("50.00"));
  }

  /**
   * setQuantity_toZero_totalIsZero.
   */
  @Test
  void setQuantity_toZero_totalIsZero() {
    CartItem cartItem = new CartItem();
    cartItem.setItem(item);
    cartItem.setQuantity(0);

    assertEquals(0, cartItem.getQuantity());
    assertThat(cartItem.getTotal()).isEqualByComparingTo(BigDecimal.ZERO);
  }

  /**
   * setQuantity_withoutItem_totalRemainsNull.
   */
  @Test
  void setQuantity_withoutItem_totalRemainsNull() {
    CartItem cartItem = new CartItem();
    cartItem.setQuantity(5);

    assertEquals(5, cartItem.getQuantity());
    assertNull(cartItem.getTotal());
  }

  // -------------------------------------------------------------------------
  // incrementQuantity
  // -------------------------------------------------------------------------

  /**
   * incrementQuantity_fromZero_quantityBecomesOne.
   */
  @Test
  void incrementQuantity_fromZero_quantityBecomesOne() {
    CartItem cartItem = new CartItem();
    cartItem.setItem(item);
    cartItem.setQuantity(0);
    cartItem.incrementQuantity();

    assertEquals(1, cartItem.getQuantity());
    assertThat(cartItem.getTotal()).isEqualByComparingTo(new BigDecimal("10.00"));
  }

  /**
   * incrementQuantity_multipleTimes_accumulatesCorrectly.
   */
  @Test
  void incrementQuantity_multipleTimes_accumulatesCorrectly() {
    CartItem cartItem = new CartItem();
    cartItem.setItem(item);
    cartItem.setQuantity(0);
    cartItem.incrementQuantity();
    cartItem.incrementQuantity();
    cartItem.incrementQuantity();

    assertEquals(3, cartItem.getQuantity());
    assertThat(cartItem.getTotal()).isEqualByComparingTo(new BigDecimal("30.00"));
  }

  /**
   * incrementQuantity_withoutItem_totalRemainsNull.
   */
  @Test
  void incrementQuantity_withoutItem_totalRemainsNull() {
    CartItem cartItem = new CartItem();
    cartItem.incrementQuantity();

    assertEquals(1, cartItem.getQuantity());
    assertNull(cartItem.getTotal());
  }

  // -------------------------------------------------------------------------
  // isInStock / setInStock
  // -------------------------------------------------------------------------

  /**
   * setInStock_true_isInStockReturnsTrue.
   */
  @Test
  void setInStock_true_isInStockReturnsTrue() {
    CartItem cartItem = new CartItem();
    cartItem.setInStock(true);
    assertTrue(cartItem.isInStock());
  }

  /**
   * setInStock_false_isInStockReturnsFalse.
   */
  @Test
  void setInStock_false_isInStockReturnsFalse() {
    CartItem cartItem = new CartItem();
    cartItem.setInStock(false);
    assertFalse(cartItem.isInStock());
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
    cartItem.setQuantity(4);

    assertThat(cartItem.getTotal()).isEqualByComparingTo(new BigDecimal("40.00"));
  }

  /**
   * getTotal_afterItemPriceChange_reflectsNewPrice.
   */
  @Test
  void getTotal_afterItemPriceChange_reflectsNewPrice() {
    CartItem cartItem = new CartItem();
    cartItem.setItem(item);
    cartItem.setQuantity(2);
    // Change price via a new item
    Item newItem = new Item();
    newItem.setItemId("EST-1");
    newItem.setListPrice(new BigDecimal("15.00"));
    cartItem.setItem(newItem);

    assertThat(cartItem.getTotal()).isEqualByComparingTo(new BigDecimal("30.00"));
  }

  // -------------------------------------------------------------------------
  // Serializable
  // -------------------------------------------------------------------------

  /**
   * cartItem_isSerializable.
   */
  @Test
  void cartItem_isSerializable() {
    CartItem cartItem = new CartItem();
    assertThat(cartItem).isInstanceOf(java.io.Serializable.class);
  }
}
