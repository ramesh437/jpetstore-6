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
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.session.data.redis.config.ConfigureRedisAction;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

/**
 * Keeps the HTTP session in Google Cloud Memorystore for Redis, so that any instance can serve any request.
 *
 * <p>
 * The host, the port and the TLS switch come from REDIS_HOST, REDIS_PORT and REDIS_SSL. The connection to Redis is made
 * lazily on the first session access, so the application starts even when Redis cannot be reached.
 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800)
public class SessionConfig {

  /**
   * Redis connection factory (Lettuce) for the session store.
   *
   * @param host
   *          the Redis host
   * @param port
   *          the Redis port
   * @param ssl
   *          whether to use TLS
   *
   * @return the connection factory
   */
  @Bean
  public LettuceConnectionFactory redisConnectionFactory(@Value("${REDIS_HOST:localhost}") String host,
      @Value("${REDIS_PORT:6379}") int port, @Value("${REDIS_SSL:false}") boolean ssl) {
    LettuceClientConfiguration.LettuceClientConfigurationBuilder clientConfig = LettuceClientConfiguration.builder();
    if (ssl) {
      clientConfig.useSsl();
    }
    return new LettuceConnectionFactory(new RedisStandaloneConfiguration(host, port), clientConfig.build());
  }

  /**
   * Memorystore does not allow the CONFIG command, so the session repository must not try to run it at startup.
   *
   * @return the no-op action
   */
  @Bean
  public static ConfigureRedisAction configureRedisAction() {
    return ConfigureRedisAction.NO_OP;
  }
}
