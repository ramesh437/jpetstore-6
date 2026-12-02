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
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Stores user session state in Memorystore for Redis so that any application instance can serve any request.
 */
@Component
public class UserSessionStore {

  /** The key prefix. */
  private static final String KEY_PREFIX = "jpetstore:session:";

  /** The redis template. */
  private final RedisTemplate<String, Object> redisTemplate;
  /** The session time to live. */
  private final Duration ttl;

  /**
   * Instantiates a new user session store.
   *
   * @param redisTemplate
   *          the redis template
   * @param ttlSeconds
   *          the session time to live in seconds
   */
  @Autowired
  public UserSessionStore(@Qualifier("sessionRedisTemplate") RedisTemplate<String, Object> redisTemplate,
      @Value("${SESSION_TTL_SECONDS:1800}") long ttlSeconds) {
    this.redisTemplate = redisTemplate;
    this.ttl = Duration.ofSeconds(ttlSeconds);
  }

  /**
   * Load all attributes of a session.
   *
   * @param sessionId
   *          the session id
   *
   * @return the attributes
   */
  public Map<String, Object> load(String sessionId) {
    String key = KEY_PREFIX + sessionId;
    HashOperations<String, String, Object> ops = redisTemplate.opsForHash();
    Map<String, Object> entries = ops.entries(key);
    Map<String, Object> result = new HashMap<>(entries);
    if (!result.isEmpty()) {
      redisTemplate.expire(key, ttl);
    }
    return result;
  }

  /**
   * Save attributes and remove attributes of a session.
   *
   * @param sessionId
   *          the session id
   * @param toSave
   *          the attributes to save
   * @param toRemove
   *          the attribute names to remove
   */
  public void save(String sessionId, Map<String, Object> toSave, Collection<String> toRemove) {
    String key = KEY_PREFIX + sessionId;
    HashOperations<String, String, Object> ops = redisTemplate.opsForHash();
    if (!toRemove.isEmpty()) {
      ops.delete(key, toRemove.toArray());
    }
    if (!toSave.isEmpty()) {
      ops.putAll(key, toSave);
      redisTemplate.expire(key, ttl);
    }
  }

  /**
   * Delete a session.
   *
   * @param sessionId
   *          the session id
   */
  public void delete(String sessionId) {
    redisTemplate.delete(KEY_PREFIX + sessionId);
  }
}
