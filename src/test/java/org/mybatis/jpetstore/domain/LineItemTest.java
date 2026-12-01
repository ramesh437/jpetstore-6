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
 * Unit tests for {@link LineItem}.
 */
class LineItemTest {

  private Item item;
  private CartItem cartItem;

  @BeforeEach
  void setUp() {
    item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new BigDecimal("16.50"));

    cartItem = new CartItem();
    cartItem.setItem(item);
    cartItem.setQuantity(2);
    cartItem.setInStock(true);
  }

  @Test
  void testDefaultConstructor_createsNonNullInstance() {
    LineItem lineItem = new LineItem();
    assertThat(lineItem).isNotNull();
  }

  @Test
  void testParameterizedConstructor_setsFieldsFromCartItem() {
    LineItem lineItem = new LineItem(1, cartItem);
    assertThat(lineItem.getLineNumber()).isEqualTo(1);
    assertThat(lineItem.getQuantity()).isEqualTo(2);
    assertThat(lineItem.getItemId()).isEqualTo("EST-1");
    assertThat(lineItem.getUnitPrice()).isEqualByComparingTo(new BigDecimal("16.50"));
    assertThat(lineItem.getItem()).isEqualTo(item);
  }

  @Test
  void testParameterizedConstructor_calculatesTotal() {
    LineItem lineItem = new LineItem(1, cartItem);
    // 16.50 * 2 = 33.00
    assertThat(lineItem.getTotal()).isEqualByComparingTo(new BigDecimal("33.00"));
  }

  @Test
  void testSetAndGetOrderId() {
    LineItem lineItem = new LineItem();
    lineItem.setOrderId(100);
    assertThat(lineItem.getOrderId()).isEqualTo(100);
  }

  @Test
  void testSetAndGetLineNumber() {
    LineItem lineItem = new LineItem();
    lineItem.setLineNumber(3);
    assertThat(lineItem.getLineNumber()).isEqualTo(3);
  }

  @Test
  void testSetAndGetItemId() {
    LineItem lineItem = new LineItem();
    lineItem.setItemId("EST-5");
    assertThat(lineItem.getItemId()).isEqualTo("EST-5");
  }

  @Test
  void testSetAndGetUnitPrice() {
    LineItem lineItem = new LineItem();
    lineItem.setUnitPrice(new BigDecimal("25.00"));
    assertThat(lineItem.getUnitPrice()).isEqualByComparingTo(new BigDecimal("25.00"));
  }

  @Test
  void testSetItem_calculatesTotal() {
    LineItem lineItem = new LineItem();
    lineItem.setQuantity(3);
    lineItem.setItem(item);
    assertThat(lineItem.getTotal()).isEqualByComparingTo(new BigDecimal("49.50"));
  }

  @Test
  void testSetQuantity_calculatesTotal() {
    LineItem lineItem = new LineItem();
    lineItem.setItem(item);
    lineItem.setQuantity(4);
    assertThat(lineItem.getTotal()).isEqualByComparingTo(new BigDecimal("66.00"));
  }

  @Test
  void testGetTotal_nullWhenItemIsNull() {
    LineItem lineItem = new LineItem();
    lineItem.setQuantity(2);
    assertThat(lineItem.getTotal()).isNull();
  }

  @Test
  void testDefaultValues_areZeroOrNull() {
    LineItem lineItem = new LineItem();
    assertThat(lineItem.getOrderId()).isZero();
    assertThat(lineItem.getLineNumber()).isZero();
    assertThat(lineItem.getQuantity()).isZero();
    assertThat(lineItem.getItemId()).isNull();
    assertThat(lineItem.getUnitPrice()).isNull();
    assertThat(lineItem.getItem()).isNull();
    assertThat(lineItem.getTotal()).isNull();
  }

  @Test
  void testParameterizedConstructor_lineNumber2() {
    LineItem lineItem = new LineItem(2, cartItem);
    assertThat(lineItem.getLineNumber()).isEqualTo(2);
  }

  @Test
  void testSetItem_withNullListPrice_totalIsNull() {
    Item itemNoPrice = new Item();
    itemNoPrice.setItemId("EST-99");
    LineItem lineItem = new LineItem();
    lineItem.setQuantity(2);
    lineItem.setItem(itemNoPrice);
    assertThat(lineItem.getTotal()).isNull();
  }
}
