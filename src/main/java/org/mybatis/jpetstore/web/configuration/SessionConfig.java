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
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;
import org.springframework.session.web.context.AbstractHttpSessionApplicationInitializer;

/**
 * The Class SessionConfig.
 *
 * Enables Redis-backed HTTP sessions via Spring Session, replacing
 * server-local session storage with Google Cloud Memorystore for Redis
 * so that session state is shared across all instances (cr-java-0065).
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800)
public class SessionConfig extends AbstractHttpSessionApplicationInitializer {

  /** The redis host. */
  @Value("${REDIS_HOST:localhost}")
  private String redisHost;

  /** The redis port. */
  @Value("${REDIS_PORT:6379}")
  private int redisPort;

  /**
   * Redis connection factory.
   *
   * @return the redis connection factory
   */
  @Bean
  public RedisConnectionFactory redisConnectionFactory() {
    LettuceConnectionFactory factory = new LettuceConnectionFactory();
    factory.setHostName(redisHost);
    factory.setPort(redisPort);
    return factory;
  }

}
