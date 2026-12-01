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
package org.mybatis.jpetstore.web.controllers;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Account;
import org.mybatis.jpetstore.domain.Cart;
import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.Order;
import org.mybatis.jpetstore.service.OrderService;
import org.springframework.ui.Model;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link OrderController}.
 */
@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

  @Mock
  private OrderService orderService;

  @Mock
  private HttpSession session;

  @Mock
  private Model model;

  @InjectMocks
  private OrderController orderController;

  private Account account;
  private AccountController.AccountSession accountSession;
  private Cart cart;
  private Order order;
  private Item item;

  @BeforeEach
  void setUp() {
    account = new Account();
    account.setUsername("testuser");
    account.setFirstName("Test");
    account.setLastName("User");
    account.setAddress1("123 Main St");
    account.setAddress2("");
    account.setCity("Springfield");
    account.setState("IL");
    account.setZip("62701");
    account.setCountry("USA");

    accountSession = new AccountController.AccountSession(account, Collections.emptyList(), true);

    item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new BigDecimal("16.50"));

    cart = new Cart();
    cart.addItem(item, true);
    cart.setQuantityByItemId("EST-1", 2);

    order = new Order();
    order.setOrderId(1001);
    order.setUsername("testuser");
  }

  @Test
  void testListOrders_authenticated_returnsListOrdersView() {
    List<Order> orders = Arrays.asList(order);
    when(session.getAttribute("accountBean")).thenReturn(accountSession);
    when(orderService.getOrdersByUsername("testuser")).thenReturn(orders);

    String view = orderController.listOrders(session, model);

    assertThat(view).isEqualTo("order/ListOrders");
    verify(model).addAttribute("orderList", orders);
  }

  @Test
  void testListOrders_notAuthenticated_returnsErrorView() {
    when(session.getAttribute("accountBean")).thenReturn(null);

    String view = orderController.listOrders(session, model);

    assertThat(view).isEqualTo("common/Error");
    verify(model).addAttribute(eq("message"), anyString());
  }

  @Test
  void testNewOrderForm_authenticated_withCart_returnsNewOrderView() {
    when(session.getAttribute("accountBean")).thenReturn(accountSession);
    when(session.getAttribute("cart")).thenReturn(cart);

    String view = orderController.newOrderForm(session, model);

    assertThat(view).isEqualTo("order/NewOrderForm");
    verify(session).setAttribute(eq("order"), any(Order.class));
    verify(model).addAttribute(eq("order"), any(Order.class));
    verify(model).addAttribute(eq("creditCardTypes"), anyList());
  }

  @Test
  void testNewOrderForm_notAuthenticated_redirectsToAccount() {
    when(session.getAttribute("accountBean")).thenReturn(null);

    String view = orderController.newOrderForm(session, model);

    assertThat(view).isEqualTo("redirect:/account");
  }

  @Test
  void testNewOrderForm_authenticated_noCart_returnsErrorView() {
    when(session.getAttribute("accountBean")).thenReturn(accountSession);
    when(session.getAttribute("cart")).thenReturn(null);

    String view = orderController.newOrderForm(session, model);

    assertThat(view).isEqualTo("common/Error");
    verify(model).addAttribute(eq("message"), anyString());
  }

  @Test
  void testNewOrder_confirmed_withSessionOrder_insertsAndReturnsViewOrder() {
    when(session.getAttribute("order")).thenReturn(order);
    doNothing().when(orderService).insertOrder(order);

    String view = orderController.newOrder(new Order(), false, true, session, model);

    assertThat(view).isEqualTo("order/ViewOrder");
    verify(orderService).insertOrder(order);
    verify(session).setAttribute(eq("cart"), any(Cart.class));
    verify(model).addAttribute(eq("message"), anyString());
    verify(model).addAttribute("order", order);
  }

  @Test
  void testNewOrder_confirmed_noSessionOrder_returnsErrorView() {
    when(session.getAttribute("order")).thenReturn(null);

    String view = orderController.newOrder(new Order(), false, true, session, model);

    assertThat(view).isEqualTo("common/Error");
    verify(model).addAttribute(eq("message"), anyString());
  }

  @Test
  void testNewOrder_notConfirmed_noShipping_returnsConfirmView() {
    when(session.getAttribute("order")).thenReturn(order);

    String view = orderController.newOrder(new Order(), false, false, session, model);

    assertThat(view).isEqualTo("order/ConfirmOrder");
  }

  @Test
  void testNewOrder_notConfirmed_shippingRequired_returnsShippingView() {
    when(session.getAttribute("order")).thenReturn(order);

    String view = orderController.newOrder(new Order(), true, false, session, model);

    assertThat(view).isEqualTo("order/ShippingForm");
  }

  @Test
  void testViewOrder_authenticated_sameUser_returnsViewOrderView() {
    when(session.getAttribute("accountBean")).thenReturn(accountSession);
    when(orderService.getOrder(1001)).thenReturn(order);

    String view = orderController.viewOrder(1001, session, model);

    assertThat(view).isEqualTo("order/ViewOrder");
    verify(model).addAttribute("order", order);
  }

  @Test
  void testViewOrder_notAuthenticated_redirectsToAccount() {
    when(session.getAttribute("accountBean")).thenReturn(null);

    String view = orderController.viewOrder(1001, session, model);

    assertThat(view).isEqualTo("redirect:/account");
  }

  @Test
  void testViewOrder_differentUser_returnsErrorView() {
    order.setUsername("otheruser");
    when(session.getAttribute("accountBean")).thenReturn(accountSession);
    when(orderService.getOrder(1001)).thenReturn(order);

    String view = orderController.viewOrder(1001, session, model);

    assertThat(view).isEqualTo("common/Error");
    verify(model).addAttribute(eq("message"), anyString());
  }

  @Test
  void testNewOrder_updatesSessionOrderFields_whenNotNull() {
    Order submittedOrder = new Order();
    submittedOrder.setCardType("MasterCard");
    submittedOrder.setCreditCard("5555555555554444");
    submittedOrder.setExpiryDate("06/26");

    when(session.getAttribute("order")).thenReturn(order);

    orderController.newOrder(submittedOrder, false, false, session, model);

    assertThat(order.getCardType()).isEqualTo("MasterCard");
    assertThat(order.getCreditCard()).isEqualTo("5555555555554444");
    assertThat(order.getExpiryDate()).isEqualTo("06/26");
  }
}
