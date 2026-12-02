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
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.mybatis.jpetstore.web.configuration.StaxFactoryInitializationListener;

/**
 * Entry point of the self-contained executable JAR. Starts an embedded Tomcat that serves the web application packaged
 * inside the JAR (JSPs, static content and WEB-INF/web.xml under {@code /webapp}).
 * <p>
 * Configuration (12-factor, via environment variables):
 * <ul>
 * <li>{@code PORT} (or {@code SERVER_PORT}) - HTTP port, default {@code 8080} (Cloud Run injects {@code PORT})</li>
 * <li>{@code CONTEXT_PATH} - web application context path, default {@code /jpetstore}; use empty string for root</li>
 * </ul>
 */
public final class JpetstoreApplication {

  private static final String DEFAULT_PORT = "8080";
  private static final String DEFAULT_CONTEXT_PATH = "/jpetstore";
  private static final String WEBAPP_RESOURCE_DIR = "/webapp";

  private JpetstoreApplication() {
  }

  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(env("PORT", env("SERVER_PORT", DEFAULT_PORT)));
    String contextPath = normalizeContextPath(System.getenv().getOrDefault("CONTEXT_PATH", DEFAULT_CONTEXT_PATH));

    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    Path docBase = Files.createDirectories(baseDir.resolve("docbase"));

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());
    tomcat.setPort(port);
    tomcat.getConnector();
    tomcat.getHost().setAutoDeploy(false);
    // No shutdown port: the container runtime stops the process with SIGTERM
    tomcat.getServer().setPort(-1);

    Context context = tomcat.addWebapp(contextPath, docBase.toString());

    WebResourceRoot resources = new StandardRoot(context);
    File codeSource = new File(JpetstoreApplication.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    if (codeSource.isFile()) {
      // Running from the executable JAR
      resources.addPreResources(new JarResourceSet(resources, "/", codeSource.getAbsolutePath(), WEBAPP_RESOURCE_DIR));
    } else {
      // Running from an IDE / exploded classes directory
      File webapp = new File(codeSource, "webapp");
      if (!webapp.isDirectory()) {
        webapp = new File("src/main/webapp");
      }
      resources.addPreResources(new DirResourceSet(resources, "/", webapp.getAbsolutePath(), "/"));
    }
    context.setResources(resources);

    // Annotated listeners in the classpath are not scanned (they are not under WEB-INF/classes), register explicitly
    context.addApplicationListener(StaxFactoryInitializationListener.class.getName());

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        tomcat.stop();
        tomcat.destroy();
      } catch (Exception e) {
        // ignore errors during shutdown
      }
    }));

    tomcat.start();
    tomcat.getServer().await();
  }

  private static String env(String name, String defaultValue) {
    String value = System.getenv(name);
    return value == null || value.isEmpty() ? defaultValue : value;
  }

  private static String normalizeContextPath(String path) {
    String p = path.trim();
    if ("/".equals(p) || p.isEmpty()) {
      return "";
    }
    return p.startsWith("/") ? p : "/" + p;
  }
}
