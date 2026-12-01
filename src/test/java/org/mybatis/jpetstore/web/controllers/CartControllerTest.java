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

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Cart;
import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.service.CatalogService;
import org.springframework.ui.Model;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CartController}.
 */
@ExtendWith(MockitoExtension.class)
class CartControllerTest {

  @Mock
  private CatalogService catalogService;

  @Mock
  private HttpSession session;

  @Mock
  private HttpServletRequest request;

  @Mock
  private Model model;

  @InjectMocks
  private CartController cartController;

  private Item item;
  private Cart cart;

  @BeforeEach
  void setUp() {
    item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new BigDecimal("16.50"));

    cart = new Cart();
  }

  @Test
  void testViewCart_returnsCartView() {
    when(session.getAttribute("cart")).thenReturn(cart);
    String view = cartController.viewCart(session, model);
    assertThat(view).isEqualTo("cart/Cart");
    verify(model).addAttribute("cart", cart);
  }

  @Test
  void testViewCart_noCartInSession_createsNewCart() {
    when(session.getAttribute("cart")).thenReturn(null);
    String view = cartController.viewCart(session, model);
    assertThat(view).isEqualTo("cart/Cart");
    verify(session).setAttribute(eq("cart"), any(Cart.class));
  }

  @Test
  void testAddItemToCart_newItem_addsToCart() {
    when(session.getAttribute("cart")).thenReturn(cart);
    when(catalogService.isItemInStock("EST-1")).thenReturn(true);
    when(catalogService.getItem("EST-1")).thenReturn(item);

    String view = cartController.addItemToCart("EST-1", session, model);

    assertThat(view).isEqualTo("cart/Cart");
    assertThat(cart.containsItemId("EST-1")).isTrue();
  }

  @Test
  void testAddItemToCart_existingItem_incrementsQuantity() {
    cart.addItem(item, true);
    when(session.getAttribute("cart")).thenReturn(cart);

    String view = cartController.addItemToCart("EST-1", session, model);

    assertThat(view).isEqualTo("cart/Cart");
    assertThat(cart.getCartItemList().get(0).getQuantity()).isEqualTo(2);
  }

  @Test
  void testAddItemToCart_nullItemId_returnsErrorView() {
    String view = cartController.addItemToCart(null, session, model);
    assertThat(view).isEqualTo("common/Error");
    verify(model).addAttribute(eq("message"), anyString());
  }

  @Test
  void testAddItemToCart_emptyItemId_returnsErrorView() {
    String view = cartController.addItemToCart("  ", session, model);
    assertThat(view).isEqualTo("common/Error");
    verify(model).addAttribute(eq("message"), anyString());
  }

  @Test
  void testRemoveItemFromCart_existingItem_removesFromCart() {
    cart.addItem(item, true);
    when(session.getAttribute("cart")).thenReturn(cart);

    String view = cartController.removeItemFromCart("EST-1", session, model);

    assertThat(view).isEqualTo("cart/Cart");
    assertThat(cart.containsItemId("EST-1")).isFalse();
  }

  @Test
  void testRemoveItemFromCart_nonExistingItem_returnsErrorView() {
    when(session.getAttribute("cart")).thenReturn(cart);

    String view = cartController.removeItemFromCart("NONEXISTENT", session, model);

    assertThat(view).isEqualTo("common/Error");
    verify(model).addAttribute(eq("message"), anyString());
  }

  @Test
  void testRemoveItemFromCart_nullItemId_returnsErrorView() {
    String view = cartController.removeItemFromCart(null, session, model);
    assertThat(view).isEqualTo("common/Error");
    verify(model).addAttribute(eq("message"), anyString());
  }

  @Test
  void testRemoveItemFromCart_emptyItemId_returnsErrorView() {
    String view = cartController.removeItemFromCart("", session, model);
    assertThat(view).isEqualTo("common/Error");
    verify(model).addAttribute(eq("message"), anyString());
  }

  @Test
  void testUpdateCartQuantities_updatesQuantities() {
    cart.addItem(item, true);
    when(session.getAttribute("cart")).thenReturn(cart);
    when(request.getParameter("EST-1")).thenReturn("5");

    String view = cartController.updateCartQuantities(request, session, model);

    assertThat(view).isEqualTo("cart/Cart");
    assertThat(cart.getCartItemList().get(0).getQuantity()).isEqualTo(5);
  }

  @Test
  void testUpdateCartQuantities_invalidQuantity_ignoresError() {
    cart.addItem(item, true);
    when(session.getAttribute("cart")).thenReturn(cart);
    when(request.getParameter("EST-1")).thenReturn("notanumber");

    String view = cartController.updateCartQuantities(request, session, model);

    assertThat(view).isEqualTo("cart/Cart");
    // quantity unchanged (still 1 from addItem)
    assertThat(cart.getCartItemList().get(0).getQuantity()).isEqualTo(1);
  }

  @Test
  void testUpdateCartQuantities_quantityLessThanOne_removesItem() {
    cart.addItem(item, true);
    when(session.getAttribute("cart")).thenReturn(cart);
    when(request.getParameter("EST-1")).thenReturn("0");

    String view = cartController.updateCartQuantities(request, session, model);

    assertThat(view).isEqualTo("cart/Cart");
    assertThat(cart.getCartItemList()).isEmpty();
  }

  @Test
  void testCheckOut_returnsCheckoutView() {
    when(session.getAttribute("cart")).thenReturn(cart);
    String view = cartController.checkOut(session, model);
    assertThat(view).isEqualTo("cart/Checkout");
    verify(model).addAttribute("cart", cart);
  }
}
