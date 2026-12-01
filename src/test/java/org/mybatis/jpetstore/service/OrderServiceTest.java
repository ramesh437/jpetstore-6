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
package org.mybatis.jpetstore.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.LineItem;
import org.mybatis.jpetstore.domain.Order;
import org.mybatis.jpetstore.domain.Sequence;
import org.mybatis.jpetstore.mapper.ItemMapper;
import org.mybatis.jpetstore.mapper.LineItemMapper;
import org.mybatis.jpetstore.mapper.OrderMapper;
import org.mybatis.jpetstore.mapper.SequenceMapper;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link OrderService}.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

  @Mock
  private ItemMapper itemMapper;

  @Mock
  private OrderMapper orderMapper;

  @Mock
  private SequenceMapper sequenceMapper;

  @Mock
  private LineItemMapper lineItemMapper;

  @InjectMocks
  private OrderService orderService;

  private Order order;
  private Item item;
  private LineItem lineItem;
  private Sequence sequence;

  @BeforeEach
  void setUp() {
    item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new BigDecimal("16.50"));

    lineItem = new LineItem();
    lineItem.setItemId("EST-1");
    lineItem.setQuantity(2);
    lineItem.setItem(item);

    order = new Order();
    order.setUsername("testuser");
    order.addLineItem(lineItem);

    sequence = new Sequence("ordernum", 1001);
  }

  @Test
  void testGetNextId_returnsNextId() {
    when(sequenceMapper.getSequence(any(Sequence.class))).thenReturn(sequence);
    doNothing().when(sequenceMapper).updateSequence(any(Sequence.class));

    int nextId = orderService.getNextId("ordernum");

    assertThat(nextId).isEqualTo(1001);
    verify(sequenceMapper, times(1)).getSequence(any(Sequence.class));
    verify(sequenceMapper, times(1)).updateSequence(any(Sequence.class));
  }

  @Test
  void testGetNextId_nullSequence_throwsIllegalArgumentException() {
    when(sequenceMapper.getSequence(any(Sequence.class))).thenReturn(null);

    assertThatThrownBy(() -> orderService.getNextId("ordernum"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("ordernum");
  }

  @Test
  void testGetNextId_updatesSequenceWithIncrementedId() {
    when(sequenceMapper.getSequence(any(Sequence.class))).thenReturn(sequence);
    doNothing().when(sequenceMapper).updateSequence(any(Sequence.class));

    orderService.getNextId("ordernum");

    ArgumentCaptor<Sequence> captor = ArgumentCaptor.forClass(Sequence.class);
    verify(sequenceMapper).updateSequence(captor.capture());
    assertThat(captor.getValue().getNextId()).isEqualTo(1002);
    assertThat(captor.getValue().getName()).isEqualTo("ordernum");
  }

  @Test
  void testInsertOrder_setsOrderIdAndCallsMappers() {
    when(sequenceMapper.getSequence(any(Sequence.class))).thenReturn(sequence);
    doNothing().when(sequenceMapper).updateSequence(any(Sequence.class));
    doNothing().when(itemMapper).updateInventoryQuantity(anyMap());
    doNothing().when(orderMapper).insertOrder(order);
    doNothing().when(orderMapper).insertOrderStatus(order);
    doNothing().when(lineItemMapper).insertLineItem(any(LineItem.class));

    orderService.insertOrder(order);

    assertThat(order.getOrderId()).isEqualTo(1001);
    verify(orderMapper, times(1)).insertOrder(order);
    verify(orderMapper, times(1)).insertOrderStatus(order);
    verify(lineItemMapper, times(1)).insertLineItem(any(LineItem.class));
    verify(itemMapper, times(1)).updateInventoryQuantity(anyMap());
  }

  @Test
  void testInsertOrder_setsLineItemOrderId() {
    when(sequenceMapper.getSequence(any(Sequence.class))).thenReturn(sequence);
    doNothing().when(sequenceMapper).updateSequence(any(Sequence.class));
    doNothing().when(itemMapper).updateInventoryQuantity(anyMap());
    doNothing().when(orderMapper).insertOrder(order);
    doNothing().when(orderMapper).insertOrderStatus(order);
    doNothing().when(lineItemMapper).insertLineItem(any(LineItem.class));

    orderService.insertOrder(order);

    assertThat(order.getLineItems().get(0).getOrderId()).isEqualTo(1001);
  }

  @Test
  void testGetOrder_returnsOrderWithLineItemsAndItems() {
    Order fetchedOrder = new Order();
    fetchedOrder.setOrderId(1001);
    fetchedOrder.setUsername("testuser");

    List<LineItem> lineItems = Arrays.asList(lineItem);

    when(orderMapper.getOrder(1001)).thenReturn(fetchedOrder);
    when(lineItemMapper.getLineItemsByOrderId(1001)).thenReturn(lineItems);
    when(itemMapper.getItem("EST-1")).thenReturn(item);
    when(itemMapper.getInventoryQuantity("EST-1")).thenReturn(10);

    Order result = orderService.getOrder(1001);

    assertThat(result).isNotNull();
    assertThat(result.getOrderId()).isEqualTo(1001);
    assertThat(result.getLineItems()).hasSize(1);
    verify(orderMapper, times(1)).getOrder(1001);
    verify(lineItemMapper, times(1)).getLineItemsByOrderId(1001);
    verify(itemMapper, times(1)).getItem("EST-1");
    verify(itemMapper, times(1)).getInventoryQuantity("EST-1");
  }

  @Test
  void testGetOrder_setsItemQuantityFromInventory() {
    Order fetchedOrder = new Order();
    fetchedOrder.setOrderId(1001);

    when(orderMapper.getOrder(1001)).thenReturn(fetchedOrder);
    when(lineItemMapper.getLineItemsByOrderId(1001)).thenReturn(Arrays.asList(lineItem));
    when(itemMapper.getItem("EST-1")).thenReturn(item);
    when(itemMapper.getInventoryQuantity("EST-1")).thenReturn(25);

    orderService.getOrder(1001);

    assertThat(item.getQuantity()).isEqualTo(25);
  }

  @Test
  void testGetOrdersByUsername_returnsOrders() {
    List<Order> orders = Arrays.asList(order);
    when(orderMapper.getOrdersByUsername("testuser")).thenReturn(orders);

    List<Order> result = orderService.getOrdersByUsername("testuser");

    assertThat(result).hasSize(1);
    verify(orderMapper, times(1)).getOrdersByUsername("testuser");
  }

  @Test
  void testGetOrdersByUsername_emptyList() {
    when(orderMapper.getOrdersByUsername("unknown")).thenReturn(Collections.emptyList());
    List<Order> result = orderService.getOrdersByUsername("unknown");
    assertThat(result).isEmpty();
  }

  @Test
  void testInsertOrder_withMultipleLineItems_updatesInventoryForEach() {
    Item item2 = new Item();
    item2.setItemId("EST-2");
    item2.setListPrice(new BigDecimal("10.00"));

    LineItem lineItem2 = new LineItem();
    lineItem2.setItemId("EST-2");
    lineItem2.setQuantity(3);
    lineItem2.setItem(item2);

    order.addLineItem(lineItem2);

    when(sequenceMapper.getSequence(any(Sequence.class))).thenReturn(sequence);
    doNothing().when(sequenceMapper).updateSequence(any(Sequence.class));
    doNothing().when(itemMapper).updateInventoryQuantity(anyMap());
    doNothing().when(orderMapper).insertOrder(order);
    doNothing().when(orderMapper).insertOrderStatus(order);
    doNothing().when(lineItemMapper).insertLineItem(any(LineItem.class));

    orderService.insertOrder(order);

    verify(itemMapper, times(2)).updateInventoryQuantity(anyMap());
    verify(lineItemMapper, times(2)).insertLineItem(any(LineItem.class));
  }
}
