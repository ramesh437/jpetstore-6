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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Builds size-bounded, immutable reference lists. Values can be overridden through environment variables (comma
 * separated) so that they can be managed externally (e.g. via AWS Systems Manager / ElastiCache-backed configuration)
 * without allowing unbounded in-memory growth.
 */
final class BoundedReferenceLists {

  /** Hard upper bound for any reference list held in memory. */
  static final int MAX_SIZE = 50;

  private BoundedReferenceLists() {
  }

  /**
   * Resolve a bounded immutable list from an environment variable, falling back to defaults.
   *
   * @param envName
   *          the environment variable name
   * @param defaults
   *          the default values
   *
   * @return bounded immutable list
   */
  static List<String> fromEnv(String envName, String... defaults) {
    String raw = System.getenv(envName);
    List<String> values = new ArrayList<>();
    if (raw != null && !raw.trim().isEmpty()) {
      for (String token : raw.split(",")) {
        String value = token.trim();
        if (!value.isEmpty() && values.size() < MAX_SIZE) {
          values.add(value);
        }
      }
    }
    if (values.isEmpty()) {
      values.addAll(Arrays.asList(defaults).subList(0, Math.min(defaults.length, MAX_SIZE)));
    }
    return Collections.unmodifiableList(values);
  }
}
