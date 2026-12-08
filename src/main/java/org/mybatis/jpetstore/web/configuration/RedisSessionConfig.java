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
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

/**
 * Enables Spring Session backed by Redis when the ELASTICACHE_ENDPOINT environment variable is set. When the variable
 * is unset, this class is not registered and the application falls back to in-memory sessions, exactly as it did before
 * this migration.
 */
@Configuration
@Conditional(RedisSessionConfig.ElastiCacheEndpointPresentCondition.class)
@EnableRedisHttpSession
public class RedisSessionConfig {

  /** The default redis port. */
  private static final int DEFAULT_REDIS_PORT = 6379;

  /**
   * Returns {@code true} when the ELASTICACHE_ENDPOINT environment variable is set to a non-blank value.
   */
  static class ElastiCacheEndpointPresentCondition implements Condition {

    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
      String endpoint = System.getenv("ELASTICACHE_ENDPOINT");
      return endpoint != null && !endpoint.trim().isEmpty();
    }

  }

  /**
   * Creates the Redis connection factory from the ELASTICACHE_ENDPOINT environment variable.
   *
   * @return the connection factory
   */
  @Bean
  public LettuceConnectionFactory redisConnectionFactory() {
    String endpoint = System.getenv("ELASTICACHE_ENDPOINT");
    int port = Integer.parseInt(System.getenv().getOrDefault("ELASTICACHE_PORT", String.valueOf(DEFAULT_REDIS_PORT)));
    return new LettuceConnectionFactory(endpoint, port);
  }

}
