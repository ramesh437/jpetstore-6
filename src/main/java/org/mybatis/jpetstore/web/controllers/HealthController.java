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

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Health Check Controller (Kubernetes liveness/readiness probe endpoint).
 *
 * <p>Exposes a {@code GET /health} endpoint that returns a JSON status response.
 * This endpoint is used by Kubernetes liveness and readiness probes on EKS to
 * determine whether the container is healthy and ready to serve traffic.
 *
 * <p>Example response:
 * <pre>
 * HTTP/1.1 200 OK
 * Content-Type: application/json
 *
 * {"status":"UP","application":"jpetstore"}
 * </pre>
 */
@Controller
@RequestMapping("/health")
public class HealthController {

  /**
   * Health check endpoint.
   *
   * <p>Returns HTTP 200 with a JSON body {@code {"status":"UP","application":"jpetstore"}}
   * when the application is running normally. Kubernetes liveness and readiness probes
   * should be configured to call this endpoint.
   *
   * @return a {@link ResponseEntity} containing the health status map
   */
  @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
  @ResponseBody
  public ResponseEntity<Map<String, String>> health() {
    Map<String, String> status = new LinkedHashMap<>();
    status.put("status", "UP");
    status.put("application", "jpetstore");
    return ResponseEntity.ok(status);
  }
}
