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
 * The Class LineItemTest.
 */
class LineItemTest {

  /** The item. */
  private Item item;

  /**
   * Sets up the test fixture.
   */
  @BeforeEach
  void setUp() {
    item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new BigDecimal("16.50"));
  }

  /**
   * Test default constructor.
   */
  @Test
  void testDefaultConstructor() {
    // act
    LineItem lineItem = new LineItem();

    // assert
    assertThat(lineItem.getOrderId()).isZero();
    assertThat(lineItem.getLineNumber()).isZero();
    assertThat(lineItem.getQuantity()).isZero();
    assertThat(lineItem.getItemId()).isNull();
    assertThat(lineItem.getUnitPrice()).isNull();
    assertThat(lineItem.getItem()).isNull();
    assertThat(lineItem.getTotal()).isNull();
  }

  /**
   * Test constructor with cart item.
   */
  @Test
  void testConstructorWithCartItem() {
    // arrange
    CartItem cartItem = new CartItem();
    cartItem.setItem(item);
    cartItem.setQuantity(3);

    // act
    LineItem lineItem = new LineItem(1, cartItem);

    // assert
    assertThat(lineItem.getLineNumber()).isEqualTo(1);
    assertThat(lineItem.getQuantity()).isEqualTo(3);
    assertThat(lineItem.getItemId()).isEqualTo("EST-1");
    assertThat(lineItem.getUnitPrice()).isEqualTo(new BigDecimal("16.50"));
    assertThat(lineItem.getItem()).isSameAs(item);
    assertThat(lineItem.getTotal()).isEqualTo(new BigDecimal("49.50"));
  }

  /**
   * Test constructor with different line numbers.
   */
  @Test
  void testConstructorWithDifferentLineNumbers() {
    // arrange
    CartItem cartItem = new CartItem();
    cartItem.setItem(item);
    cartItem.setQuantity(1);

    // act
    LineItem lineItem1 = new LineItem(1, cartItem);
    LineItem lineItem2 = new LineItem(2, cartItem);

    // assert
    assertThat(lineItem1.getLineNumber()).isEqualTo(1);
    assertThat(lineItem2.getLineNumber()).isEqualTo(2);
  }

  /**
   * Test set and get order id.
   */
  @Test
  void testSetAndGetOrderId() {
    // arrange
    LineItem lineItem = new LineItem();

    // act
    lineItem.setOrderId(42);

    // assert
    assertThat(lineItem.getOrderId()).isEqualTo(42);
  }

  /**
   * Test set and get line number.
   */
  @Test
  void testSetAndGetLineNumber() {
    // arrange
    LineItem lineItem = new LineItem();

    // act
    lineItem.setLineNumber(3);

    // assert
    assertThat(lineItem.getLineNumber()).isEqualTo(3);
  }

  /**
   * Test set and get item id.
   */
  @Test
  void testSetAndGetItemId() {
    // arrange
    LineItem lineItem = new LineItem();

    // act
    lineItem.setItemId("EST-5");

    // assert
    assertThat(lineItem.getItemId()).isEqualTo("EST-5");
  }

  /**
   * Test set and get unit price.
   */
  @Test
  void testSetAndGetUnitPrice() {
    // arrange
    LineItem lineItem = new LineItem();
    BigDecimal price = new BigDecimal("25.99");

    // act
    lineItem.setUnitPrice(price);

    // assert
    assertThat(lineItem.getUnitPrice()).isEqualTo(price);
  }

  /**
   * Test set item calculates total.
   */
  @Test
  void testSetItemCalculatesTotal() {
    // arrange
    LineItem lineItem = new LineItem();
    lineItem.setQuantity(2);

    // act
    lineItem.setItem(item);

    // assert
    assertThat(lineItem.getTotal()).isEqualTo(new BigDecimal("33.00"));
  }

  /**
   * Test set item with null sets total to null.
   */
  @Test
  void testSetItemWithNullSetsTotalToNull() {
    // arrange
    LineItem lineItem = new LineItem();
    lineItem.setQuantity(2);

    // act
    lineItem.setItem(null);

    // assert
    assertThat(lineItem.getTotal()).isNull();
  }

  /**
   * Test set quantity calculates total.
   */
  @Test
  void testSetQuantityCalculatesTotal() {
    // arrange
    LineItem lineItem = new LineItem();
    lineItem.setItem(item);

    // act
    lineItem.setQuantity(5);

    // assert
    assertThat(lineItem.getTotal()).isEqualTo(new BigDecimal("82.50"));
  }

  /**
   * Test set quantity zero calculates zero total.
   */
  @Test
  void testSetQuantityZeroCalculatesZeroTotal() {
    // arrange
    LineItem lineItem = new LineItem();
    lineItem.setItem(item);

    // act
    lineItem.setQuantity(0);

    // assert
    assertThat(lineItem.getTotal()).isEqualTo(new BigDecimal("0.00"));
  }

  /**
   * Test get total when no item returns null.
   */
  @Test
  void testGetTotalWhenNoItemReturnsNull() {
    // arrange
    LineItem lineItem = new LineItem();
    lineItem.setQuantity(3);

    // assert
    assertThat(lineItem.getTotal()).isNull();
  }

  /**
   * Test full line item from cart item.
   */
  @Test
  void testFullLineItemFromCartItem() {
    // arrange
    CartItem cartItem = new CartItem();
    cartItem.setItem(item);
    cartItem.setQuantity(2);

    // act
    LineItem lineItem = new LineItem(1, cartItem);
    lineItem.setOrderId(100);

    // assert
    assertThat(lineItem.getOrderId()).isEqualTo(100);
    assertThat(lineItem.getLineNumber()).isEqualTo(1);
    assertThat(lineItem.getQuantity()).isEqualTo(2);
    assertThat(lineItem.getItemId()).isEqualTo("EST-1");
    assertThat(lineItem.getUnitPrice()).isEqualTo(new BigDecimal("16.50"));
    assertThat(lineItem.getItem()).isSameAs(item);
    assertThat(lineItem.getTotal()).isEqualTo(new BigDecimal("33.00"));
  }
}
