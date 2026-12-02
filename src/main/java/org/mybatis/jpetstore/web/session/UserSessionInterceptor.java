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

import java.util.UUID;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * Binds a Redis-backed {@link UserSession} to each request, identified by a cookie, and persists changes after the
 * controller has run.
 */
@Component
public class UserSessionInterceptor implements HandlerInterceptor {

  /** The request attribute holding the user session. */
  public static final String REQUEST_ATTRIBUTE = UserSession.class.getName();
  /** The session cookie name. */
  public static final String COOKIE_NAME = "JPETSTORE_SID";

  /** The store. */
  private final UserSessionStore store;

  /**
   * Instantiates a new user session interceptor.
   *
   * @param store
   *          the store
   */
  @Autowired
  public UserSessionInterceptor(UserSessionStore store) {
    this.store = store;
  }

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    if (!(handler instanceof HandlerMethod)) {
      return true;
    }
    String sessionId = null;
    Cookie[] cookies = request.getCookies();
    if (cookies != null) {
      for (Cookie cookie : cookies) {
        if (COOKIE_NAME.equals(cookie.getName()) && isValid(cookie.getValue())) {
          sessionId = cookie.getValue();
          break;
        }
      }
    }
    if (sessionId == null) {
      sessionId = UUID.randomUUID().toString();
      addCookie(request, response, sessionId, -1);
    }
    request.setAttribute(REQUEST_ATTRIBUTE, new UserSession(sessionId, store));
    return true;
  }

  @Override
  public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
      ModelAndView modelAndView) {
    UserSession session = (UserSession) request.getAttribute(REQUEST_ATTRIBUTE);
    if (session == null) {
      return;
    }
    if (session.isInvalidated()) {
      addCookie(request, response, "", 0);
      return;
    }
    session.flush();
    boolean redirect = modelAndView == null || modelAndView.getViewName() == null
        || modelAndView.getViewName().startsWith("redirect:");
    if (!redirect) {
      // expose the signed-on account to the JSPs as ${accountBean}
      request.setAttribute("accountBean", session.getAttribute("accountBean"));
    }
  }

  /**
   * Checks if the cookie value is a well-formed session id.
   *
   * @param value
   *          the value
   *
   * @return true, if valid
   */
  private boolean isValid(String value) {
    try {
      UUID.fromString(value);
      return true;
    } catch (IllegalArgumentException e) {
      return false;
    }
  }

  /**
   * Adds the session cookie.
   *
   * @param request
   *          the request
   * @param response
   *          the response
   * @param value
   *          the value
   * @param maxAge
   *          the max age
   */
  private void addCookie(HttpServletRequest request, HttpServletResponse response, String value, int maxAge) {
    Cookie cookie = new Cookie(COOKIE_NAME, value);
    cookie.setHttpOnly(true);
    cookie.setSecure(request.isSecure());
    String contextPath = request.getContextPath();
    cookie.setPath(contextPath == null || contextPath.isEmpty() ? "/" : contextPath);
    cookie.setMaxAge(maxAge);
    response.addCookie(cookie);
  }
}
