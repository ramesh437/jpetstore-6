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
 * Session configuration that externalizes HTTP session state to Google Cloud
 * Memorystore for Redis, enabling stateless application architecture with
 * centralized session management across distributed instances.
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 3600)
public class SessionConfig {

  /**
   * Creates a Redis connection factory for Memorystore.
   * The host and port are read from environment variables with defaults
   * matching the local development setup.
   *
   * @return the Redis connection factory
   */
  @Bean
  public RedisConnectionFactory redisConnectionFactory() {
    String redisHost = System.getenv().getOrDefault("REDIS_HOST", "localhost");
    String redisPort = System.getenv().getOrDefault("REDIS_PORT", "6379");
    return new LettuceConnectionFactory(
        new org.springframework.data.redis.connection.RedisStandaloneConfiguration(redisHost, Integer.parseInt(redisPort)));
  }

}
