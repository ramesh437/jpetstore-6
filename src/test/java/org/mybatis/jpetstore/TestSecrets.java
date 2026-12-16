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
package org.mybatis.jpetstore;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

/**
 * Reads the test password from AWS Secrets Manager, keyed by the {@code DB_SECRET_NAME}
 * environment variable. No credential literal is kept in source; the secret is fetched
 * once and cached for the remainder of the JVM.
 */
public final class TestSecrets {

  private static volatile String cachedPassword;

  private TestSecrets() {
  }

  /**
   * Whether the secret name is configured in this environment. Used by the tests to skip cleanly
   * when the credential store is unavailable, instead of failing the whole suite.
   *
   * @return true when {@code DB_SECRET_NAME} is set and non-blank
   */
  public static boolean available() {
    String secretName = System.getenv("DB_SECRET_NAME");
    return secretName != null && !secretName.isBlank();
  }

  public static synchronized String password() {
    if (cachedPassword != null) {
      return cachedPassword;
    }
    String secretName = System.getenv("DB_SECRET_NAME");
    if (secretName == null || secretName.isBlank()) {
      throw new IllegalStateException(
          "DB_SECRET_NAME must be set to read the test password from AWS Secrets Manager");
    }
    try (SecretsManagerClient client = SecretsManagerClient.create()) {
      GetSecretValueRequest request = GetSecretValueRequest.builder()
          .secretId(secretName)
          .build();
      GetSecretValueResponse response = client.getSecretValue(request);
      String secret = response.secretString();
      if (secret == null || secret.isBlank()) {
        throw new IllegalStateException("Test secret '" + secretName + "' is empty");
      }
      String trimmed = secret.trim();
      if (trimmed.startsWith("{")) {
        // JSON-shaped secret, e.g. {"username":"...","password":"..."}
        Matcher matcher = Pattern.compile("\"password\"\\s*:\\s*\"([^\"]+)\"").matcher(trimmed);
        if (matcher.find()) {
          secret = matcher.group(1);
        }
      }
      cachedPassword = secret;
      return cachedPassword;
    } catch (SdkException | IllegalArgumentException e) {
      throw new IllegalStateException(
          "Could not read the test password from AWS Secrets Manager secret '" + secretName + "'", e);
    }
  }
}
