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
 * Unit tests for {@link Product}.
 */
class ProductTest {

  private Product product;

  @BeforeEach
  void setUp() {
    product = new Product();
  }

  @Test
  void testDefaultConstructor_createsNonNullInstance() {
    assertThat(product).isNotNull();
  }

  @Test
  void testSetAndGetProductId_trimmed() {
    product.setProductId("  FI-SW-01  ");
    assertThat(product.getProductId()).isEqualTo("FI-SW-01");
  }

  @Test
  void testSetAndGetProductId_noWhitespace() {
    product.setProductId("FI-SW-01");
    assertThat(product.getProductId()).isEqualTo("FI-SW-01");
  }

  @Test
  void testSetAndGetCategoryId() {
    product.setCategoryId("FISH");
    assertThat(product.getCategoryId()).isEqualTo("FISH");
  }

  @Test
  void testSetAndGetName() {
    product.setName("Angelfish");
    assertThat(product.getName()).isEqualTo("Angelfish");
  }

  @Test
  void testSetAndGetDescription() {
    product.setDescription("Salt Water fish from Australia");
    assertThat(product.getDescription()).isEqualTo("Salt Water fish from Australia");
  }

  @Test
  void testToString_returnsName() {
    product.setName("Goldfish");
    assertThat(product.toString()).isEqualTo("Goldfish");
  }

  @Test
  void testDefaultValues_areNull() {
    assertThat(product.getProductId()).isNull();
    assertThat(product.getCategoryId()).isNull();
    assertThat(product.getName()).isNull();
    assertThat(product.getDescription()).isNull();
  }

  @Test
  void testSetProductId_leadingSpaces() {
    product.setProductId("   K9-BD-01");
    assertThat(product.getProductId()).isEqualTo("K9-BD-01");
  }

  @Test
  void testSetName_null() {
    product.setName(null);
    assertThat(product.getName()).isNull();
  }

  @Test
  void testSetDescription_empty() {
    product.setDescription("");
    assertThat(product.getDescription()).isEmpty();
  }

  @Test
  void testFullProductPopulation() {
    product.setProductId("K9-DL-01");
    product.setCategoryId("DOGS");
    product.setName("Dalmation");
    product.setDescription("Great family dog");
    assertThat(product.getProductId()).isEqualTo("K9-DL-01");
    assertThat(product.getCategoryId()).isEqualTo("DOGS");
    assertThat(product.getName()).isEqualTo("Dalmation");
    assertThat(product.getDescription()).isEqualTo("Great family dog");
    assertThat(product.toString()).isEqualTo("Dalmation");
  }
}
