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

import com.google.api.gax.rpc.ApiException;
import com.google.cloud.secretmanager.v1.AccessSecretVersionResponse;
import com.google.cloud.secretmanager.v1.SecretManagerServiceClient;
import com.google.cloud.secretmanager.v1.SecretVersionName;

import java.io.IOException;

/**
 * The Class SecretValueReader.
 * <p>
 * Reads a credential from Google Secret Manager on first use. The secret name is supplied by the
 * {@code DB_PASSWORD_SECRET} environment variable and the project by {@code GCP_PROJECT_ID}. Tests that need this value
 * are not run here where the environment is not set.
 */
public final class SecretValueReader {

  /** The secret manager service client. */
  private static SecretManagerServiceClient client;

  private SecretValueReader() {
  }

  /**
   * Gets the secret value.
   *
   * @return the secret value
   *
   * @throws IllegalStateException
   *           when the environment or the call fails
   */
  public static String password() {
    String secretId = System.getenv("DB_PASSWORD_SECRET");
    String projectId = System.getenv("GCP_PROJECT_ID");
    if (secretId == null || secretId.isBlank() || projectId == null || projectId.isBlank()) {
      throw new IllegalStateException(
          "DB_PASSWORD_SECRET and GCP_PROJECT_ID must be set to read the password from Google Secret Manager");
    }
    try {
      if (client == null) {
        client = SecretManagerServiceClient.create();
      }

      SecretVersionName name = SecretVersionName.of(projectId, secretId, "latest");
      AccessSecretVersionResponse response = client.accessSecretVersion(name);
      return response.getPayload().getData().toStringUtf8();
    } catch (ApiException | IOException e) {
      throw new IllegalStateException("Failed to read password from Google Secret Manager: " + secretId, e);
    }
  }
}
