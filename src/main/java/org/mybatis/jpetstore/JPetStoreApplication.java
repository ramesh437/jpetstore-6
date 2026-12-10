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
 * The Class JPetStoreApplication.
 */
public class JPetStoreApplication {

  /** The constant DEFAULT_PORT. */
  private static final int DEFAULT_PORT = 8080;

  /**
   * The main method.
   *
   * @param args the args
   * @throws Exception the exception
   */
  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(System.getenv().getOrDefault("PORT", String.valueOf(DEFAULT_PORT)));
    String contextPath = System.getenv().getOrDefault("CONTEXT_PATH", "");

    Tomcat tomcat = new Tomcat();
    tomcat.setPort(port);
    tomcat.getConnector();
    tomcat.setBaseDir(System.getProperty("java.io.tmpdir") + File.separator + "tomcat-base");

    String docBase = findDocBase();
    tomcat.addWebapp(contextPath, docBase);

    tomcat.start();
    tomcat.getServer().await();
  }

  /**
   * Find the doc base directory.
   *
   * @return the doc base
   */
  private static String findDocBase() {
    File webappDir = new File("src/main/webapp");
    if (webappDir.exists()) {
      return webappDir.getAbsolutePath();
    }
    File jarDir = new File(
        JPetStoreApplication.class.getProtectionDomain().getCodeSource().getLocation().getPath());
    return jarDir.getParentFile().getParentFile().getParentFile().getParentFile().getParentFile()
        .getAbsolutePath() + "/src/main/webapp";
  }

}
