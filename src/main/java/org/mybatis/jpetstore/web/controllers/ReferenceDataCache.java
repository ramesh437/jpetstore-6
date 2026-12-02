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
package org.mybatis.jpetstore.web.controllers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

/**
 * Reference data (drop-down lists) store backed by AWS ElastiCache for Redis instead of unbounded in-JVM collections.
 * <p>
 * The ElastiCache parameter group is expected to be configured with {@code maxmemory-policy=allkeys-lru} so that the
 * cache is memory bounded and evicts least recently used keys. Each entry written has a TTL and a maximum number of
 * elements, so the data can never grow without limit. If ElastiCache is not configured (environment variable
 * {@code ELASTICACHE_REDIS_HOST} not set) or is unreachable, the supplied defaults are returned (bounded copy).
 * </p>
 * <p>
 * Environment variables: ELASTICACHE_REDIS_HOST, ELASTICACHE_REDIS_PORT (default 6379), ELASTICACHE_REDIS_SSL (default
 * true), ELASTICACHE_REFDATA_TTL_SECONDS (default 3600).
 * </p>
 */
public final class ReferenceDataCache {

  private static final Logger LOGGER = Logger.getLogger(ReferenceDataCache.class.getName());

  /** Maximum number of elements allowed in a single cached list. */
  private static final int MAX_ELEMENTS = 100;
  private static final String KEY_PREFIX = "jpetstore:refdata:";

  private static volatile JedisPool pool;

  private ReferenceDataCache() {
  }

  /**
   * Gets a bounded, unmodifiable list of reference data, loading from / seeding to ElastiCache Redis.
   *
   * @param name
   *          the logical list name
   * @param defaults
   *          the default values (used to seed the cache and as fallback)
   *
   * @return the bounded unmodifiable list
   */
  public static List<String> getList(String name, List<String> defaults) {
    List<String> bounded = bound(defaults);
    JedisPool jedisPool = getPool();
    if (jedisPool == null) {
      return bounded;
    }
    String key = KEY_PREFIX + name;
    try (Jedis jedis = jedisPool.getResource()) {
      List<String> cached = jedis.lrange(key, 0, MAX_ELEMENTS - 1);
      if (cached != null && !cached.isEmpty()) {
        return Collections.unmodifiableList(new ArrayList<>(cached));
      }
      jedis.rpush(key, bounded.toArray(new String[0]));
      jedis.ltrim(key, 0, MAX_ELEMENTS - 1L);
      jedis.expire(key, ttlSeconds());
    } catch (RuntimeException e) {
      LOGGER.log(Level.WARNING, "ElastiCache unavailable, using default reference data for " + name, e);
    }
    return bounded;
  }

  private static List<String> bound(List<String> values) {
    List<String> copy = new ArrayList<>(values.subList(0, Math.min(values.size(), MAX_ELEMENTS)));
    return Collections.unmodifiableList(copy);
  }

  private static long ttlSeconds() {
    String value = System.getenv("ELASTICACHE_REFDATA_TTL_SECONDS");
    if (value != null && !value.trim().isEmpty()) {
      try {
        return Long.parseLong(value.trim());
      } catch (NumberFormatException e) {
        // fall through to default
      }
    }
    return 3600L;
  }

  private static JedisPool getPool() {
    String host = System.getenv("ELASTICACHE_REDIS_HOST");
    if (host == null || host.trim().isEmpty()) {
      return null;
    }
    if (pool == null) {
      synchronized (ReferenceDataCache.class) {
        if (pool == null) {
          int port = 6379;
          String portValue = System.getenv("ELASTICACHE_REDIS_PORT");
          if (portValue != null && !portValue.trim().isEmpty()) {
            try {
              port = Integer.parseInt(portValue.trim());
            } catch (NumberFormatException e) {
              LOGGER.warning("Invalid ELASTICACHE_REDIS_PORT, using 6379");
            }
          }
          String sslValue = System.getenv("ELASTICACHE_REDIS_SSL");
          boolean ssl = sslValue == null || sslValue.trim().isEmpty() || Boolean.parseBoolean(sslValue.trim());
          JedisPoolConfig config = new JedisPoolConfig();
          config.setMaxTotal(8);
          config.setMaxIdle(4);
          config.setMinIdle(0);
          pool = new JedisPool(config, host.trim(), port, 2000, ssl);
        }
      }
    }
    return pool;
  }
}
