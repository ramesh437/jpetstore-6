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
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;

import org.apache.catalina.startup.Tomcat;

/**
 * Main application entry point that starts an embedded Tomcat server.
 * Replaces WAR deployment to an external application server with a self-contained executable JAR.
 */
public class TomcatApplication {

  /** The default port. */
  private static final int DEFAULT_PORT = 8080;

  /**
   * Main.
   *
   * @param args the args
   * @throws Exception if the server fails to start
   */
  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(System.getenv().getOrDefault("PORT", String.valueOf(DEFAULT_PORT)));
    String contextPath = System.getenv().getOrDefault("CONTEXT_PATH", "");

    Tomcat tomcat = new Tomcat();
    tomcat.setPort(port);
    tomcat.getConnector().setProperty("connectionTimeout", "20000");

    // Deploy the existing webapp directory (web.xml, JSPs, static files)
    File webappDir = findWebappDir();
    tomcat.addWebapp(contextPath, webappDir.getAbsolutePath());

    tomcat.start();
    tomcat.getServer().await();
  }

  /**
   * Finds the webapp directory. In a packaged JAR, webapp resources are under
   * classpath:/webapp. In development, they are at src/main/webapp.
   *
   * @return the webapp directory
   * @throws URISyntaxException if the resource path is invalid
   */
  private static File findWebappDir() throws URISyntaxException {
    URL resource = TomcatApplication.class.getClassLoader().getResource("webapp/WEB-INF/web.xml");
    if (resource != null) {
      // Packaged JAR: webapp is under classpath
      String path = resource.toURI().toString();
      String webappPath = path.substring(0, path.indexOf("WEB-INF/"));
      return Path.of(java.net.URI.create(webappPath)).toFile();
    }
    // Development mode
    File devWebapp = Path.of("src/main/webapp").toFile();
    if (devWebapp.exists()) {
      return devWebapp;
    }
    return Path.of("src/main/webapp").toFile();
  }
}
