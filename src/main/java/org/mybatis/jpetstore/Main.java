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
 * The Class Main.
 */
public class Main {

  /**
   * Main.
   *
   * @param args
   *          the args
   * @throws Exception
   *           the exception
   */
  public static void main(String[] args) throws Exception {
    Tomcat tomcat = new Tomcat();
    int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
    tomcat.setPort(port);

    File webappDir = new File("src/main/webapp");
    if (!webappDir.exists()) {
      // When running from a JAR, try to find the webapp in the classpath
      webappDir = new File(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getParentFile();
    }

    tomcat.addWebapp("", webappDir.getAbsolutePath());
    tomcat.start();
    tomcat.getServer().await();
  }

}
