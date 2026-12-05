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
package org.mybatis.jpetstore.util;

import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

/**
 * Utility for reading secrets from AWS Secrets Manager in tests.
 */
public class TestSecretUtil {

  /** The secret name environment variable. */
  private static final String SECRET_NAME_ENV = "DB_SECRET_NAME";

  /**
   * Reads a password from AWS Secrets Manager.
   *
   * @param username
   *          the username to look up
   * @return the password
   */
  public static String getPassword(String username) {
    String secretName = System.getenv(SECRET_NAME_ENV);
    if (secretName == null || secretName.isEmpty()) {
      throw new IllegalStateException(SECRET_NAME_ENV + " environment variable is not set");
    }

    try (SecretsManagerClient secretsClient = SecretsManagerClient.create()) {
      GetSecretValueRequest request = GetSecretValueRequest.builder()
          .secretId(secretName)
          .build();

      GetSecretValueResponse response = secretsClient.getSecretValue(request);
      return response.secretString();
    } catch (SdkException e) {
      throw new IllegalStateException("Failed to retrieve secret from AWS Secrets Manager", e);
    }
  }
}
