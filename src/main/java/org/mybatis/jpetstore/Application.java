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

import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.valves.RemoteIpValve;

/**
 * Main entry point for the JPetStore application, starting an embedded Tomcat server.
 */
public class Application {

  /** The default port. */
  private static final int DEFAULT_PORT = 8080;

  /**
   * Main.
   *
   * @param args
   *          the args
   *
   * @throws Exception
   *           if Tomcat fails to start
   */
  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(System.getenv().getOrDefault("PORT", String.valueOf(DEFAULT_PORT)));

    Tomcat tomcat = new Tomcat();
    tomcat.setPort(port);
    tomcat.setBaseDir("target/tomcat");

    String webappDir = new File("src/main/webapp").getAbsolutePath();
    tomcat.addWebapp("", webappDir);

    // Enable HTTP headers for reverse proxy support
    RemoteIpValve remoteIpValve = new RemoteIpValve();
    remoteIpValve.setProtocolHeader("X-Forwarded-Proto");
    remoteIpValve.setRemoteIpHeader("X-Forwarded-For");
    tomcat.getEngine().getPipeline().addValve(remoteIpValve);

    try {
      tomcat.start();
      tomcat.getServer().await();
    } catch (LifecycleException e) {
      System.err.println("Failed to start Tomcat: " + e.getMessage());
      e.printStackTrace();
      System.exit(1);
    }
  }
}
