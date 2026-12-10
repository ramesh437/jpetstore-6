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
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

/**
 * Configuration for Redis-based HTTP session storage using Spring Session.
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800)
public class SessionConfig {

  /** The Redis host property name. */
  private static final String REDIS_HOST = "REDIS_HOST";
  /** The Redis port property name. */
  private static final String REDIS_PORT = "REDIS_PORT";
  /** The default Redis host. */
  private static final String DEFAULT_REDIS_HOST = "localhost";
  /** The default Redis port. */
  private static final int DEFAULT_REDIS_PORT = 6379;

  /**
   * Creates the Redis connection factory.
   *
   * @return the lettuce connection factory
   */
  @Bean
  public LettuceConnectionFactory connectionFactory() {
    String host = System.getenv().getOrDefault(REDIS_HOST, DEFAULT_REDIS_HOST);
    int port = Integer.parseInt(System.getenv().getOrDefault(REDIS_PORT, String.valueOf(DEFAULT_REDIS_PORT)));
    return new LettuceConnectionFactory(new RedisStandaloneConfiguration(host, port));
  }
}
