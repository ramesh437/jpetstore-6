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

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link Sequence}.
 */
class SequenceTest {

  @Test
  void testDefaultConstructor_createsNonNullInstance() {
    Sequence sequence = new Sequence();
    assertThat(sequence).isNotNull();
  }

  @Test
  void testParameterizedConstructor_setsNameAndNextId() {
    Sequence sequence = new Sequence("ordernum", 1001);
    assertThat(sequence.getName()).isEqualTo("ordernum");
    assertThat(sequence.getNextId()).isEqualTo(1001);
  }

  @Test
  void testSetAndGetName() {
    Sequence sequence = new Sequence();
    sequence.setName("ordernum");
    assertThat(sequence.getName()).isEqualTo("ordernum");
  }

  @Test
  void testSetAndGetNextId() {
    Sequence sequence = new Sequence();
    sequence.setNextId(42);
    assertThat(sequence.getNextId()).isEqualTo(42);
  }

  @Test
  void testDefaultConstructor_defaultValues() {
    Sequence sequence = new Sequence();
    assertThat(sequence.getName()).isNull();
    assertThat(sequence.getNextId()).isZero();
  }

  @Test
  void testParameterizedConstructor_withNegativeId() {
    Sequence sequence = new Sequence("ordernum", -1);
    assertThat(sequence.getName()).isEqualTo("ordernum");
    assertThat(sequence.getNextId()).isEqualTo(-1);
  }

  @Test
  void testSetName_null() {
    Sequence sequence = new Sequence();
    sequence.setName(null);
    assertThat(sequence.getName()).isNull();
  }

  @Test
  void testSetNextId_zero() {
    Sequence sequence = new Sequence();
    sequence.setNextId(0);
    assertThat(sequence.getNextId()).isZero();
  }

  @Test
  void testSetNextId_largeValue() {
    Sequence sequence = new Sequence();
    sequence.setNextId(Integer.MAX_VALUE);
    assertThat(sequence.getNextId()).isEqualTo(Integer.MAX_VALUE);
  }

  @Test
  void testParameterizedConstructor_emptyName() {
    Sequence sequence = new Sequence("", 5);
    assertThat(sequence.getName()).isEmpty();
    assertThat(sequence.getNextId()).isEqualTo(5);
  }
}
