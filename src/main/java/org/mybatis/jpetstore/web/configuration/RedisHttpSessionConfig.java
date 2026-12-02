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
 * Stores HTTP session state (account, cart, order) in Amazon ElastiCache for Redis using Spring Session, so that
 * application instances are stateless and sessions survive instance termination / load balancing.
 * <p>
 * Environment variables: ELASTICACHE_REDIS_HOST (default localhost), ELASTICACHE_REDIS_PORT (default 6379),
 * ELASTICACHE_REDIS_SSL (default true when host is set, otherwise false), ELASTICACHE_REDIS_PASSWORD (optional AUTH
 * token), SESSION_TIMEOUT_SECONDS (default 1800).
 * </p>
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800, redisNamespace = "jpetstore:session")
public class RedisHttpSessionConfig {

  /**
   * Redis connection factory pointing to ElastiCache.
   *
   * @return the connection factory
   */
  @Bean
  public LettuceConnectionFactory redisConnectionFactory() {
    String host = env("ELASTICACHE_REDIS_HOST", null);
    RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(host == null ? "localhost" : host,
        Integer.parseInt(env("ELASTICACHE_REDIS_PORT", "6379")));
    String password = env("ELASTICACHE_REDIS_PASSWORD", null);
    if (password != null) {
      config.setPassword(password);
    }
    boolean ssl = Boolean.parseBoolean(env("ELASTICACHE_REDIS_SSL", host == null ? "false" : "true"));
    LettuceClientConfiguration.LettuceClientConfigurationBuilder builder = LettuceClientConfiguration.builder();
    if (ssl) {
      builder.useSsl();
    }
    return new LettuceConnectionFactory(config, builder.build());
  }

  /**
   * ElastiCache does not allow the CONFIG command, so disable Spring Session's automatic keyspace notification setup
   * (configure notify-keyspace-events=Egx in the ElastiCache parameter group).
   *
   * @return the no-op action
   */
  @Bean
  public static ConfigureRedisAction configureRedisAction() {
    return ConfigureRedisAction.NO_OP;
  }

  private static String env(String name, String defaultValue) {
    String value = System.getenv(name);
    return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
  }
}
