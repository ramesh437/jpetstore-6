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
 * Stores the HTTP sessions in Amazon ElastiCache for Redis instead of in the memory of one server, so that any instance
 * can serve any request. The session code of the controllers and the JSPs is unchanged.
 * <p>
 * Settings (environment variables): <code>ELASTICACHE_ENDPOINT</code> (host, default <code>localhost</code>),
 * <code>ELASTICACHE_PORT</code> (default <code>6379</code>) and <code>ELASTICACHE_SSL</code> (<code>true</code> for an
 * ElastiCache replication group with in-transit encryption, default <code>false</code>).
 * </p>
 * <p>
 * The connection to Redis is opened lazily on the first session access, so the application starts even when ElastiCache
 * cannot be reached.
 * </p>
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800)
public class SessionConfig {

  /** The environment variable with the ElastiCache endpoint. */
  private static final String ENDPOINT_ENV = "ELASTICACHE_ENDPOINT";
  /** The environment variable with the ElastiCache port. */
  private static final String PORT_ENV = "ELASTICACHE_PORT";
  /** The environment variable that switches TLS on. */
  private static final String SSL_ENV = "ELASTICACHE_SSL";

  /** The default endpoint. */
  private static final String DEFAULT_ENDPOINT = "localhost";
  /** The default port. */
  private static final String DEFAULT_PORT = "6379";

  /** The connect timeout in milliseconds. */
  private static final long CONNECT_TIMEOUT_MS = 5000;
  /** The command timeout in milliseconds. */
  private static final long COMMAND_TIMEOUT_MS = 5000;

  /**
   * Redis connection factory (Lettuce); no connection is opened until it is first used.
   *
   * @return the redis connection factory
   */
  @Bean
  public RedisConnectionFactory redisConnectionFactory() {
    String host = getenvOrDefault(ENDPOINT_ENV, DEFAULT_ENDPOINT);
    int port = Integer.parseInt(getenvOrDefault(PORT_ENV, DEFAULT_PORT));

    LettuceClientConfiguration.LettuceClientConfigurationBuilder builder = LettuceClientConfiguration.builder()
        .commandTimeout(Duration.ofMillis(COMMAND_TIMEOUT_MS))
        .clientOptions(ClientOptions.builder()
            .socketOptions(SocketOptions.builder().connectTimeout(Duration.ofMillis(CONNECT_TIMEOUT_MS)).build())
            .build());
    if (Boolean.parseBoolean(System.getenv(SSL_ENV))) {
      builder.useSsl();
    }

    LettuceConnectionFactory factory = new LettuceConnectionFactory(new RedisStandaloneConfiguration(host, port),
        builder.build());
    return factory;
  }

  /**
   * ElastiCache does not allow the CONFIG command, so Spring Session must not try to run it at startup.
   *
   * @return the action that does nothing
   */
  @Bean
  public static ConfigureRedisAction configureRedisAction() {
    return ConfigureRedisAction.NO_OP;
  }

  private static String getenvOrDefault(String name, String defaultValue) {
    String value = System.getenv(name);
    return value == null || value.isEmpty() ? defaultValue : value;
  }

}
