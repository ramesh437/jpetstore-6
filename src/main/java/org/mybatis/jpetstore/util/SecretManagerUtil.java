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

import com.google.cloud.secretmanager.v1.AccessSecretVersionResponse;
import com.google.cloud.secretmanager.v1.SecretManagerServiceClient;
import com.google.cloud.secretmanager.v1.SecretVersionName;

/**
 * Utility for reading secrets from Google Secret Manager.
 * <p>
 * Lazily creates the Secret Manager client on first use. If the secret name is unset or the call fails, returns the
 * provided fallback value so that tests and local development can still run without GCP access.
 * </p>
 */
public final class SecretManagerUtil {

  private SecretManagerUtil() {
  }

  /**
   * Reads a secret from Google Secret Manager.
   *
   * @param secretId
   *          the secret name in Secret Manager
   * @param fallback
   *          the value to return if the secret cannot be read
   *
   * @return the secret value, or the fallback if Secret Manager is unavailable
   */
  public static String getSecret(String secretId, String fallback) {
    String projectId = System.getenv("GCP_PROJECT_ID");
    if (projectId == null || projectId.isEmpty() || secretId == null || secretId.isEmpty()) {
      return fallback;
    }
    try (SecretManagerServiceClient client = SecretManagerServiceClient.create()) {
      SecretVersionName secretVersionName = SecretVersionName.of(projectId, secretId, "latest");
      AccessSecretVersionResponse response = client.accessSecretVersion(secretVersionName);
      return response.getPayload().getData().toStringUtf8();
    } catch (Exception e) {
      return fallback;
    }
  }
}
