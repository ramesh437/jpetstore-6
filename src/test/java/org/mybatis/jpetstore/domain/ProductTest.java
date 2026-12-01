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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The Class ProductTest.
 */
class ProductTest {

  /** The product. */
  private Product product;

  /**
   * Sets up the test fixture.
   */
  @BeforeEach
  void setUp() {
    product = new Product();
  }

  /**
   * Test set and get product id trims whitespace.
   */
  @Test
  void testSetAndGetProductIdTrimsWhitespace() {
    // act
    product.setProductId("  FI-SW-01  ");

    // assert
    assertThat(product.getProductId()).isEqualTo("FI-SW-01");
  }

  /**
   * Test set and get product id no whitespace.
   */
  @Test
  void testSetAndGetProductIdNoWhitespace() {
    // act
    product.setProductId("FI-SW-01");

    // assert
    assertThat(product.getProductId()).isEqualTo("FI-SW-01");
  }

  /**
   * Test set and get category id.
   */
  @Test
  void testSetAndGetCategoryId() {
    // act
    product.setCategoryId("FISH");

    // assert
    assertThat(product.getCategoryId()).isEqualTo("FISH");
  }

  /**
   * Test set and get name.
   */
  @Test
  void testSetAndGetName() {
    // act
    product.setName("Angelfish");

    // assert
    assertThat(product.getName()).isEqualTo("Angelfish");
  }

  /**
   * Test set and get description.
   */
  @Test
  void testSetAndGetDescription() {
    // arrange
    String description = "<image src=\"/jpetstore/images/fish1.gif\">Salt Water fish from Australia";

    // act
    product.setDescription(description);

    // assert
    assertThat(product.getDescription()).isEqualTo(description);
  }

  /**
   * Test to string returns name.
   */
  @Test
  void testToStringReturnsName() {
    // arrange
    product.setName("Angelfish");

    // act
    String result = product.toString();

    // assert
    assertThat(result).isEqualTo("Angelfish");
  }

  /**
   * Test default values are null.
   */
  @Test
  void testDefaultValuesAreNull() {
    // assert
    assertThat(product.getProductId()).isNull();
    assertThat(product.getCategoryId()).isNull();
    assertThat(product.getName()).isNull();
    assertThat(product.getDescription()).isNull();
  }

  /**
   * Test full product population.
   */
  @Test
  void testFullProductPopulation() {
    // arrange & act
    product.setProductId("FI-FW-01");
    product.setCategoryId("FISH");
    product.setName("Koi");
    product.setDescription("<image src=\"/jpetstore/images/fish3.gif\">Fresh Water fish from Japan");

    // assert
    assertThat(product.getProductId()).isEqualTo("FI-FW-01");
    assertThat(product.getCategoryId()).isEqualTo("FISH");
    assertThat(product.getName()).isEqualTo("Koi");
    assertThat(product.getDescription()).isEqualTo("<image src=\"/jpetstore/images/fish3.gif\">Fresh Water fish from Japan");
  }
}
