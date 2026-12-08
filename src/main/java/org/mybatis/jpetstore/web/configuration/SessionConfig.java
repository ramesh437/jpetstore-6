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
 * Stores the HTTP session in Amazon ElastiCache for Redis (through Spring Session), so that application instances stay
 * stateless. The endpoint comes from the environment: ELASTICACHE_ENDPOINT (host), REDIS_PORT (default 6379) and
 * REDIS_SSL (true when in-transit encryption is enabled). The connection is opened lazily on the first session access,
 * so the application starts even when the cache cannot be reached.
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800)
public class SessionConfig {

  /** The default Redis host used when ELASTICACHE_ENDPOINT is not set. */
  private static final String DEFAULT_REDIS_HOST = "localhost";
  /** The default Redis port. */
  private static final String DEFAULT_REDIS_PORT = "6379";

  /**
   * Redis connection factory (Lettuce); no connection is made until it is first used.
   *
   * @return the connection factory
   */
  @Bean
  public RedisConnectionFactory redisConnectionFactory() {
    String host = System.getenv().getOrDefault("ELASTICACHE_ENDPOINT", DEFAULT_REDIS_HOST);
    int port = Integer.parseInt(System.getenv().getOrDefault("REDIS_PORT", DEFAULT_REDIS_PORT));
    LettuceClientConfiguration.LettuceClientConfigurationBuilder clientConfig = LettuceClientConfiguration.builder();
    if (Boolean.parseBoolean(System.getenv("REDIS_SSL"))) {
      clientConfig.useSsl();
    }
    return new LettuceConnectionFactory(new RedisStandaloneConfiguration(host, port), clientConfig.build());
  }

  /**
   * ElastiCache does not allow CONFIG commands, so Spring Session must not try to set the keyspace notifications at
   * startup (this also keeps startup independent of the cache). Enable notify-keyspace-events in the cache's parameter
   * group.
   *
   * @return the no-op action
   */
  @Bean
  public static ConfigureRedisAction configureRedisAction() {
    return ConfigureRedisAction.NO_OP;
  }

}
