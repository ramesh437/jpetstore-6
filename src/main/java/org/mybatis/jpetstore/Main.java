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

import java.io.File;

import org.apache.catalina.startup.Tomcat;

/**
 * Standalone application entry point: starts the embedded Tomcat container and serves the JPetStore web application
 * from the project's existing web-content directory.
 */
public final class Main {

  private Main() {
    // Utility class
  }

  /**
   * Main method.
   *
   * @param args
   *          the command line arguments
   *
   * @throws Exception
   *           if the embedded container cannot be started
   */
  public static void main(String[] args) throws Exception {
    int port = 8080;
    String webappDir = new File("src/main/webapp").getAbsolutePath();
    Tomcat tomcat = new Tomcat();
    tomcat.setPort(port);
    tomcat.addWebapp("/jpetstore", webappDir);
    tomcat.getConnector();
    tomcat.start();
  }
}
