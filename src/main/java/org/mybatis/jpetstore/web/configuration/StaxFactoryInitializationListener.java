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

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * The Class StaxFactoryInitializationListener.
 */
@WebListener
public class StaxFactoryInitializationListener implements ServletContextListener {

  @Override
  public void contextInitialized(ServletContextEvent sce) {
    // On Java 25+ the JDK-internal StAX factory classes (com.sun.xml.internal.stream.*)
    // are not exported and not loadable. Do not set the javax.xml.stream.* system
    // properties; let the JDK use its default service-loader-discovered StAX implementation.
  }

  @Override
  public void contextDestroyed(ServletContextEvent sce) {
    // Cleanup if necessary
  }
}
