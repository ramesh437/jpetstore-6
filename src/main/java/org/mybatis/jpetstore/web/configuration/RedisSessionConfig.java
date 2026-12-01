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
package org.mybatis.jpetstore.web.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

/**
 * Redis Session Configuration for Amazon ElastiCache.
 *
 * <p>Configures Spring Session to store HTTP session data in Amazon ElastiCache (Redis)
 * instead of in-memory server-side sessions. This enables:
 * <ul>
 *   <li>Session persistence across container restarts on EKS</li>
 *   <li>Horizontal scaling without sticky sessions</li>
 *   <li>Shared session state across multiple pod replicas</li>
 * </ul>
 *
 * <p>Required environment variables (set via Kubernetes Secrets / ConfigMap on EKS):
 * <ul>
 *   <li>{@code REDIS_HOST} - Amazon ElastiCache Redis endpoint (e.g., my-cluster.abc123.ng.0001.use1.cache.amazonaws.com)</li>
 *   <li>{@code REDIS_PORT} - Redis port (default: 6379)</li>
 * </ul>
 *
 * <p>The {@code springSessionRepositoryFilter} bean produced by {@link EnableRedisHttpSession}
 * must be registered as a servlet filter in {@code web.xml} before the Spring
 * {@code DispatcherServlet} to intercept all {@link javax.servlet.http.HttpSession} operations.
 */
@Configuration
@EnableRedisHttpSession
public class RedisSessionConfig {

  /**
   * Amazon ElastiCache Redis host, injected from the {@code REDIS_HOST} environment variable.
   * Set this to your ElastiCache cluster endpoint in the EKS pod spec or Kubernetes Secret.
   */
  @Value("${REDIS_HOST:localhost}")
  private String redisHost;

  /**
   * Amazon ElastiCache Redis port, injected from the {@code REDIS_PORT} environment variable.
   * Defaults to 6379 if not set.
   */
  @Value("${REDIS_PORT:6379}")
  private int redisPort;

  /**
   * Creates a Lettuce connection factory pointing to Amazon ElastiCache.
   *
   * <p>Lettuce is the recommended Redis client for Spring Session on EKS as it supports
   * TLS connections to ElastiCache in-transit encryption and is non-blocking.
   *
   * @return the {@link LettuceConnectionFactory} configured for ElastiCache
   */
  @Bean
  public LettuceConnectionFactory connectionFactory() {
    RedisStandaloneConfiguration redisConfig = new RedisStandaloneConfiguration(redisHost, redisPort);
    return new LettuceConnectionFactory(redisConfig);
  }
}
