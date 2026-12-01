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
 * The Class CategoryTest.
 */
class CategoryTest {

  /** The category. */
  private Category category;

  /**
   * Sets up the test fixture.
   */
  @BeforeEach
  void setUp() {
    category = new Category();
  }

  /**
   * Test set and get category id trims whitespace.
   */
  @Test
  void testSetAndGetCategoryIdTrimsWhitespace() {
    // act
    category.setCategoryId("  FISH  ");

    // assert
    assertThat(category.getCategoryId()).isEqualTo("FISH");
  }

  /**
   * Test set and get category id no whitespace.
   */
  @Test
  void testSetAndGetCategoryIdNoWhitespace() {
    // act
    category.setCategoryId("FISH");

    // assert
    assertThat(category.getCategoryId()).isEqualTo("FISH");
  }

  /**
   * Test set and get name.
   */
  @Test
  void testSetAndGetName() {
    // act
    category.setName("Fish");

    // assert
    assertThat(category.getName()).isEqualTo("Fish");
  }

  /**
   * Test set and get description.
   */
  @Test
  void testSetAndGetDescription() {
    // arrange
    String description = "<image src=\"/jpetstore/images/fish_icon.gif\">Fish";

    // act
    category.setDescription(description);

    // assert
    assertThat(category.getDescription()).isEqualTo(description);
  }

  /**
   * Test to string returns category id.
   */
  @Test
  void testToStringReturnsCategoryId() {
    // arrange
    category.setCategoryId("DOGS");

    // act
    String result = category.toString();

    // assert
    assertThat(result).isEqualTo("DOGS");
  }

  /**
   * Test default values are null.
   */
  @Test
  void testDefaultValuesAreNull() {
    // assert
    assertThat(category.getCategoryId()).isNull();
    assertThat(category.getName()).isNull();
    assertThat(category.getDescription()).isNull();
  }

  /**
   * Test full category population.
   */
  @Test
  void testFullCategoryPopulation() {
    // arrange & act
    category.setCategoryId("BIRDS");
    category.setName("Birds");
    category.setDescription("<image src=\"/jpetstore/images/birds_icon.gif\">Birds");

    // assert
    assertThat(category.getCategoryId()).isEqualTo("BIRDS");
    assertThat(category.getName()).isEqualTo("Birds");
    assertThat(category.getDescription()).isEqualTo("<image src=\"/jpetstore/images/birds_icon.gif\">Birds");
  }
}
