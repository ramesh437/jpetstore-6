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

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.session.data.redis.config.ConfigureRedisAction;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

/**
 * Keeps the HTTP sessions (the {@code HttpSession} the controllers already use) in Amazon ElastiCache for Redis, so
 * that no session state stays in the memory of an instance.
 * <p>
 * Settings (environment variables): {@code ELASTICACHE_ENDPOINT} (host, default {@code localhost}),
 * {@code ELASTICACHE_PORT} (default {@code 6379}) and {@code ELASTICACHE_SSL} ({@code true} for in-transit encryption,
 * default {@code false}). The connection is opened on first use, so the application starts when the cache cannot be
 * reached.
 * </p>
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = SessionConfig.SESSION_TIMEOUT_SECONDS)
public class SessionConfig {

  /** The session timeout (30 minutes, as the servlet container default it replaces). */
  static final int SESSION_TIMEOUT_SECONDS = 1800;

  private static final String DEFAULT_REDIS_HOST = "localhost";
  private static final int DEFAULT_REDIS_PORT = 6379;

  /**
   * The connection factory of the session store (Lettuce connects lazily).
   *
   * @return the connection factory
   */
  @Bean
  public RedisConnectionFactory redisConnectionFactory() {
    String host = System.getenv().getOrDefault("ELASTICACHE_ENDPOINT", DEFAULT_REDIS_HOST);
    int port = Integer.parseInt(System.getenv().getOrDefault("ELASTICACHE_PORT", String.valueOf(DEFAULT_REDIS_PORT)));
    LettuceClientConfiguration.LettuceClientConfigurationBuilder client = LettuceClientConfiguration.builder();
    if (Boolean.parseBoolean(System.getenv().getOrDefault("ELASTICACHE_SSL", "false"))) {
      client.useSsl();
    }
    return new LettuceConnectionFactory(new RedisStandaloneConfiguration(host, port), client.build());
  }

  /**
   * ElastiCache does not allow the CONFIG command; enable keyspace notifications ({@code notify-keyspace-events}) in
   * the cache's parameter group instead. With no action, the application does not need the cache to start.
   *
   * @return no action
   */
  @Bean
  public static ConfigureRedisAction configureRedisAction() {
    return ConfigureRedisAction.NO_OP;
  }
}
