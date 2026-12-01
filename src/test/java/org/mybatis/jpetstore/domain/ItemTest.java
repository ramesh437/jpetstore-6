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
 * Unit tests for {@link Item}.
 */
class ItemTest {

  private Item item;
  private Product product;

  @BeforeEach
  void setUp() {
    item = new Item();
    product = new Product();
    product.setProductId("FI-SW-01");
    product.setName("Angelfish");
  }

  @Test
  void testDefaultConstructor_createsNonNullInstance() {
    assertThat(item).isNotNull();
  }

  @Test
  void testSetAndGetItemId_trimmed() {
    item.setItemId("  EST-1  ");
    assertThat(item.getItemId()).isEqualTo("EST-1");
  }

  @Test
  void testSetAndGetItemId_noWhitespace() {
    item.setItemId("EST-1");
    assertThat(item.getItemId()).isEqualTo("EST-1");
  }

  @Test
  void testSetAndGetListPrice() {
    item.setListPrice(new BigDecimal("16.50"));
    assertThat(item.getListPrice()).isEqualByComparingTo(new BigDecimal("16.50"));
  }

  @Test
  void testSetAndGetUnitCost() {
    item.setUnitCost(new BigDecimal("10.00"));
    assertThat(item.getUnitCost()).isEqualByComparingTo(new BigDecimal("10.00"));
  }

  @Test
  void testSetAndGetSupplierId() {
    item.setSupplierId(1);
    assertThat(item.getSupplierId()).isEqualTo(1);
  }

  @Test
  void testSetAndGetStatus() {
    item.setStatus("EST");
    assertThat(item.getStatus()).isEqualTo("EST");
  }

  @Test
  void testSetAndGetAttribute1() {
    item.setAttribute1("Large");
    assertThat(item.getAttribute1()).isEqualTo("Large");
  }

  @Test
  void testSetAndGetAttribute2() {
    item.setAttribute2("Spotted");
    assertThat(item.getAttribute2()).isEqualTo("Spotted");
  }

  @Test
  void testSetAndGetAttribute3() {
    item.setAttribute3("Male");
    assertThat(item.getAttribute3()).isEqualTo("Male");
  }

  @Test
  void testSetAndGetAttribute4() {
    item.setAttribute4("Adult");
    assertThat(item.getAttribute4()).isEqualTo("Adult");
  }

  @Test
  void testSetAndGetAttribute5() {
    item.setAttribute5("Healthy");
    assertThat(item.getAttribute5()).isEqualTo("Healthy");
  }

  @Test
  void testSetAndGetProduct() {
    item.setProduct(product);
    assertThat(item.getProduct()).isEqualTo(product);
    assertThat(item.getProduct().getProductId()).isEqualTo("FI-SW-01");
  }

  @Test
  void testSetAndGetQuantity() {
    item.setQuantity(10);
    assertThat(item.getQuantity()).isEqualTo(10);
  }

  @Test
  void testToString_returnsItemIdAndProductId() {
    item.setItemId("EST-1");
    item.setProduct(product);
    assertThat(item.toString()).isEqualTo("(EST-1-FI-SW-01)");
  }

  @Test
  void testDefaultValues_areNull() {
    assertThat(item.getItemId()).isNull();
    assertThat(item.getListPrice()).isNull();
    assertThat(item.getUnitCost()).isNull();
    assertThat(item.getStatus()).isNull();
    assertThat(item.getProduct()).isNull();
  }

  @Test
  void testDefaultIntValues_areZero() {
    assertThat(item.getSupplierId()).isZero();
    assertThat(item.getQuantity()).isZero();
  }

  @Test
  void testSetItemId_leadingTrailingSpaces() {
    item.setItemId("   EST-2   ");
    assertThat(item.getItemId()).isEqualTo("EST-2");
  }

  @Test
  void testFullItemPopulation() {
    item.setItemId("EST-1");
    item.setListPrice(new BigDecimal("16.50"));
    item.setUnitCost(new BigDecimal("10.00"));
    item.setSupplierId(1);
    item.setStatus("EST");
    item.setAttribute1("Large");
    item.setAttribute2("Spotted");
    item.setAttribute3("Male");
    item.setAttribute4("Adult");
    item.setAttribute5("Healthy");
    item.setProduct(product);
    item.setQuantity(100);

    assertThat(item.getItemId()).isEqualTo("EST-1");
    assertThat(item.getListPrice()).isEqualByComparingTo(new BigDecimal("16.50"));
    assertThat(item.getUnitCost()).isEqualByComparingTo(new BigDecimal("10.00"));
    assertThat(item.getSupplierId()).isEqualTo(1);
    assertThat(item.getStatus()).isEqualTo("EST");
    assertThat(item.getAttribute1()).isEqualTo("Large");
    assertThat(item.getAttribute2()).isEqualTo("Spotted");
    assertThat(item.getAttribute3()).isEqualTo("Male");
    assertThat(item.getAttribute4()).isEqualTo("Adult");
    assertThat(item.getAttribute5()).isEqualTo("Healthy");
    assertThat(item.getProduct()).isEqualTo(product);
    assertThat(item.getQuantity()).isEqualTo(100);
  }
}
