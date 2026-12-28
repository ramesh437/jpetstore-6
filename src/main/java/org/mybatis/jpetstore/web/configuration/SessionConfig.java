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

import io.lettuce.core.ClientOptions;
import io.lettuce.core.SocketOptions;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.session.data.redis.config.ConfigureRedisAction;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

/**
 * Keeps the HTTP session in Amazon ElastiCache for Redis (Spring Session), so the application instances stay
 * stateless. The code that uses {@code HttpSession} is unchanged.
 * <p>
 * Settings (environment): {@code ELASTICACHE_ENDPOINT} (host of the Redis endpoint), {@code REDIS_PORT} (default
 * 6379), {@code REDIS_SSL_ENABLED} (default false; true for an in-transit encrypted ElastiCache replication group).
 * The connection is opened lazily on the first session access, so the application starts even when Redis cannot be
 * reached.
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800)
public class SessionConfig {

  /** The default Redis host, used when ELASTICACHE_ENDPOINT is not set. */
  private static final String DEFAULT_REDIS_HOST = "localhost";
  /** The default Redis port. */
  private static final int DEFAULT_REDIS_PORT = 6379;
  /** The connect timeout in milliseconds. */
  private static final long CONNECT_TIMEOUT_MS = 5000;
  /** The command timeout in milliseconds. */
  private static final long COMMAND_TIMEOUT_MS = 5000;

  /**
   * Redis connection factory (Lettuce) for the ElastiCache endpoint.
   *
   * @return the redis connection factory
   */
  @Bean
  public RedisConnectionFactory redisConnectionFactory() {
    String host = System.getenv("ELASTICACHE_ENDPOINT");
    if (host == null || host.isEmpty()) {
      host = DEFAULT_REDIS_HOST;
    }
    int port = DEFAULT_REDIS_PORT;
    String portValue = System.getenv("REDIS_PORT");
    if (portValue != null && !portValue.isEmpty()) {
      port = Integer.parseInt(portValue);
    }

    SocketOptions socketOptions = SocketOptions.builder().connectTimeout(Duration.ofMillis(CONNECT_TIMEOUT_MS))
        .build();
    LettuceClientConfiguration.LettuceClientConfigurationBuilder builder = LettuceClientConfiguration.builder()
        .commandTimeout(Duration.ofMillis(COMMAND_TIMEOUT_MS))
        .clientOptions(ClientOptions.builder().socketOptions(socketOptions).build());
    if (Boolean.parseBoolean(System.getenv("REDIS_SSL_ENABLED"))) {
      builder.useSsl();
    }
    return new LettuceConnectionFactory(new RedisStandaloneConfiguration(host, port), builder.build());
  }

  /**
   * ElastiCache does not allow the CONFIG command, so Spring Session must not try to set the keyspace notifications
   * at startup (this also keeps the startup free of any Redis connection).
   *
   * @return the no-op action
   */
  @Bean
  public static ConfigureRedisAction configureRedisAction() {
    return ConfigureRedisAction.NO_OP;
  }
}
