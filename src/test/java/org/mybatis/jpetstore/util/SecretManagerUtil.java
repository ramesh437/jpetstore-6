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

import com.google.cloud.secretmanager.v1.SecretManagerServiceClient;
import com.google.cloud.secretmanager.v1.SecretVersionName;
import com.google.cloud.secretmanager.v1.AccessSecretVersionResponse;
import com.google.api.gax.rpc.ApiException;

/**
 * Utility class for reading secrets from Google Secret Manager.
 * Replaces hardcoded credentials in test code (cr-java-0113).
 */
public final class SecretManagerUtil {

  private static final String PROJECT_ID_ENV = "GCP_PROJECT_ID";
  private static final String SECRET_NAME_ENV = "TEST_PASSWORD_SECRET";

  private SecretManagerUtil() {
  }

  /**
   * Reads a secret value from Google Secret Manager.
   *
   * @param secretId the secret ID or name
   * @return the secret value as a string
   * @throws RuntimeException if the secret cannot be read
   */
  public static String getSecret(String secretId) {
    String projectId = System.getenv(PROJECT_ID_ENV);
    if (projectId == null || projectId.isEmpty()) {
      throw new RuntimeException("GCP_PROJECT_ID environment variable is not set");
    }
    try (SecretManagerServiceClient client = SecretManagerServiceClient.create()) {
      SecretVersionName secretVersionName = SecretVersionName.of(projectId, secretId, "latest");
      AccessSecretVersionResponse response = client.accessSecretVersion(secretVersionName);
      return response.getPayload().getData().toStringUtf8();
    } catch (ApiException | java.io.IOException e) {
      throw new RuntimeException("Failed to read secret: " + secretId, e);
    }
  }

  /**
   * Gets the test password from Secret Manager.
   * The secret name is configured via the TEST_PASSWORD_SECRET environment variable.
   *
   * @return the test password from Secret Manager
   */
  public static String getTestPassword() {
    String secretName = System.getenv(SECRET_NAME_ENV);
    if (secretName == null || secretName.isEmpty()) {
      throw new RuntimeException("TEST_PASSWORD_SECRET environment variable is not set");
    }
    return getSecret(secretName);
  }
}
