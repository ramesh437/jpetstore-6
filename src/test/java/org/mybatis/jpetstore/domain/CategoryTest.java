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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Comprehensive unit tests for the Category domain class.
 */
class CategoryTest {

  /** The category under test. */
  private Category category;

  /**
   * Sets up a fresh Category before each test.
   */
  @BeforeEach
  void setUp() {
    category = new Category();
  }

  // -------------------------------------------------------------------------
  // Default state
  // -------------------------------------------------------------------------

  /**
   * defaultConstructor_createsCategoryWithNullFields.
   */
  @Test
  void defaultConstructor_createsCategoryWithNullFields() {
    Category c = new Category();
    assertNotNull(c);
    assertNull(c.getCategoryId());
    assertNull(c.getName());
    assertNull(c.getDescription());
  }

  // -------------------------------------------------------------------------
  // setCategoryId / getCategoryId  (trims whitespace)
  // -------------------------------------------------------------------------

  /**
   * setCategoryId_withPaddedString_trimmedValueIsStored.
   */
  @Test
  void setCategoryId_withPaddedString_trimmedValueIsStored() {
    category.setCategoryId("  FISH  ");
    assertEquals("FISH", category.getCategoryId());
  }

  /**
   * setCategoryId_withExactString_storedAsIs.
   */
  @Test
  void setCategoryId_withExactString_storedAsIs() {
    category.setCategoryId("FISH");
    assertEquals("FISH", category.getCategoryId());
  }

  /**
   * setCategoryId_withEmptyString_storesEmpty.
   */
  @Test
  void setCategoryId_withEmptyString_storesEmpty() {
    category.setCategoryId("");
    assertEquals("", category.getCategoryId());
  }

  // -------------------------------------------------------------------------
  // name
  // -------------------------------------------------------------------------

  /**
   * setName_and_getName_roundTrip.
   */
  @Test
  void setName_and_getName_roundTrip() {
    category.setName("Fish");
    assertEquals("Fish", category.getName());
  }

  /**
   * setName_withNull_storesNull.
   */
  @Test
  void setName_withNull_storesNull() {
    category.setName(null);
    assertNull(category.getName());
  }

  // -------------------------------------------------------------------------
  // description
  // -------------------------------------------------------------------------

  /**
   * setDescription_and_getDescription_roundTrip.
   */
  @Test
  void setDescription_and_getDescription_roundTrip() {
    category.setDescription("Any of numerous cold-blooded aquatic vertebrates");
    assertEquals("Any of numerous cold-blooded aquatic vertebrates", category.getDescription());
  }

  /**
   * setDescription_withNull_storesNull.
   */
  @Test
  void setDescription_withNull_storesNull() {
    category.setDescription(null);
    assertNull(category.getDescription());
  }

  // -------------------------------------------------------------------------
  // toString
  // -------------------------------------------------------------------------

  /**
   * toString_returnsCategoryId.
   */
  @Test
  void toString_returnsCategoryId() {
    category.setCategoryId("FISH");
    assertEquals("FISH", category.toString());
  }

  /**
   * toString_withNullCategoryId_returnsNull.
   */
  @Test
  void toString_withNullCategoryId_returnsNull() {
    assertNull(category.toString());
  }

  // -------------------------------------------------------------------------
  // Full population
  // -------------------------------------------------------------------------

  /**
   * fullyPopulatedCategory_allGettersReturnExpectedValues.
   */
  @Test
  void fullyPopulatedCategory_allGettersReturnExpectedValues() {
    category.setCategoryId("DOGS");
    category.setName("Dogs");
    category.setDescription("Man's best friend");

    assertThat(category.getCategoryId()).isEqualTo("DOGS");
    assertThat(category.getName()).isEqualTo("Dogs");
    assertThat(category.getDescription()).isEqualTo("Man's best friend");
  }

  // -------------------------------------------------------------------------
  // Serializable
  // -------------------------------------------------------------------------

  /**
   * category_isSerializable.
   */
  @Test
  void category_isSerializable() {
    assertThat(category).isInstanceOf(java.io.Serializable.class);
  }
}
