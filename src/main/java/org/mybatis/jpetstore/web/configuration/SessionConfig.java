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
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

/**
 * The Class SessionConfig.
 *
 * <p>Enables Spring Session with Redis for distributed, stateless session
 * management. The Redis endpoint and password are read from environment
 * variables so that the application starts even when Redis is unavailable
 * (the connection is established lazily on first session access).</p>
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800)
public class SessionConfig {

  /**
   * Redis connection factory.
   *
   * @return the redis connection factory
   */
  @Bean
  public RedisConnectionFactory redisConnectionFactory() {
    String redisHost = System.getenv().getOrDefault("ELASTICACHE_ENDPOINT", "localhost");
    int redisPort = Integer.parseInt(System.getenv().getOrDefault("REDIS_PORT", "6379"));
    String redisPassword = System.getenv("REDIS_PASSWORD");
    LettuceConnectionFactory factory = new LettuceConnectionFactory(
        new org.springframework.data.redis.connection.RedisStandaloneConfiguration(redisHost, redisPort));
    if (redisPassword != null && !redisPassword.isEmpty()) {
      factory.setPassword(redisPassword);
    }
    return factory;
  }

}
