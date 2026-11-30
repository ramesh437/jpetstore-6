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
package org.mybatis.jpetstore.web.controllers;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.domain.Account;
import org.mybatis.jpetstore.domain.Cart;
import org.mybatis.jpetstore.domain.Order;

/**
 * Verifies that all objects stored in the HTTP session can be serialized, as required when the session is externalized
 * to Memorystore for Redis.
 */
class SessionSerializationTest {

  @SuppressWarnings("unchecked")
  private static <T> T roundTrip(T value) throws Exception {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
      out.writeObject(value);
    }
    try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
      return (T) in.readObject();
    }
  }

  @Test
  void cartIsSerializable() throws Exception {
    assertThat(roundTrip(new Cart())).isNotNull();
  }

  @Test
  void orderIsSerializable() throws Exception {
    Order order = new Order();
    order.setBillCity("Palo Alto");
    assertThat(roundTrip(order).getBillCity()).isEqualTo("Palo Alto");
  }

  @Test
  void accountSessionIsSerializable() throws Exception {
    Account account = new Account();
    account.setUsername("j2ee");
    AccountController.AccountSession restored = roundTrip(
        new AccountController.AccountSession(account, List.of(), true));
    assertThat(restored.isAuthenticated()).isTrue();
    assertThat(restored.getAccount().getUsername()).isEqualTo("j2ee");
  }
}
