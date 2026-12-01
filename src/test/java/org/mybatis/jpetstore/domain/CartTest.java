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
import java.util.Iterator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link Cart}.
 */
class CartTest {

  private Cart cart;
  private Item item1;
  private Item item2;

  @BeforeEach
  void setUp() {
    cart = new Cart();

    item1 = new Item();
    item1.setItemId("EST-1");
    item1.setListPrice(new BigDecimal("16.50"));

    item2 = new Item();
    item2.setItemId("EST-2");
    item2.setListPrice(new BigDecimal("10.00"));
  }

  @Test
  void testDefaultConstructor_createsNonNullInstance() {
    assertThat(cart).isNotNull();
  }

  @Test
  void testGetNumberOfItems_emptyCart() {
    assertThat(cart.getNumberOfItems()).isZero();
  }

  @Test
  void testContainsItemId_emptyCart_returnsFalse() {
    assertThat(cart.containsItemId("EST-1")).isFalse();
  }

  @Test
  void testAddItem_newItem_addsToCart() {
    cart.addItem(item1, true);
    assertThat(cart.getNumberOfItems()).isEqualTo(1);
    assertThat(cart.containsItemId("EST-1")).isTrue();
  }

  @Test
  void testAddItem_existingItem_incrementsQuantity() {
    cart.addItem(item1, true);
    cart.addItem(item1, true);
    assertThat(cart.getNumberOfItems()).isEqualTo(1);
    // quantity should be 2 (initial 0 + 2 increments)
    List<CartItem> items = cart.getCartItemList();
    assertThat(items.get(0).getQuantity()).isEqualTo(2);
  }

  @Test
  void testAddItem_inStock_setsInStock() {
    cart.addItem(item1, true);
    List<CartItem> items = cart.getCartItemList();
    assertThat(items.get(0).isInStock()).isTrue();
  }

  @Test
  void testAddItem_outOfStock_setsNotInStock() {
    cart.addItem(item1, false);
    List<CartItem> items = cart.getCartItemList();
    assertThat(items.get(0).isInStock()).isFalse();
  }

  @Test
  void testRemoveItemById_existingItem_removesAndReturnsItem() {
    cart.addItem(item1, true);
    Item removed = cart.removeItemById("EST-1");
    assertThat(removed).isEqualTo(item1);
    assertThat(cart.getNumberOfItems()).isZero();
    assertThat(cart.containsItemId("EST-1")).isFalse();
  }

  @Test
  void testRemoveItemById_nonExistingItem_returnsNull() {
    Item removed = cart.removeItemById("NONEXISTENT");
    assertThat(removed).isNull();
  }

  @Test
  void testIncrementQuantityByItemId_incrementsQuantity() {
    cart.addItem(item1, true);
    cart.incrementQuantityByItemId("EST-1");
    List<CartItem> items = cart.getCartItemList();
    assertThat(items.get(0).getQuantity()).isEqualTo(2);
  }

  @Test
  void testSetQuantityByItemId_setsQuantity() {
    cart.addItem(item1, true);
    cart.setQuantityByItemId("EST-1", 5);
    List<CartItem> items = cart.getCartItemList();
    assertThat(items.get(0).getQuantity()).isEqualTo(5);
  }

  @Test
  void testGetSubTotal_emptyCart_returnsZero() {
    assertThat(cart.getSubTotal()).isEqualByComparingTo(BigDecimal.ZERO);
  }

  @Test
  void testGetSubTotal_singleItem() {
    cart.addItem(item1, true);
    cart.setQuantityByItemId("EST-1", 2);
    // 16.50 * 2 = 33.00
    assertThat(cart.getSubTotal()).isEqualByComparingTo(new BigDecimal("33.00"));
  }

  @Test
  void testGetSubTotal_multipleItems() {
    cart.addItem(item1, true);
    cart.setQuantityByItemId("EST-1", 2);
    cart.addItem(item2, true);
    cart.setQuantityByItemId("EST-2", 3);
    // 16.50*2 + 10.00*3 = 33.00 + 30.00 = 63.00
    assertThat(cart.getSubTotal()).isEqualByComparingTo(new BigDecimal("63.00"));
  }

  @Test
  void testGetCartItems_returnsIterator() {
    cart.addItem(item1, true);
    Iterator<CartItem> iter = cart.getCartItems();
    assertThat(iter).isNotNull();
    assertThat(iter.hasNext()).isTrue();
  }

  @Test
  void testGetAllCartItems_returnsIterator() {
    cart.addItem(item1, true);
    cart.addItem(item2, true);
    Iterator<CartItem> iter = cart.getAllCartItems();
    int count = 0;
    while (iter.hasNext()) {
      iter.next();
      count++;
    }
    assertThat(count).isEqualTo(2);
  }

  @Test
  void testGetCartItemList_returnsAllItems() {
    cart.addItem(item1, true);
    cart.addItem(item2, true);
    List<CartItem> list = cart.getCartItemList();
    assertThat(list).hasSize(2);
  }

  @Test
  void testAddItem_firstTimeQuantityIsOne() {
    cart.addItem(item1, true);
    List<CartItem> items = cart.getCartItemList();
    assertThat(items.get(0).getQuantity()).isEqualTo(1);
  }

  @Test
  void testRemoveItemById_afterRemoval_cartIsEmpty() {
    cart.addItem(item1, true);
    cart.removeItemById("EST-1");
    assertThat(cart.getNumberOfItems()).isZero();
    assertThat(cart.getCartItemList()).isEmpty();
  }
}
