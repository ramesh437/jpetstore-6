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
package org.mybatis.jpetstore.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.session.data.redis.config.ConfigureRedisAction;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

/**
 * Externalizes HTTP sessions to Redis (e.g. Amazon ElastiCache) using Spring Session so that sessions survive
 * container restarts and are shared across all replicas.
 *
 * <p>
 * Configuration is read from environment variables: REDIS_HOST, REDIS_PORT, REDIS_PASSWORD and
 * REDIS_SSL_ENABLED.
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800, redisNamespace = "jpetstore:session")
public class RedisSessionConfig {

  /** The redis host. */
  @Value("${REDIS_HOST:localhost}")
  private String redisHost;

  /** The redis port. */
  @Value("${REDIS_PORT:6379}")
  private int redisPort;

  /** The redis password. */
  @Value("${REDIS_PASSWORD:}")
  private String redisPassword;

  /** Whether to use TLS (in-transit encryption) for the Redis connection. */
  @Value("${REDIS_SSL_ENABLED:false}")
  private boolean redisSslEnabled;

  /**
   * Redis connection factory.
   *
   * @return the redis connection factory
   */
  @Bean
  public RedisConnectionFactory redisConnectionFactory() {
    RedisStandaloneConfiguration configuration = new RedisStandaloneConfiguration(redisHost, redisPort);
    if (redisPassword != null && !redisPassword.isEmpty()) {
      configuration.setPassword(RedisPassword.of(redisPassword));
    }
    LettuceClientConfiguration.LettuceClientConfigurationBuilder builder = LettuceClientConfiguration.builder();
    if (redisSslEnabled) {
      builder.useSsl();
    }
    return new LettuceConnectionFactory(configuration, builder.build());
  }

  /**
   * Managed Redis services such as ElastiCache disallow the CONFIG command, so disable keyspace notification setup.
   *
   * @return the configure redis action
   */
  @Bean
  public static ConfigureRedisAction configureRedisAction() {
    return ConfigureRedisAction.NO_OP;
  }
}
