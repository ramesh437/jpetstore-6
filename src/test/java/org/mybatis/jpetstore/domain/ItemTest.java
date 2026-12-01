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
 * The Class ItemTest.
 */
class ItemTest {

  /** The item. */
  private Item item;

  /**
   * Sets up the test fixture.
   */
  @BeforeEach
  void setUp() {
    item = new Item();
  }

  /**
   * Test set and get item id trims whitespace.
   */
  @Test
  void testSetAndGetItemIdTrimsWhitespace() {
    // act
    item.setItemId("  EST-1  ");

    // assert
    assertThat(item.getItemId()).isEqualTo("EST-1");
  }

  /**
   * Test set and get item id no whitespace.
   */
  @Test
  void testSetAndGetItemIdNoWhitespace() {
    // act
    item.setItemId("EST-1");

    // assert
    assertThat(item.getItemId()).isEqualTo("EST-1");
  }

  /**
   * Test set and get list price.
   */
  @Test
  void testSetAndGetListPrice() {
    // arrange
    BigDecimal price = new BigDecimal("16.50");

    // act
    item.setListPrice(price);

    // assert
    assertThat(item.getListPrice()).isEqualTo(price);
  }

  /**
   * Test set and get unit cost.
   */
  @Test
  void testSetAndGetUnitCost() {
    // arrange
    BigDecimal cost = new BigDecimal("10.00");

    // act
    item.setUnitCost(cost);

    // assert
    assertThat(item.getUnitCost()).isEqualTo(cost);
  }

  /**
   * Test set and get supplier id.
   */
  @Test
  void testSetAndGetSupplierId() {
    // act
    item.setSupplierId(1);

    // assert
    assertThat(item.getSupplierId()).isEqualTo(1);
  }

  /**
   * Test set and get status.
   */
  @Test
  void testSetAndGetStatus() {
    // act
    item.setStatus("P");

    // assert
    assertThat(item.getStatus()).isEqualTo("P");
  }

  /**
   * Test set and get attribute1.
   */
  @Test
  void testSetAndGetAttribute1() {
    // act
    item.setAttribute1("Large");

    // assert
    assertThat(item.getAttribute1()).isEqualTo("Large");
  }

  /**
   * Test set and get attribute2.
   */
  @Test
  void testSetAndGetAttribute2() {
    // act
    item.setAttribute2("Blue");

    // assert
    assertThat(item.getAttribute2()).isEqualTo("Blue");
  }

  /**
   * Test set and get attribute3.
   */
  @Test
  void testSetAndGetAttribute3() {
    // act
    item.setAttribute3("Male");

    // assert
    assertThat(item.getAttribute3()).isEqualTo("Male");
  }

  /**
   * Test set and get attribute4.
   */
  @Test
  void testSetAndGetAttribute4() {
    // act
    item.setAttribute4("Adult");

    // assert
    assertThat(item.getAttribute4()).isEqualTo("Adult");
  }

  /**
   * Test set and get attribute5.
   */
  @Test
  void testSetAndGetAttribute5() {
    // act
    item.setAttribute5("Domestic");

    // assert
    assertThat(item.getAttribute5()).isEqualTo("Domestic");
  }

  /**
   * Test set and get product.
   */
  @Test
  void testSetAndGetProduct() {
    // arrange
    Product product = new Product();
    product.setProductId("FI-SW-01");

    // act
    item.setProduct(product);

    // assert
    assertThat(item.getProduct()).isSameAs(product);
  }

  /**
   * Test set and get quantity.
   */
  @Test
  void testSetAndGetQuantity() {
    // act
    item.setQuantity(100);

    // assert
    assertThat(item.getQuantity()).isEqualTo(100);
  }

  /**
   * Test to string.
   */
  @Test
  void testToString() {
    // arrange
    Product product = new Product();
    product.setProductId("FI-SW-01");
    item.setItemId("EST-1");
    item.setProduct(product);

    // act
    String result = item.toString();

    // assert
    assertThat(result).isEqualTo("(EST-1-FI-SW-01)");
  }

  /**
   * Test default values.
   */
  @Test
  void testDefaultValues() {
    // assert
    assertThat(item.getItemId()).isNull();
    assertThat(item.getListPrice()).isNull();
    assertThat(item.getUnitCost()).isNull();
    assertThat(item.getSupplierId()).isZero();
    assertThat(item.getStatus()).isNull();
    assertThat(item.getAttribute1()).isNull();
    assertThat(item.getAttribute2()).isNull();
    assertThat(item.getAttribute3()).isNull();
    assertThat(item.getAttribute4()).isNull();
    assertThat(item.getAttribute5()).isNull();
    assertThat(item.getProduct()).isNull();
    assertThat(item.getQuantity()).isZero();
  }
}
