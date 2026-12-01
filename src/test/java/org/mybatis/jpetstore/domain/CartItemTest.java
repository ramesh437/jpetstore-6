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

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The Class CartItemTest.
 */
class CartItemTest {

  /** The cart item. */
  private CartItem cartItem;

  /** The item. */
  private Item item;

  /**
   * Sets up the test fixture.
   */
  @BeforeEach
  void setUp() {
    cartItem = new CartItem();
    item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new BigDecimal("10.00"));
  }

  /**
   * Test set and get item.
   */
  @Test
  void testSetAndGetItem() {
    // act
    cartItem.setItem(item);

    // assert
    assertThat(cartItem.getItem()).isSameAs(item);
  }

  /**
   * Test set item calculates total.
   */
  @Test
  void testSetItemCalculatesTotal() {
    // arrange
    cartItem.setQuantity(3);

    // act
    cartItem.setItem(item);

    // assert
    assertThat(cartItem.getTotal()).isEqualTo(new BigDecimal("30.00"));
  }

  /**
   * Test set item with null item sets total to null.
   */
  @Test
  void testSetItemWithNullItemSetsTotalToNull() {
    // act
    cartItem.setItem(null);

    // assert
    assertThat(cartItem.getTotal()).isNull();
  }

  /**
   * Test set and get quantity.
   */
  @Test
  void testSetAndGetQuantity() {
    // act
    cartItem.setQuantity(5);

    // assert
    assertThat(cartItem.getQuantity()).isEqualTo(5);
  }

  /**
   * Test set quantity calculates total.
   */
  @Test
  void testSetQuantityCalculatesTotal() {
    // arrange
    cartItem.setItem(item);

    // act
    cartItem.setQuantity(4);

    // assert
    assertThat(cartItem.getTotal()).isEqualTo(new BigDecimal("40.00"));
  }

  /**
   * Test set quantity zero calculates zero total.
   */
  @Test
  void testSetQuantityZeroCalculatesZeroTotal() {
    // arrange
    cartItem.setItem(item);

    // act
    cartItem.setQuantity(0);

    // assert
    assertThat(cartItem.getTotal()).isEqualTo(new BigDecimal("0.00"));
  }

  /**
   * Test increment quantity.
   */
  @Test
  void testIncrementQuantity() {
    // arrange
    cartItem.setItem(item);
    cartItem.setQuantity(2);

    // act
    cartItem.incrementQuantity();

    // assert
    assertThat(cartItem.getQuantity()).isEqualTo(3);
    assertThat(cartItem.getTotal()).isEqualTo(new BigDecimal("30.00"));
  }

  /**
   * Test increment quantity multiple times.
   */
  @Test
  void testIncrementQuantityMultipleTimes() {
    // arrange
    cartItem.setItem(item);
    cartItem.setQuantity(0);

    // act
    cartItem.incrementQuantity();
    cartItem.incrementQuantity();
    cartItem.incrementQuantity();

    // assert
    assertThat(cartItem.getQuantity()).isEqualTo(3);
    assertThat(cartItem.getTotal()).isEqualTo(new BigDecimal("30.00"));
  }

  /**
   * Test set and get in stock true.
   */
  @Test
  void testSetAndGetInStockTrue() {
    // act
    cartItem.setInStock(true);

    // assert
    assertThat(cartItem.isInStock()).isTrue();
  }

  /**
   * Test set and get in stock false.
   */
  @Test
  void testSetAndGetInStockFalse() {
    // act
    cartItem.setInStock(false);

    // assert
    assertThat(cartItem.isInStock()).isFalse();
  }

  /**
   * Test get total when item is null returns null.
   */
  @Test
  void testGetTotalWhenItemIsNullReturnsNull() {
    // arrange - no item set

    // assert
    assertThat(cartItem.getTotal()).isNull();
  }

  /**
   * Test total recalculated when quantity changes.
   */
  @Test
  void testTotalRecalculatedWhenQuantityChanges() {
    // arrange
    cartItem.setItem(item);
    cartItem.setQuantity(1);
    assertThat(cartItem.getTotal()).isEqualTo(new BigDecimal("10.00"));

    // act
    cartItem.setQuantity(5);

    // assert
    assertThat(cartItem.getTotal()).isEqualTo(new BigDecimal("50.00"));
  }

  /**
   * Test total recalculated when item changes.
   */
  @Test
  void testTotalRecalculatedWhenItemChanges() {
    // arrange
    cartItem.setQuantity(2);
    cartItem.setItem(item);
    assertThat(cartItem.getTotal()).isEqualTo(new BigDecimal("20.00"));

    // act
    Item newItem = new Item();
    newItem.setItemId("EST-2");
    newItem.setListPrice(new BigDecimal("5.00"));
    cartItem.setItem(newItem);

    // assert
    assertThat(cartItem.getTotal()).isEqualTo(new BigDecimal("10.00"));
  }
}
