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

import io.lettuce.core.ClientOptions;
import io.lettuce.core.SocketOptions;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.session.data.redis.config.ConfigureRedisAction;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

/**
 * Keeps the HTTP session in Memorystore for Redis, so any instance can serve any request.
 * <p>
 * The connection is configured from the environment: {@code REDIS_HOST}, {@code REDIS_PORT}, {@code REDIS_PASSWORD} and
 * {@code REDIS_SSL}. The Redis connection is opened lazily, on the first session access, so the application starts even
 * when Redis cannot be reached.
 */
@Configuration
@EnableRedisHttpSession
public class SessionConfig {

  /** The default Redis host. */
  private static final String DEFAULT_REDIS_HOST = "localhost";
  /** The default Redis port. */
  private static final int DEFAULT_REDIS_PORT = 6379;
  /** The Redis command timeout in milliseconds. */
  private static final long REDIS_COMMAND_TIMEOUT_MILLIS = 2000L;
  /** The Redis connect timeout in milliseconds. */
  private static final long REDIS_CONNECT_TIMEOUT_MILLIS = 2000L;

  /**
   * Redis connection factory.
   *
   * @param environment
   *          the environment
   *
   * @return the redis connection factory
   */
  @Bean
  public RedisConnectionFactory redisConnectionFactory(Environment environment) {
    RedisStandaloneConfiguration server = new RedisStandaloneConfiguration(
        environment.getProperty("REDIS_HOST", DEFAULT_REDIS_HOST),
        environment.getProperty("REDIS_PORT", Integer.class, DEFAULT_REDIS_PORT));
    String password = environment.getProperty("REDIS_PASSWORD");
    if (password != null && !password.isEmpty()) {
      server.setPassword(RedisPassword.of(password));
    }

    ClientOptions clientOptions = ClientOptions.builder()
        .socketOptions(SocketOptions.builder().connectTimeout(Duration.ofMillis(REDIS_CONNECT_TIMEOUT_MILLIS)).build())
        .build();
    LettuceClientConfiguration.LettuceClientConfigurationBuilder client = LettuceClientConfiguration.builder()
        .commandTimeout(Duration.ofMillis(REDIS_COMMAND_TIMEOUT_MILLIS)).clientOptions(clientOptions);
    if (environment.getProperty("REDIS_SSL", Boolean.class, Boolean.FALSE)) {
      client.useSsl();
    }
    return new LettuceConnectionFactory(server, client.build());
  }

  /**
   * Memorystore does not allow the CONFIG command, so the keyspace notification setup is left to the instance.
   *
   * @return the configure redis action
   */
  @Bean
  public static ConfigureRedisAction configureRedisAction() {
    return ConfigureRedisAction.NO_OP;
  }
}
