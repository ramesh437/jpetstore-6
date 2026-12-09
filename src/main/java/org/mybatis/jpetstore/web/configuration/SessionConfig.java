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

import java.util.concurrent.ConcurrentHashMap;

import org.aopalliance.intercept.MethodInterceptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.SmartLifecycle;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.session.MapSessionRepository;
import org.springframework.session.config.annotation.web.http.EnableSpringHttpSession;
import org.springframework.session.data.redis.config.ConfigureRedisAction;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

/**
 * Keeps the HTTP session state (account, cart and order) outside the application instance, in Amazon ElastiCache for
 * Redis, through Spring Session. The controllers keep using {@code HttpSession} unchanged.
 * <p>
 * The ElastiCache endpoint is read from {@code ELASTICACHE_ENDPOINT} (port {@code REDIS_PORT}, default 6379; TLS
 * {@code REDIS_SSL}, default true). The connection is opened on first use, so the application starts when the cache
 * cannot be reached. When {@code ELASTICACHE_ENDPOINT} is not set, sessions stay in the instance's memory as before.
 */
@Configuration
public class SessionConfig {

  /** The environment variable holding the ElastiCache endpoint. */
  static final String ENDPOINT_VARIABLE = "ELASTICACHE_ENDPOINT";
  /** The environment variable holding the Redis port. */
  static final String PORT_VARIABLE = "REDIS_PORT";
  /** The environment variable switching TLS on or off. */
  static final String SSL_VARIABLE = "REDIS_SSL";
  /** The default Redis port. */
  static final int DEFAULT_REDIS_PORT = 6379;
  /** The name of Spring Session's Redis listener container bean. */
  static final String LISTENER_CONTAINER_BEAN = "springSessionRedisMessageListenerContainer";
  /** The logger. */
  private static final Logger LOGGER = LoggerFactory.getLogger(SessionConfig.class);
  /** The session timeout in seconds (30 minutes, as the servlet container had it). */
  static final int SESSION_TIMEOUT_SECONDS = 1800;

  /**
   * Matches when an ElastiCache endpoint is configured.
   */
  static class RedisEndpointConfigured implements Condition {
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
      return isConfigured(context.getEnvironment());
    }
  }

  /**
   * Matches when no ElastiCache endpoint is configured.
   */
  static class RedisEndpointMissing implements Condition {
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
      return !isConfigured(context.getEnvironment());
    }
  }

  static boolean isConfigured(Environment environment) {
    String endpoint = environment.getProperty(ENDPOINT_VARIABLE);
    return endpoint != null && !endpoint.trim().isEmpty();
  }

  /**
   * Sessions in Amazon ElastiCache for Redis.
   */
  @Configuration
  @Conditional(RedisEndpointConfigured.class)
  @EnableRedisHttpSession(maxInactiveIntervalInSeconds = SESSION_TIMEOUT_SECONDS)
  static class RedisSessionConfig {

    @Bean
    public LettuceConnectionFactory redisConnectionFactory(Environment environment) {
      String endpoint = environment.getProperty(ENDPOINT_VARIABLE).trim();
      int port;
      try {
        port = Integer.parseInt(environment.getProperty(PORT_VARIABLE, String.valueOf(DEFAULT_REDIS_PORT)).trim());
      } catch (NumberFormatException e) {
        port = DEFAULT_REDIS_PORT;
      }
      boolean ssl = Boolean.parseBoolean(environment.getProperty(SSL_VARIABLE, "true"));

      RedisStandaloneConfiguration server = new RedisStandaloneConfiguration(endpoint, port);
      LettuceClientConfiguration.LettuceClientConfigurationBuilder client = LettuceClientConfiguration.builder();
      if (ssl) {
        client.useSsl();
      }
      return new LettuceConnectionFactory(server, client.build());
    }

    /**
     * Keeps Spring Session from subscribing to Redis while the context starts, so the application starts when the cache
     * cannot be reached.
     *
     * @return the post processor
     */
    @Bean
    public static BeanPostProcessor sessionListenerContainerPostProcessor() {
      return new BeanPostProcessor() {
        @Override
        public Object postProcessAfterInitialization(Object bean, String beanName) {
          if (bean instanceof RedisMessageListenerContainer && LISTENER_CONTAINER_BEAN.equals(beanName)) {
            ProxyFactory proxyFactory = new ProxyFactory(bean);
            proxyFactory.setProxyTargetClass(true);
            proxyFactory
                .addAdvice((MethodInterceptor) invocation -> "isAutoStartup".equals(invocation.getMethod().getName())
                    ? Boolean.FALSE : invocation.proceed());
            return proxyFactory.getProxy(SessionConfig.class.getClassLoader());
          }
          return bean;
        }
      };
    }

    /**
     * Subscribes to the session events once the context is up; a cache that cannot be reached is logged, not thrown.
     *
     * @param container
     *          the Spring Session listener container
     *
     * @return the lifecycle
     */
    @Bean
    public SmartLifecycle sessionListenerStarter(
        @Qualifier(LISTENER_CONTAINER_BEAN) final RedisMessageListenerContainer container) {
      return new SmartLifecycle() {
        @Override
        public void start() {
          try {
            container.start();
          } catch (RuntimeException e) {
            LOGGER.warn("Session event subscription not started: {}", e.getClass().getName());
          }
        }

        @Override
        public void stop() {
          // the container is stopped by the context
        }

        @Override
        public boolean isRunning() {
          return container.isRunning();
        }

        @Override
        public int getPhase() {
          return Integer.MAX_VALUE;
        }
      };
    }

    /**
     * ElastiCache does not allow the CONFIG command Spring Session would otherwise run when it starts.
     *
     * @return the no-op action
     */
    @Bean
    public static ConfigureRedisAction configureRedisAction() {
      return ConfigureRedisAction.NO_OP;
    }
  }

  /**
   * Sessions in the instance's memory, when no ElastiCache endpoint is configured.
   */
  @Configuration
  @Conditional(RedisEndpointMissing.class)
  @EnableSpringHttpSession
  static class LocalSessionConfig {

    @Bean
    public MapSessionRepository sessionRepository() {
      MapSessionRepository repository = new MapSessionRepository(new ConcurrentHashMap<>());
      repository.setDefaultMaxInactiveInterval(SESSION_TIMEOUT_SECONDS);
      return repository;
    }
  }
}
