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
package org.mybatis.jpetstore.web;

import java.io.File;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;

/**
 * Main entry point for the executable JAR with embedded Tomcat.
 *
 * <p>Serves the existing web.xml configuration, JSPs, and static content
 * from the same URLs and port (8080) as the original WAR deployment.</p>
 */
public class JPetStoreApplication {

  /** The default port (kept as before). */
  private static final int DEFAULT_PORT = 8080;

  /** The context path (kept as root, as before). */
  private static final String CONTEXT_PATH = "";

  /**
   * Main.
   *
   * @param args the args
   */
  public static void main(String[] args) {
    int port = Integer.parseInt(System.getenv().getOrDefault("PORT", String.valueOf(DEFAULT_PORT)));

    Tomcat tomcat = new Tomcat();
    tomcat.setPort(port);
    tomcat.setHostname("0.0.0.0");

    // Use the web application directory as the base
    String webappDir = System.getenv().getOrDefault("WEBAPP_DIR", "src/main/webapp");
    File webappFile = new File(webappDir);
    if (!webappFile.exists()) {
      // Fallback to the classpath-based webapp directory
      webappFile = new File("src/main/webapp");
    }

    // Configure the context with the existing web.xml
    Context context = tomcat.addWebapp(CONTEXT_PATH, webappFile.getAbsolutePath());

    // Set the parent classloader to include the application classes
    context.setParentClassLoader(Thread.currentThread().getContextClassLoader());

    try {
      tomcat.start();
      tomcat.getServer().await();
    } catch (LifecycleException e) {
      e.printStackTrace();
      System.exit(1);
    }
  }
}
