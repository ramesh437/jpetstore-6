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
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

/**
 * Spring Session configuration backed by Amazon ElastiCache for Redis. Externalizes HTTP session state so the
 * application can run statelessly across multiple instances.
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800)
public class SessionConfig {

  /**
   * Builds the Lettuce connection factory used by Spring Session Redis.
   *
   * @return the Redis connection factory
   */
  @Bean
  public LettuceConnectionFactory redisConnectionFactory() {
    String endpoint = System.getenv("ELASTICACHE_ENDPOINT");
    if (endpoint == null || endpoint.trim().isEmpty()) {
      throw new IllegalStateException("ELASTICACHE_ENDPOINT environment variable is not set");
    }

    String portEnv = System.getenv("ELASTICACHE_PORT");
    int port = 6379;
    if (portEnv != null && !portEnv.trim().isEmpty()) {
      try {
        port = Integer.parseInt(portEnv.trim());
      } catch (NumberFormatException e) {
        throw new IllegalStateException("ELASTICACHE_PORT environment variable is not a valid integer: " + portEnv, e);
      }
    }

    String password = System.getenv("REDIS_PASSWORD");
    if (password == null || password.isEmpty()) {
      throw new IllegalStateException("REDIS_PASSWORD environment variable is not set");
    }

    RedisStandaloneConfiguration configuration = new RedisStandaloneConfiguration(endpoint, port);
    configuration.setPassword(RedisPassword.of(password));

    LettuceConnectionFactory factory = new LettuceConnectionFactory(configuration);
    factory.setValidateConnection(false);
    return factory;
  }
}
