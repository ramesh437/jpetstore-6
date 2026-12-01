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
    // Use the standard JDK StAX factory class names that are available in Java 9+.
    // The com.sun.xml.internal.* classes were removed from the public API in Java 9+;
    // use the standard javax.xml.stream system properties with the JDK's built-in
    // implementation class names that are accessible via the module system.
    // Clearing these properties allows the JDK's default ServiceLoader to pick the
    // correct implementation, which is the safest approach for Java 25.
    System.clearProperty("javax.xml.stream.XMLInputFactory");
    System.clearProperty("javax.xml.stream.XMLOutputFactory");
    System.clearProperty("javax.xml.stream.XMLEventFactory");
  }

  @Override
  public void contextDestroyed(ServletContextEvent sce) {
    // Cleanup if necessary
  }
}
