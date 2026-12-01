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
 * Externalizes HTTP session state to Google Cloud Memorystore for Redis using Spring Session, so the application
 * instances stay stateless and can scale horizontally.
 *
 * <p>
 * Configuration (12-factor, environment variables):
 * <ul>
 * <li>REDIS_HOST (default: localhost) - Memorystore instance IP / hostname</li>
 * <li>REDIS_PORT (default: 6379)</li>
 * <li>REDIS_PASSWORD (optional) - Memorystore AUTH string, inject from Secret Manager</li>
 * <li>REDIS_DATABASE (default: 0)</li>
 * <li>SESSION_TIMEOUT_SECONDS (default: 1800)</li>
 * <li>SESSION_REDIS_NAMESPACE (default: jpetstore:session)</li>
 * </ul>
 */
@Configuration
@EnableRedisHttpSession(redisNamespace = "jpetstore:session")
public class RedisSessionConfig {

  private static String env(String name, String defaultValue) {
    String value = System.getenv(name);
    return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
  }

  /**
   * Redis connection factory pointing at Memorystore for Redis.
   *
   * @return the connection factory
   */
  @Bean
  public LettuceConnectionFactory redisConnectionFactory() {
    RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(env("REDIS_HOST", "localhost"),
        Integer.parseInt(env("REDIS_PORT", "6379")));
    config.setDatabase(Integer.parseInt(env("REDIS_DATABASE", "0")));
    String password = System.getenv("REDIS_PASSWORD");
    if (password != null && !password.isEmpty()) {
      config.setPassword(RedisPassword.of(password));
    }
    return new LettuceConnectionFactory(config);
  }

  /**
   * Session timeout is configurable through the environment.
   *
   * @return the post processor applying the timeout
   */
  @Bean
  public static org.springframework.beans.factory.config.BeanPostProcessor sessionTimeoutPostProcessor() {
    final int timeout = Integer.parseInt(env("SESSION_TIMEOUT_SECONDS", "1800"));
    return new org.springframework.beans.factory.config.BeanPostProcessor() {
      @Override
      public Object postProcessBeforeInitialization(Object bean, String beanName) {
        if (bean instanceof org.springframework.session.data.redis.RedisIndexedSessionRepository) {
          ((org.springframework.session.data.redis.RedisIndexedSessionRepository) bean)
              .setDefaultMaxInactiveInterval(timeout);
        }
        return bean;
      }
    };
  }
}
