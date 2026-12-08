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

import org.apache.catalina.startup.Tomcat;

/**
 * The Class JPetStoreApplication.
 */
public class JPetStoreApplication {

  /** The default port. */
  private static final int DEFAULT_PORT = 8080;

  /** The context path. */
  private static final String CONTEXT_PATH = "/jpetstore";

  /** The webapp directory. */
  private static final String WEBAPP_DIR = "src/main/webapp";

  /**
   * Program entry point.
   *
   * @param args
   *          the arguments
   */
  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(System.getenv().getOrDefault("PORT", String.valueOf(DEFAULT_PORT)));

    Tomcat tomcat = new Tomcat();
    tomcat.setPort(port);
    tomcat.setBaseDir(System.getProperty("java.io.tmpdir"));
    tomcat.addWebapp(CONTEXT_PATH, WEBAPP_DIR);

    tomcat.start();
    tomcat.getServer().await();
  }

}
