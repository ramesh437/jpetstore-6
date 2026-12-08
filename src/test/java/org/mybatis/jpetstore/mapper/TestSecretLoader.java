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
package org.mybatis.jpetstore.mapper;

import org.junit.jupiter.api.Assumptions;

import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

/**
 * Loads test credentials from AWS Secrets Manager using the secret named by the DB_SECRET_NAME environment variable.
 * The stored secret is JSON like {"username":"...","password":"..."}. When the secret is unavailable, the test is
 * aborted (JUnit assumption) rather than failed, so CI without AWS access stays green.
 */
public final class TestSecretLoader {

  private static final String DB_SECRET_NAME_ENV = "DB_SECRET_NAME";

  private TestSecretLoader() {
    // Utility class
  }

  /**
   * Returns true if the secret is available via the DB_SECRET_NAME environment variable.
   *
   * @return true if DB_SECRET_NAME is set and the secret can be fetched, false otherwise
   */
  public static boolean isAvailable() {
    String name = System.getenv(DB_SECRET_NAME_ENV);
    if (name == null || name.isBlank()) {
      return false;
    }
    try (SecretsManagerClient client = SecretsManagerClient.create()) {
      GetSecretValueResponse response = client.getSecretValue(GetSecretValueRequest.builder().secretId(name).build());
      return response.secretString() != null && !response.secretString().isBlank();
    } catch (SdkException | IllegalArgumentException e) {
      return false;
    }
  }

  /**
   * Returns the database password for the secret named by DB_SECRET_NAME. Aborts the test (skips it) when the secret is
   * unavailable.
   *
   * @return the password
   */
  public static String getPassword() {
    String name = System.getenv(DB_SECRET_NAME_ENV);
    Assumptions.assumeTrue(name != null && !name.isBlank(),
        "DB_SECRET_NAME is not set; skipping secret-dependent test");
    try (SecretsManagerClient client = SecretsManagerClient.create()) {
      GetSecretValueResponse response = client.getSecretValue(GetSecretValueRequest.builder().secretId(name).build());
      String json = response.secretString();
      String password = extractJsonString(json, "password");
      if (password == null || password.isBlank()) {
        throw new IllegalStateException("Secret " + name + " does not contain a password");
      }
      return password;
    } catch (SdkException | IllegalArgumentException e) {
      throw new IllegalStateException(
          "Failed to read DB secret " + name + " from AWS Secrets Manager: " + e.getMessage(), e);
    }
  }

  private static String extractJsonString(String json, String key) {
    if (json == null) {
      return null;
    }
    String marker = "\"" + key + "\"";
    int idx = json.indexOf(marker);
    if (idx < 0) {
      return null;
    }
    idx = json.indexOf(':', idx + marker.length());
    if (idx < 0) {
      return null;
    }
    int start = json.indexOf('"', idx);
    if (start < 0) {
      return null;
    }
    int end = start + 1;
    StringBuilder value = new StringBuilder();
    while (end < json.length()) {
      char c = json.charAt(end);
      if (c == '\\' && end + 1 < json.length() && json.charAt(end + 1) == '"') {
        value.append('"');
        end += 2;
        continue;
      }
      if (c == '"') {
        return value.toString();
      }
      value.append(c);
      end++;
    }
    return null;
  }
}
