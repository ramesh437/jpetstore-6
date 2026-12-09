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
 * Keeps the HTTP sessions in Amazon ElastiCache for Redis, so that the application instances hold no session state.
 * <p>
 * The endpoint is read from {@code ELASTICACHE_ENDPOINT}, the port from {@code REDIS_PORT} (default 6379) and TLS is
 * switched on with {@code REDIS_SSL=true}. The connection is opened on the first session access, so the application
 * starts when the cache cannot be reached.
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800)
public class SessionConfig {

  /** The default Redis endpoint, used when ELASTICACHE_ENDPOINT is not set. */
  private static final String DEFAULT_REDIS_HOST = "localhost";
  /** The default Redis port. */
  private static final String DEFAULT_REDIS_PORT = "6379";
  /** The command timeout in milliseconds. */
  private static final long REDIS_COMMAND_TIMEOUT_MILLIS = 5000L;

  /**
   * Redis connection factory.
   *
   * @return the redis connection factory
   */
  @Bean
  public RedisConnectionFactory redisConnectionFactory() {
    String host = System.getenv().getOrDefault("ELASTICACHE_ENDPOINT", DEFAULT_REDIS_HOST);
    int port = Integer.parseInt(System.getenv().getOrDefault("REDIS_PORT", DEFAULT_REDIS_PORT));
    LettuceClientConfiguration.LettuceClientConfigurationBuilder clientConfig = LettuceClientConfiguration.builder()
        .commandTimeout(Duration.ofMillis(REDIS_COMMAND_TIMEOUT_MILLIS));
    if (Boolean.parseBoolean(System.getenv().getOrDefault("REDIS_SSL", "false"))) {
      clientConfig.useSsl();
    }
    return new LettuceConnectionFactory(new RedisStandaloneConfiguration(host, port), clientConfig.build());
  }

  /**
   * Managed Redis services such as ElastiCache do not allow the CONFIG command, so Spring Session must not run it.
   *
   * @return the action that does nothing
   */
  @Bean
  public static ConfigureRedisAction configureRedisAction() {
    return ConfigureRedisAction.NO_OP;
  }

}
