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

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Request-scoped view of the user's state, which is persisted in an external store (Google Cloud Memorystore for Redis)
 * instead of the servlet container's in-memory HTTP session. This keeps the application instances stateless.
 */
public class UserSession {

  /** The session id (value of the session cookie). */
  private final String id;
  /** The backing store. */
  private final UserSessionStore store;
  /** The attributes loaded from the store during this request. */
  private final Map<String, Object> attributes = new HashMap<>();
  /** The attribute names that must be written back to the store. */
  private final Set<String> touched = new HashSet<>();
  /** The attribute names that must be removed from the store. */
  private final Set<String> removed = new HashSet<>();
  /** Whether the attributes were loaded. */
  private boolean loaded;
  /** Whether the session was invalidated. */
  private boolean invalidated;

  /**
   * Instantiates a new user session.
   *
   * @param id
   *          the id
   * @param store
   *          the store
   */
  public UserSession(String id, UserSessionStore store) {
    this.id = id;
    this.store = store;
  }

  /**
   * Gets the id.
   *
   * @return the id
   */
  public String getId() {
    return id;
  }

  /**
   * Gets the attribute.
   *
   * @param name
   *          the name
   *
   * @return the attribute, or null
   */
  public Object getAttribute(String name) {
    load();
    Object value = attributes.get(name);
    if (value != null) {
      // the object may be mutated in place by the caller, so write it back when the request completes
      touched.add(name);
    }
    return value;
  }

  /**
   * Sets the attribute.
   *
   * @param name
   *          the name
   * @param value
   *          the value
   */
  public void setAttribute(String name, Object value) {
    if (value == null) {
      removeAttribute(name);
      return;
    }
    load();
    attributes.put(name, value);
    removed.remove(name);
    touched.add(name);
  }

  /**
   * Removes the attribute.
   *
   * @param name
   *          the name
   */
  public void removeAttribute(String name) {
    load();
    attributes.remove(name);
    touched.remove(name);
    removed.add(name);
  }

  /**
   * Invalidate the session and delete its state from the store.
   */
  public void invalidate() {
    attributes.clear();
    touched.clear();
    removed.clear();
    loaded = true;
    invalidated = true;
    store.delete(id);
  }

  /**
   * Checks if is invalidated.
   *
   * @return true, if invalidated
   */
  public boolean isInvalidated() {
    return invalidated;
  }

  /**
   * Persist the changes made during the request to the store.
   */
  public void flush() {
    if (invalidated || !loaded) {
      return;
    }
    Map<String, Object> toSave = new HashMap<>();
    for (String name : touched) {
      Object value = attributes.get(name);
      if (value != null) {
        toSave.put(name, value);
      }
    }
    store.save(id, toSave, removed);
    touched.clear();
    removed.clear();
  }

  /**
   * Load the attributes from the store (once per request).
   */
  private void load() {
    if (!loaded) {
      attributes.putAll(store.load(id));
      loaded = true;
    }
  }
}
