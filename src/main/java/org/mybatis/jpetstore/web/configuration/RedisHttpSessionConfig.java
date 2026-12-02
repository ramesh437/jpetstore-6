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
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.session.data.redis.config.ConfigureRedisAction;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

/**
 * Stores HTTP session state (account, cart, order) in Amazon ElastiCache for Redis through Spring Session so that
 * application instances stay stateless and can be scaled horizontally.
 * <p>
 * Configuration is read from environment variables (12-factor):
 * <ul>
 * <li>REDIS_HOST (default: localhost)</li>
 * <li>REDIS_PORT (default: 6379)</li>
 * <li>REDIS_PASSWORD / REDIS_AUTH_TOKEN (optional, ElastiCache AUTH token)</li>
 * <li>REDIS_SSL_ENABLED (default: false; set to true for ElastiCache in-transit encryption)</li>
 * <li>SESSION_TIMEOUT_SECONDS (default: 1800)</li>
 * <li>SESSION_NAMESPACE (default: jpetstore:session)</li>
 * </ul>
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800, redisNamespace = "jpetstore:session")
public class RedisHttpSessionConfig {

  private static String env(String name, String defaultValue) {
    String value = System.getenv(name);
    return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
  }

  /**
   * Redis connection factory pointing at the ElastiCache endpoint.
   *
   * @return the connection factory
   */
  @Bean
  public LettuceConnectionFactory redisConnectionFactory() {
    RedisStandaloneConfiguration serverConfig = new RedisStandaloneConfiguration(env("REDIS_HOST", "localhost"),
        Integer.parseInt(env("REDIS_PORT", "6379")));
    String password = env("REDIS_PASSWORD", env("REDIS_AUTH_TOKEN", null));
    if (password != null) {
      serverConfig.setPassword(password);
    }
    LettuceClientConfiguration.LettuceClientConfigurationBuilder builder = LettuceClientConfiguration.builder();
    if (Boolean.parseBoolean(env("REDIS_SSL_ENABLED", "false"))) {
      builder.useSsl();
    }
    return new LettuceConnectionFactory(serverConfig, builder.build());
  }

  /**
   * ElastiCache disables the Redis CONFIG command, so do not let Spring Session try to configure keyspace
   * notifications (enable them in the ElastiCache parameter group instead, notify-keyspace-events=gxE).
   *
   * @return the no-op action
   */
  @Bean
  public static ConfigureRedisAction configureRedisAction() {
    return ConfigureRedisAction.NO_OP;
  }
}
