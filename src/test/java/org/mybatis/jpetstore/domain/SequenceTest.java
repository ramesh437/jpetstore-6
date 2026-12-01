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

import org.junit.jupiter.api.Test;

/**
 * Comprehensive unit tests for the Sequence domain class.
 */
class SequenceTest {

  // -------------------------------------------------------------------------
  // Default constructor
  // -------------------------------------------------------------------------

  /**
   * defaultConstructor_createsSequenceWithNullNameAndZeroNextId.
   */
  @Test
  void defaultConstructor_createsSequenceWithNullNameAndZeroNextId() {
    Sequence sequence = new Sequence();
    assertNotNull(sequence);
    assertNull(sequence.getName());
    assertEquals(0, sequence.getNextId());
  }

  // -------------------------------------------------------------------------
  // Parameterised constructor
  // -------------------------------------------------------------------------

  /**
   * parameterisedConstructor_storesNameAndNextId.
   */
  @Test
  void parameterisedConstructor_storesNameAndNextId() {
    Sequence sequence = new Sequence("ordernum", 100);
    assertEquals("ordernum", sequence.getName());
    assertEquals(100, sequence.getNextId());
  }

  /**
   * parameterisedConstructor_withNullName_storesNull.
   */
  @Test
  void parameterisedConstructor_withNullName_storesNull() {
    Sequence sequence = new Sequence(null, 0);
    assertNull(sequence.getName());
    assertEquals(0, sequence.getNextId());
  }

  /**
   * parameterisedConstructor_withNegativeNextId_storesNegativeValue.
   */
  @Test
  void parameterisedConstructor_withNegativeNextId_storesNegativeValue() {
    Sequence sequence = new Sequence("ordernum", -1);
    assertEquals("ordernum", sequence.getName());
    assertEquals(-1, sequence.getNextId());
  }

  // -------------------------------------------------------------------------
  // setName / getName
  // -------------------------------------------------------------------------

  /**
   * setName_and_getName_roundTrip.
   */
  @Test
  void setName_and_getName_roundTrip() {
    Sequence sequence = new Sequence();
    sequence.setName("ordernum");
    assertEquals("ordernum", sequence.getName());
  }

  /**
   * setName_withNull_storesNull.
   */
  @Test
  void setName_withNull_storesNull() {
    Sequence sequence = new Sequence("ordernum", 1);
    sequence.setName(null);
    assertNull(sequence.getName());
  }

  /**
   * setName_withEmptyString_storesEmpty.
   */
  @Test
  void setName_withEmptyString_storesEmpty() {
    Sequence sequence = new Sequence();
    sequence.setName("");
    assertEquals("", sequence.getName());
  }

  // -------------------------------------------------------------------------
  // setNextId / getNextId
  // -------------------------------------------------------------------------

  /**
   * setNextId_and_getNextId_roundTrip.
   */
  @Test
  void setNextId_and_getNextId_roundTrip() {
    Sequence sequence = new Sequence();
    sequence.setNextId(42);
    assertEquals(42, sequence.getNextId());
  }

  /**
   * setNextId_toZero_returnsZero.
   */
  @Test
  void setNextId_toZero_returnsZero() {
    Sequence sequence = new Sequence("ordernum", 100);
    sequence.setNextId(0);
    assertEquals(0, sequence.getNextId());
  }

  /**
   * setNextId_toNegative_storesNegativeValue.
   */
  @Test
  void setNextId_toNegative_storesNegativeValue() {
    Sequence sequence = new Sequence();
    sequence.setNextId(-99);
    assertEquals(-99, sequence.getNextId());
  }

  /**
   * setNextId_toLargeValue_storesLargeValue.
   */
  @Test
  void setNextId_toLargeValue_storesLargeValue() {
    Sequence sequence = new Sequence();
    sequence.setNextId(Integer.MAX_VALUE);
    assertEquals(Integer.MAX_VALUE, sequence.getNextId());
  }

  // -------------------------------------------------------------------------
  // Increment simulation (used by OrderService)
  // -------------------------------------------------------------------------

  /**
   * incrementNextId_simulatesOrderServiceBehaviour.
   */
  @Test
  void incrementNextId_simulatesOrderServiceBehaviour() {
    Sequence sequence = new Sequence("ordernum", 100);
    int currentId = sequence.getNextId();
    sequence.setNextId(currentId + 1);

    assertEquals(101, sequence.getNextId());
  }

  // -------------------------------------------------------------------------
  // Serializable
  // -------------------------------------------------------------------------

  /**
   * sequence_isSerializable.
   */
  @Test
  void sequence_isSerializable() {
    Sequence sequence = new Sequence("ordernum", 1);
    assertThat(sequence).isInstanceOf(java.io.Serializable.class);
  }
}
