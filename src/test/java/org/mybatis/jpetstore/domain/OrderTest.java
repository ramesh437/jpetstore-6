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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link Order}.
 */
class OrderTest {

  private Order order;
  private Account account;
  private Cart cart;
  private Item item;

  @BeforeEach
  void setUp() {
    order = new Order();

    account = new Account();
    account.setUsername("testuser");
    account.setFirstName("John");
    account.setLastName("Doe");
    account.setAddress1("123 Main St");
    account.setAddress2("Apt 1");
    account.setCity("Springfield");
    account.setState("IL");
    account.setZip("62701");
    account.setCountry("USA");

    item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new BigDecimal("16.50"));

    cart = new Cart();
    cart.addItem(item, true);
    cart.setQuantityByItemId("EST-1", 2);
  }

  @Test
  void testDefaultConstructor_createsNonNullInstance() {
    assertThat(order).isNotNull();
  }

  @Test
  void testSetAndGetOrderId() {
    order.setOrderId(1001);
    assertThat(order.getOrderId()).isEqualTo(1001);
  }

  @Test
  void testSetAndGetUsername() {
    order.setUsername("testuser");
    assertThat(order.getUsername()).isEqualTo("testuser");
  }

  @Test
  void testSetAndGetOrderDate() {
    LocalDateTime now = LocalDateTime.now();
    order.setOrderDate(now);
    assertThat(order.getOrderDate()).isEqualTo(now);
  }

  @Test
  void testSetAndGetShipAddress1() {
    order.setShipAddress1("456 Ship St");
    assertThat(order.getShipAddress1()).isEqualTo("456 Ship St");
  }

  @Test
  void testSetAndGetShipAddress2() {
    order.setShipAddress2("Suite 200");
    assertThat(order.getShipAddress2()).isEqualTo("Suite 200");
  }

  @Test
  void testSetAndGetShipCity() {
    order.setShipCity("Chicago");
    assertThat(order.getShipCity()).isEqualTo("Chicago");
  }

  @Test
  void testSetAndGetShipState() {
    order.setShipState("IL");
    assertThat(order.getShipState()).isEqualTo("IL");
  }

  @Test
  void testSetAndGetShipZip() {
    order.setShipZip("60601");
    assertThat(order.getShipZip()).isEqualTo("60601");
  }

  @Test
  void testSetAndGetShipCountry() {
    order.setShipCountry("USA");
    assertThat(order.getShipCountry()).isEqualTo("USA");
  }

  @Test
  void testSetAndGetBillAddress1() {
    order.setBillAddress1("789 Bill Ave");
    assertThat(order.getBillAddress1()).isEqualTo("789 Bill Ave");
  }

  @Test
  void testSetAndGetBillAddress2() {
    order.setBillAddress2("Floor 3");
    assertThat(order.getBillAddress2()).isEqualTo("Floor 3");
  }

  @Test
  void testSetAndGetBillCity() {
    order.setBillCity("Rockford");
    assertThat(order.getBillCity()).isEqualTo("Rockford");
  }

  @Test
  void testSetAndGetBillState() {
    order.setBillState("IL");
    assertThat(order.getBillState()).isEqualTo("IL");
  }

  @Test
  void testSetAndGetBillZip() {
    order.setBillZip("61101");
    assertThat(order.getBillZip()).isEqualTo("61101");
  }

  @Test
  void testSetAndGetBillCountry() {
    order.setBillCountry("USA");
    assertThat(order.getBillCountry()).isEqualTo("USA");
  }

  @Test
  void testSetAndGetCourier() {
    order.setCourier("FedEx");
    assertThat(order.getCourier()).isEqualTo("FedEx");
  }

  @Test
  void testSetAndGetTotalPrice() {
    order.setTotalPrice(new BigDecimal("99.99"));
    assertThat(order.getTotalPrice()).isEqualByComparingTo(new BigDecimal("99.99"));
  }

  @Test
  void testSetAndGetBillToFirstName() {
    order.setBillToFirstName("Jane");
    assertThat(order.getBillToFirstName()).isEqualTo("Jane");
  }

  @Test
  void testSetAndGetBillToLastName() {
    order.setBillToLastName("Smith");
    assertThat(order.getBillToLastName()).isEqualTo("Smith");
  }

  @Test
  void testSetAndGetShipToFirstName() {
    order.setShipToFirstName("Bob");
    assertThat(order.getShipToFirstName()).isEqualTo("Bob");
  }

  @Test
  void testSetAndGetShipToLastName() {
    order.setShipToLastName("Jones");
    assertThat(order.getShipToLastName()).isEqualTo("Jones");
  }

  @Test
  void testSetAndGetCreditCard() {
    order.setCreditCard("4111111111111111");
    assertThat(order.getCreditCard()).isEqualTo("4111111111111111");
  }

  @Test
  void testSetAndGetExpiryDate() {
    order.setExpiryDate("12/25");
    assertThat(order.getExpiryDate()).isEqualTo("12/25");
  }

  @Test
  void testSetAndGetCardType() {
    order.setCardType("Visa");
    assertThat(order.getCardType()).isEqualTo("Visa");
  }

  @Test
  void testSetAndGetLocale() {
    order.setLocale("CA");
    assertThat(order.getLocale()).isEqualTo("CA");
  }

  @Test
  void testSetAndGetStatus() {
    order.setStatus("P");
    assertThat(order.getStatus()).isEqualTo("P");
  }

  @Test
  void testSetAndGetLineItems() {
    List<LineItem> lineItems = new ArrayList<>();
    LineItem li = new LineItem();
    li.setItemId("EST-1");
    lineItems.add(li);
    order.setLineItems(lineItems);
    assertThat(order.getLineItems()).hasSize(1);
  }

  @Test
  void testAddLineItem_withCartItem() {
    CartItem cartItem = new CartItem();
    cartItem.setItem(item);
    cartItem.setQuantity(2);
    order.addLineItem(cartItem);
    assertThat(order.getLineItems()).hasSize(1);
    assertThat(order.getLineItems().get(0).getItemId()).isEqualTo("EST-1");
  }

  @Test
  void testAddLineItem_withLineItem() {
    LineItem lineItem = new LineItem();
    lineItem.setItemId("EST-2");
    order.addLineItem(lineItem);
    assertThat(order.getLineItems()).hasSize(1);
  }

  @Test
  void testAddLineItem_multipleItems() {
    CartItem ci1 = new CartItem();
    ci1.setItem(item);
    ci1.setQuantity(1);
    order.addLineItem(ci1);

    Item item2 = new Item();
    item2.setItemId("EST-2");
    item2.setListPrice(new BigDecimal("10.00"));
    CartItem ci2 = new CartItem();
    ci2.setItem(item2);
    ci2.setQuantity(3);
    order.addLineItem(ci2);

    assertThat(order.getLineItems()).hasSize(2);
    assertThat(order.getLineItems().get(0).getLineNumber()).isEqualTo(1);
    assertThat(order.getLineItems().get(1).getLineNumber()).isEqualTo(2);
  }

  @Test
  void testInitOrder_populatesFieldsFromAccountAndCart() {
    order.initOrder(account, cart);

    assertThat(order.getUsername()).isEqualTo("testuser");
    assertThat(order.getOrderDate()).isNotNull();
    assertThat(order.getShipToFirstName()).isEqualTo("John");
    assertThat(order.getShipToLastName()).isEqualTo("Doe");
    assertThat(order.getShipAddress1()).isEqualTo("123 Main St");
    assertThat(order.getShipCity()).isEqualTo("Springfield");
    assertThat(order.getShipState()).isEqualTo("IL");
    assertThat(order.getShipZip()).isEqualTo("62701");
    assertThat(order.getShipCountry()).isEqualTo("USA");
    assertThat(order.getBillToFirstName()).isEqualTo("John");
    assertThat(order.getBillToLastName()).isEqualTo("Doe");
    assertThat(order.getBillAddress1()).isEqualTo("123 Main St");
    assertThat(order.getBillCity()).isEqualTo("Springfield");
    assertThat(order.getBillState()).isEqualTo("IL");
    assertThat(order.getBillZip()).isEqualTo("62701");
    assertThat(order.getBillCountry()).isEqualTo("USA");
    assertThat(order.getCreditCard()).isEqualTo("999 9999 9999 9999");
    assertThat(order.getExpiryDate()).isEqualTo("12/03");
    assertThat(order.getCardType()).isEqualTo("Visa");
    assertThat(order.getCourier()).isEqualTo("UPS");
    assertThat(order.getLocale()).isEqualTo("CA");
    assertThat(order.getStatus()).isEqualTo("P");
    assertThat(order.getTotalPrice()).isEqualByComparingTo(new BigDecimal("33.00"));
    assertThat(order.getLineItems()).hasSize(1);
  }

  @Test
  void testGetFormattedOrderDate_returnsFormattedString() {
    order.setOrderDate(LocalDateTime.of(2024, 6, 15, 10, 30, 0));
    String formatted = order.getFormattedOrderDate();
    assertThat(formatted).isEqualTo("2024/06/15 10:30:00");
  }

  @Test
  void testDefaultLineItems_isEmpty() {
    assertThat(order.getLineItems()).isEmpty();
  }
}
