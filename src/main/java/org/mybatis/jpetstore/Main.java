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
import java.util.Map;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.mybatis.jpetstore.web.configuration.StaxFactoryInitializationListener;

/**
 * Starts the application on an embedded Tomcat, so that it runs as an executable jar instead of a WAR deployed to an
 * external application server.
 *
 * <p>
 * The web.xml, the servlets, the JSPs and the static pages are the ones of the existing web-content directory
 * (src/main/webapp by default), served at the same context path (/jpetstore) and the same port (8080) as before.
 * Settings: PORT, APP_CONTEXT_PATH and APP_WEBAPP_DIR.
 */
public final class Main {

  /** The default port. */
  private static final String DEFAULT_PORT = "8080";
  /** The default context path (the name of the former WAR). */
  private static final String DEFAULT_CONTEXT_PATH = "/jpetstore";
  /** The default web-content directory. */
  private static final String DEFAULT_WEBAPP_DIR = "src/main/webapp";

  private Main() {
    // main class only
  }

  /**
   * Starts the embedded server and waits for it.
   *
   * @param args
   *          the arguments (not used)
   *
   * @throws LifecycleException
   *           if the server cannot be started
   */
  public static void main(String[] args) throws LifecycleException {
    Map<String, String> env = System.getenv();
    int port = Integer.parseInt(env.getOrDefault("PORT", DEFAULT_PORT));
    String contextPath = env.getOrDefault("APP_CONTEXT_PATH", DEFAULT_CONTEXT_PATH);
    String webappDir = env.getOrDefault("APP_WEBAPP_DIR", DEFAULT_WEBAPP_DIR);

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(Path.of(System.getProperty("java.io.tmpdir"), "jpetstore-tomcat-" + port).toString());
    tomcat.setPort(port);
    tomcat.getConnector();

    Context context = tomcat.addWebapp(contextPath, Path.of(webappDir).toAbsolutePath().toString());
    // The listener was found by annotation scanning of WEB-INF/classes in the WAR; the jar has no such folder.
    context.addApplicationListener(StaxFactoryInitializationListener.class.getName());

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        tomcat.stop();
        tomcat.destroy();
      } catch (LifecycleException e) {
        // shutting down anyway
      }
    }));

    tomcat.start();
    tomcat.getServer().await();
  }
}
