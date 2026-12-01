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
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.session.data.redis.config.ConfigureRedisAction;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

/**
 * Externalizes HTTP session state to Amazon ElastiCache for Redis using Spring Session, so application instances stay
 * stateless and can scale horizontally.
 *
 * <p>
 * Configuration (12-factor, environment variables or system properties): {@code REDIS_HOST} (ElastiCache primary
 * endpoint, default localhost), {@code REDIS_PORT} (default 6379), {@code REDIS_PASSWORD} (ElastiCache AUTH token,
 * optional) and {@code REDIS_SSL_ENABLED} (in-transit encryption, default false).
 * </p>
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800, redisNamespace = "jpetstore:session")
public class RedisHttpSessionConfig {

  @Value("${REDIS_HOST:localhost}")
  private String redisHost;

  @Value("${REDIS_PORT:6379}")
  private int redisPort;

  @Value("${REDIS_PASSWORD:}")
  private String redisPassword;

  @Value("${REDIS_SSL_ENABLED:false}")
  private boolean sslEnabled;

  /**
   * Redis connection factory pointing at ElastiCache.
   *
   * @return the connection factory
   */
  @Bean
  public LettuceConnectionFactory redisConnectionFactory() {
    RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(redisHost, redisPort);
    if (redisPassword != null && !redisPassword.isEmpty()) {
      config.setPassword(RedisPassword.of(redisPassword));
    }
    LettuceClientConfiguration.LettuceClientConfigurationBuilder builder = LettuceClientConfiguration.builder();
    if (sslEnabled) {
      builder.useSsl();
    }
    return new LettuceConnectionFactory(config, builder.build());
  }

  /**
   * ElastiCache does not allow the CONFIG command, so disable Spring Session's keyspace notification setup (configure
   * {@code notify-keyspace-events} through the ElastiCache parameter group instead).
   *
   * @return the no-op action
   */
  @Bean
  public static ConfigureRedisAction configureRedisAction() {
    return ConfigureRedisAction.NO_OP;
  }

  /**
   * Resolves ${...} placeholders from environment variables / system properties.
   *
   * @return the placeholder configurer
   */
  @Bean
  public static org.springframework.context.support.PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
    return new org.springframework.context.support.PropertySourcesPlaceholderConfigurer();
  }
}
