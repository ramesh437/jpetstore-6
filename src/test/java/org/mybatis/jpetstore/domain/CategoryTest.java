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

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link Category}.
 */
class CategoryTest {

  private Category category;

  @BeforeEach
  void setUp() {
    category = new Category();
  }

  @Test
  void testDefaultConstructor_createsNonNullInstance() {
    assertThat(category).isNotNull();
  }

  @Test
  void testSetAndGetCategoryId_trimmed() {
    category.setCategoryId("  FISH  ");
    assertThat(category.getCategoryId()).isEqualTo("FISH");
  }

  @Test
  void testSetAndGetCategoryId_noWhitespace() {
    category.setCategoryId("DOGS");
    assertThat(category.getCategoryId()).isEqualTo("DOGS");
  }

  @Test
  void testSetAndGetName() {
    category.setName("Fish");
    assertThat(category.getName()).isEqualTo("Fish");
  }

  @Test
  void testSetAndGetDescription() {
    category.setDescription("Any of numerous cold-blooded aquatic vertebrates.");
    assertThat(category.getDescription()).isEqualTo("Any of numerous cold-blooded aquatic vertebrates.");
  }

  @Test
  void testToString_returnsCategoryId() {
    category.setCategoryId("CATS");
    assertThat(category.toString()).isEqualTo("CATS");
  }

  @Test
  void testDefaultValues_areNull() {
    assertThat(category.getName()).isNull();
    assertThat(category.getDescription()).isNull();
  }

  @Test
  void testSetName_null() {
    category.setName(null);
    assertThat(category.getName()).isNull();
  }

  @Test
  void testSetDescription_empty() {
    category.setDescription("");
    assertThat(category.getDescription()).isEmpty();
  }

  @Test
  void testSetCategoryId_leadingAndTrailingSpaces() {
    category.setCategoryId("   REPTILES   ");
    assertThat(category.getCategoryId()).isEqualTo("REPTILES");
  }

  @Test
  void testFullCategoryPopulation() {
    category.setCategoryId("BIRDS");
    category.setName("Birds");
    category.setDescription("A warm-blooded egg-laying vertebrate.");
    assertThat(category.getCategoryId()).isEqualTo("BIRDS");
    assertThat(category.getName()).isEqualTo("Birds");
    assertThat(category.getDescription()).isEqualTo("A warm-blooded egg-laying vertebrate.");
    assertThat(category.toString()).isEqualTo("BIRDS");
  }
}
