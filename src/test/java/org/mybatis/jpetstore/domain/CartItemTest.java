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

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link CartItem}.
 */
class CartItemTest {

  private CartItem cartItem;
  private Item item;

  @BeforeEach
  void setUp() {
    cartItem = new CartItem();
    item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new BigDecimal("16.50"));
  }

  @Test
  void testDefaultConstructor_createsNonNullInstance() {
    assertThat(cartItem).isNotNull();
  }

  @Test
  void testSetAndIsInStock_true() {
    cartItem.setInStock(true);
    assertThat(cartItem.isInStock()).isTrue();
  }

  @Test
  void testSetAndIsInStock_false() {
    cartItem.setInStock(false);
    assertThat(cartItem.isInStock()).isFalse();
  }

  @Test
  void testSetItem_calculatesTotal() {
    cartItem.setQuantity(2);
    cartItem.setItem(item);
    assertThat(cartItem.getTotal()).isEqualByComparingTo(new BigDecimal("33.00"));
  }

  @Test
  void testSetQuantity_calculatesTotal() {
    cartItem.setItem(item);
    cartItem.setQuantity(3);
    assertThat(cartItem.getTotal()).isEqualByComparingTo(new BigDecimal("49.50"));
  }

  @Test
  void testIncrementQuantity_incrementsAndCalculatesTotal() {
    cartItem.setItem(item);
    cartItem.setQuantity(1);
    cartItem.incrementQuantity();
    assertThat(cartItem.getQuantity()).isEqualTo(2);
    assertThat(cartItem.getTotal()).isEqualByComparingTo(new BigDecimal("33.00"));
  }

  @Test
  void testIncrementQuantity_multipleIncrements() {
    cartItem.setItem(item);
    cartItem.setQuantity(0);
    cartItem.incrementQuantity();
    cartItem.incrementQuantity();
    cartItem.incrementQuantity();
    assertThat(cartItem.getQuantity()).isEqualTo(3);
    assertThat(cartItem.getTotal()).isEqualByComparingTo(new BigDecimal("49.50"));
  }

  @Test
  void testGetTotal_nullWhenItemIsNull() {
    cartItem.setQuantity(5);
    assertThat(cartItem.getTotal()).isNull();
  }

  @Test
  void testGetItem_returnsSetItem() {
    cartItem.setItem(item);
    assertThat(cartItem.getItem()).isEqualTo(item);
    assertThat(cartItem.getItem().getItemId()).isEqualTo("EST-1");
  }

  @Test
  void testGetQuantity_defaultIsZero() {
    assertThat(cartItem.getQuantity()).isZero();
  }

  @Test
  void testSetQuantity_zero_totalIsZero() {
    cartItem.setItem(item);
    cartItem.setQuantity(0);
    assertThat(cartItem.getTotal()).isEqualByComparingTo(BigDecimal.ZERO);
  }

  @Test
  void testSetItem_withNullListPrice_totalIsNull() {
    Item itemNoPrice = new Item();
    itemNoPrice.setItemId("EST-99");
    // listPrice is null
    cartItem.setQuantity(2);
    cartItem.setItem(itemNoPrice);
    assertThat(cartItem.getTotal()).isNull();
  }

  @Test
  void testIncrementQuantity_fromZero() {
    cartItem.setItem(item);
    cartItem.setQuantity(0);
    cartItem.incrementQuantity();
    assertThat(cartItem.getQuantity()).isEqualTo(1);
    assertThat(cartItem.getTotal()).isEqualByComparingTo(new BigDecimal("16.50"));
  }
}
