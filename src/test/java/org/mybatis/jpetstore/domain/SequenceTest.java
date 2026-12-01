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

import org.junit.jupiter.api.Test;

/**
 * The Class SequenceTest.
 */
class SequenceTest {

  /**
   * Test default constructor.
   */
  @Test
  void testDefaultConstructor() {
    // act
    Sequence sequence = new Sequence();

    // assert
    assertThat(sequence.getName()).isNull();
    assertThat(sequence.getNextId()).isZero();
  }

  /**
   * Test parameterized constructor.
   */
  @Test
  void testParameterizedConstructor() {
    // act
    Sequence sequence = new Sequence("ordernum", 1000);

    // assert
    assertThat(sequence.getName()).isEqualTo("ordernum");
    assertThat(sequence.getNextId()).isEqualTo(1000);
  }

  /**
   * Test set and get name.
   */
  @Test
  void testSetAndGetName() {
    // arrange
    Sequence sequence = new Sequence();

    // act
    sequence.setName("ordernum");

    // assert
    assertThat(sequence.getName()).isEqualTo("ordernum");
  }

  /**
   * Test set and get next id.
   */
  @Test
  void testSetAndGetNextId() {
    // arrange
    Sequence sequence = new Sequence();

    // act
    sequence.setNextId(500);

    // assert
    assertThat(sequence.getNextId()).isEqualTo(500);
  }

  /**
   * Test set next id zero.
   */
  @Test
  void testSetNextIdZero() {
    // arrange
    Sequence sequence = new Sequence("test", 100);

    // act
    sequence.setNextId(0);

    // assert
    assertThat(sequence.getNextId()).isZero();
  }

  /**
   * Test set next id negative.
   */
  @Test
  void testSetNextIdNegative() {
    // arrange
    Sequence sequence = new Sequence();

    // act
    sequence.setNextId(-1);

    // assert
    assertThat(sequence.getNextId()).isEqualTo(-1);
  }

  /**
   * Test parameterized constructor with negative id.
   */
  @Test
  void testParameterizedConstructorWithNegativeId() {
    // act
    Sequence sequence = new Sequence("ordernum", -1);

    // assert
    assertThat(sequence.getName()).isEqualTo("ordernum");
    assertThat(sequence.getNextId()).isEqualTo(-1);
  }

  /**
   * Test update name after construction.
   */
  @Test
  void testUpdateNameAfterConstruction() {
    // arrange
    Sequence sequence = new Sequence("original", 100);

    // act
    sequence.setName("updated");

    // assert
    assertThat(sequence.getName()).isEqualTo("updated");
  }

  /**
   * Test increment next id.
   */
  @Test
  void testIncrementNextId() {
    // arrange
    Sequence sequence = new Sequence("ordernum", 1000);

    // act
    sequence.setNextId(sequence.getNextId() + 1);

    // assert
    assertThat(sequence.getNextId()).isEqualTo(1001);
  }
}
