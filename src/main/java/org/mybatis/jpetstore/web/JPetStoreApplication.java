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
 * The Class JPetStoreApplication.
 *
 * <p>Bootstraps an embedded Tomcat server that serves the existing web.xml,
 * JSPs and static resources from the project's web-content directory,
 * preserving the original deployment layout and URLs.</p>
 */
public final class JPetStoreApplication {

  private JPetStoreApplication() {
  }

  /**
   * Main.
   *
   * @param args the args
   * @throws Exception the exception
   */
  public static void main(String[] args) throws Exception {
    String port = System.getenv().getOrDefault("PORT", "8080");
    int portNumber = Integer.parseInt(port);

    Tomcat tomcat = new Tomcat();
    tomcat.setPort(portNumber);
    tomcat.setBaseDir("target/tomcat");

    // Serve the existing web-content directory (web.xml, JSPs, static resources)
    // from its original location so URLs and routes are unchanged.
    File webappDir = new File("src/main/webapp");
    if (!webappDir.exists()) {
      // Fall back to the packaged classpath resource directory for executable JAR
      webappDir = new File("target/classes");
    }
    tomcat.addWebapp("", webappDir.getAbsolutePath());

    tomcat.start();
    tomcat.getServer().await();
  }

}
