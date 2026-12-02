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

import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;

/**
 * Resolves test credentials from AWS Secrets Manager (secret id given by the {@code TEST_SECRETS_ID} environment
 * variable, holding a JSON document or plain string). Falls back to an environment variable with the same key name
 * when no secret id is configured, e.g. when the value is injected by the runtime from Secrets Manager. No credential
 * is stored in source code.
 */
final class TestSecrets {

  private TestSecrets() {
  }

  static String get(String key) {
    String secretId = System.getenv("TEST_SECRETS_ID");
    if (secretId != null && !secretId.isEmpty()) {
      try (SecretsManagerClient client = SecretsManagerClient.create()) {
        String secret = client.getSecretValue(GetSecretValueRequest.builder().secretId(secretId).build())
            .secretString();
        String value = extractJsonString(secret, key);
        if (value != null) {
          return value;
        }
      }
    }
    String value = System.getenv(key);
    if (value == null || value.isEmpty()) {
      throw new IllegalStateException(
          "Credential '" + key + "' not found: set TEST_SECRETS_ID (AWS Secrets Manager) or the " + key + " variable");
    }
    return value;
  }

  private static String extractJsonString(String json, String key) {
    if (json == null) {
      return null;
    }
    java.util.regex.Matcher m = java.util.regex.Pattern
        .compile("\"" + java.util.regex.Pattern.quote(key) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
    return m.find() ? m.group(1).replace("\\\"", "\"").replace("\\\\", "\\") : null;
  }
}
