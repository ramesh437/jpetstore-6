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
 * Keeps the HTTP sessions (the account, the cart and the order) in Amazon ElastiCache for Redis instead of the memory of
 * one server, so any instance can serve any request. The code that reads and writes the session is not changed.
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800)
public class SessionConfig {

  /** The environment variable that holds the ElastiCache endpoint. */
  private static final String ENDPOINT_VARIABLE = "ELASTICACHE_ENDPOINT";
  /** The environment variable that holds the Redis port. */
  private static final String PORT_VARIABLE = "REDIS_PORT";
  /** The environment variable that switches TLS (in-transit encryption) on. */
  private static final String SSL_VARIABLE = "REDIS_SSL_ENABLED";
  /** The host used when no endpoint is set. */
  private static final String DEFAULT_HOST = "localhost";
  /** The default Redis port. */
  private static final int DEFAULT_PORT = 6379;

  /**
   * The connection factory. Lettuce connects on first use, so the application starts even when Redis cannot be reached.
   *
   * @return the redis connection factory
   */
  @Bean
  public RedisConnectionFactory redisConnectionFactory() {
    String host = System.getenv().getOrDefault(ENDPOINT_VARIABLE, DEFAULT_HOST);
    int port = Integer.parseInt(System.getenv().getOrDefault(PORT_VARIABLE, String.valueOf(DEFAULT_PORT)));
    LettuceClientConfiguration.LettuceClientConfigurationBuilder client = LettuceClientConfiguration.builder();
    if (Boolean.parseBoolean(System.getenv().getOrDefault(SSL_VARIABLE, "false"))) {
      client.useSsl();
    }
    return new LettuceConnectionFactory(new RedisStandaloneConfiguration(host, port), client.build());
  }

  /**
   * ElastiCache does not allow the CONFIG command, so the keyspace notifications are not switched on by the application.
   *
   * @return the action that does nothing
   */
  @Bean
  public static ConfigureRedisAction configureRedisAction() {
    return ConfigureRedisAction.NO_OP;
  }
}
