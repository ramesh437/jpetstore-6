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
package org.mybatis.jpetstore;

import java.nio.file.Path;

import org.apache.catalina.startup.Tomcat;

/**
 * Main entry point that starts an embedded Tomcat server.
 */
public class Application {

  private static final int DEFAULT_PORT = 8080;

  /**
   * Main.
   *
   * @param args the args
   * @throws Exception if an error occurs
   */
  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(System.getenv().getOrDefault("PORT", String.valueOf(DEFAULT_PORT)));

    Tomcat tomcat = new Tomcat();
    tomcat.setPort(port);

    // Point Tomcat at the webapp directory so existing JSPs, HTML and static
    // content stay at their same URLs.
    String webappDir = Path.of("src/main/webapp").toAbsolutePath().toString();
    tomcat.addWebapp("", webappDir);

    tomcat.start();
    tomcat.getServer().await();
  }
}
