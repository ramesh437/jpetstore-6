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

import static org.mockito.Mockito.mock;

import javax.servlet.http.HttpSession;

/**
 * Test support for controllers that receive the {@link HttpSession}.
 * <p>
 * In production the HTTP session is externalized to Memorystore for Redis through Spring Session (see
 * {@code RedisSessionConfiguration}), so controllers only talk to the container-agnostic {@link HttpSession} API and
 * never own any state themselves. Unit tests therefore use a test double of that API instead of any servlet container
 * in-memory session.
 */
final class SessionTestSupport {

  private SessionTestSupport() {
  }

  /**
   * Creates a test double of the Redis-backed (Spring Session) HTTP session.
   *
   * @return the session test double
   */
  static HttpSession redisBackedSession() {
    return mock(HttpSession.class);
  }
}
