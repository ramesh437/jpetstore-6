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

import org.apache.catalina.startup.Tomcat;

/**
 * Main application class that starts an embedded Tomcat server and deploys the existing web application (web.xml,
 * servlets, JSPs) at the same URLs.
 */
public class JPetStoreApplication {

  /** The context path. */
  private static final String CONTEXT_PATH = "";

  /** The port (defaults to 8080, overridable via PORT environment variable). */
  private static final int PORT = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));

  /**
   * Main.
   *
   * @param args
   *          the args
   *
   * @throws Exception
   *           if the server fails to start
   */
  public static void main(String[] args) throws Exception {
    Tomcat tomcat = new Tomcat();
    tomcat.setPort(PORT);

    // Deploy the existing web.xml at the same URL mappings
    File webappDir = new File("src/main/webapp");
    tomcat.addWebapp(CONTEXT_PATH, webappDir.getAbsolutePath());

    tomcat.start();
    tomcat.getServer().await();
  }
}
