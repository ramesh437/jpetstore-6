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
 * Keeps the HTTP session in Amazon ElastiCache for Redis (Spring Session), so the application instances hold no
 * session state. The code that uses HttpSession is unchanged.
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800)
public class SessionConfig {

  /** The environment variable holding the ElastiCache endpoint. */
  private static final String ENDPOINT_VARIABLE = "ELASTICACHE_ENDPOINT";
  /** The environment variable holding the Redis port. */
  private static final String PORT_VARIABLE = "REDIS_PORT";
  /** The environment variable that switches TLS on when it is "true". */
  private static final String SSL_VARIABLE = "REDIS_SSL";

  /** The host used when ELASTICACHE_ENDPOINT is not set. */
  private static final String DEFAULT_HOST = "localhost";
  /** The Redis port used when REDIS_PORT is not set. */
  private static final int DEFAULT_PORT = 6379;

  /**
   * The Redis connection factory. Lettuce connects on first use, so the application starts even when the cache cannot
   * be reached.
   *
   * @return the connection factory
   */
  @Bean
  public RedisConnectionFactory redisConnectionFactory() {
    String host = System.getenv(ENDPOINT_VARIABLE);
    if (host == null || host.trim().isEmpty()) {
      host = DEFAULT_HOST;
    }
    int port = DEFAULT_PORT;
    String configuredPort = System.getenv(PORT_VARIABLE);
    if (configuredPort != null && !configuredPort.trim().isEmpty()) {
      try {
        port = Integer.parseInt(configuredPort.trim());
      } catch (NumberFormatException e) {
        port = DEFAULT_PORT;
      }
    }
    LettuceClientConfiguration.LettuceClientConfigurationBuilder clientConfiguration = LettuceClientConfiguration
        .builder();
    if (Boolean.parseBoolean(System.getenv(SSL_VARIABLE))) {
      clientConfiguration.useSsl();
    }
    return new LettuceConnectionFactory(new RedisStandaloneConfiguration(host.trim(), port),
        clientConfiguration.build());
  }

  /**
   * ElastiCache does not allow the CONFIG command, so Spring Session must not run it at startup; enable keyspace
   * notifications in the cache's parameter group instead.
   *
   * @return the no-op action
   */
  @Bean
  public static ConfigureRedisAction configureRedisAction() {
    return ConfigureRedisAction.NO_OP;
  }

}
