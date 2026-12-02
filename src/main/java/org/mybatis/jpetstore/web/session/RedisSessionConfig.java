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
package org.mybatis.jpetstore.web.session;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.JdkSerializationRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Connection settings for Google Cloud Memorystore for Redis. All values come from environment variables.
 */
@Configuration
public class RedisSessionConfig {

  /**
   * Redis connection factory.
   *
   * @param host
   *          the Memorystore host (REDIS_HOST)
   * @param port
   *          the Memorystore port (REDIS_PORT)
   * @param password
   *          the AUTH string (REDIS_PASSWORD), optional
   * @param ssl
   *          whether in-transit encryption is enabled (REDIS_SSL_ENABLED)
   *
   * @return the connection factory
   */
  @Bean(destroyMethod = "destroy")
  public LettuceConnectionFactory redisConnectionFactory(@Value("${REDIS_HOST:localhost}") String host,
      @Value("${REDIS_PORT:6379}") int port, @Value("${REDIS_PASSWORD:}") String password,
      @Value("${REDIS_SSL_ENABLED:false}") boolean ssl) {
    RedisStandaloneConfiguration configuration = new RedisStandaloneConfiguration(host, port);
    if (password != null && !password.isEmpty()) {
      configuration.setPassword(RedisPassword.of(password));
    }
    LettuceClientConfiguration.LettuceClientConfigurationBuilder builder = LettuceClientConfiguration.builder()
        .commandTimeout(Duration.ofSeconds(2));
    if (ssl) {
      builder.useSsl();
    }
    return new LettuceConnectionFactory(configuration, builder.build());
  }

  /**
   * Redis template used to store session attributes.
   *
   * @param connectionFactory
   *          the connection factory
   *
   * @return the redis template
   */
  @Bean
  public RedisTemplate<String, Object> sessionRedisTemplate(RedisConnectionFactory connectionFactory) {
    RedisTemplate<String, Object> template = new RedisTemplate<>();
    template.setConnectionFactory(connectionFactory);
    JdkSerializationRedisSerializer valueSerializer = new JdkSerializationRedisSerializer(
        getClass().getClassLoader());
    template.setKeySerializer(new StringRedisSerializer());
    template.setHashKeySerializer(new StringRedisSerializer());
    template.setValueSerializer(valueSerializer);
    template.setHashValueSerializer(valueSerializer);
    return template;
  }
}
