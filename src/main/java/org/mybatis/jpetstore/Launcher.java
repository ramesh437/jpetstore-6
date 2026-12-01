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
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;

/**
 * Entry point of the self-contained executable JAR. Starts an embedded Tomcat that serves the JPetStore web
 * application, so no external application server is required (suitable for Amazon ECS, EKS and AWS Fargate).
 * <p>
 * Configuration (12-factor, via environment variables or system properties):
 * <ul>
 * <li>{@code PORT} / {@code SERVER_PORT} - HTTP port (default 8080)</li>
 * <li>{@code CONTEXT_PATH} - web application context path (default {@code /jpetstore})</li>
 * </ul>
 */
public final class Launcher {

  private static final String WEBAPP_RESOURCE_DIR = "/webapp";
  private static final String DEFAULT_CONTEXT_PATH = "/jpetstore";
  private static final int DEFAULT_PORT = 8080;

  private Launcher() {
    // utility entry point
  }

  public static void main(String[] args) throws Exception {
    int port = resolvePort();
    String contextPath = resolveContextPath();

    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    baseDir.toFile().deleteOnExit();

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());

    tomcat.setPort(port);
    tomcat.getConnector();
    tomcat.getHost().setAppBase(baseDir.toString());

    Path docBase = Files.createDirectories(baseDir.resolve("webapp-root"));
    Context context = tomcat.addWebapp(contextPath, docBase.toString());
    context.setParentClassLoader(Launcher.class.getClassLoader());

    WebResourceRoot resources = new StandardRoot(context);
    addWebContent(resources);
    context.setResources(resources);

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        tomcat.stop();
        tomcat.destroy();
      } catch (Exception e) {
        // ignore errors during shutdown
      }
    }, "tomcat-shutdown"));

    tomcat.start();
    tomcat.getServer().await();
  }

  private static void addWebContent(WebResourceRoot resources) throws URISyntaxException {
    File location = new File(Launcher.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    if (location.isFile()) {
      // Running from the executable JAR: web content is bundled under /webapp
      resources.addJarResources(new JarResourceSet(resources, "/", location.getAbsolutePath(), WEBAPP_RESOURCE_DIR));
    } else {
      // Running from an IDE / exploded classes directory
      File sourceWebapp = new File("src/main/webapp");
      File webapp = sourceWebapp.isDirectory() ? sourceWebapp : new File(location, "webapp");
      resources.addPreResources(new DirResourceSet(resources, "/", webapp.getAbsolutePath(), "/"));
    }
  }

  private static int resolvePort() {
    String value = firstNonBlank(System.getenv("PORT"), System.getenv("SERVER_PORT"), System.getProperty("server.port"));
    if (value == null) {
      return DEFAULT_PORT;
    }
    try {
      return Integer.parseInt(value.trim());
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("Invalid port value: " + value, e);
    }
  }

  private static String resolveContextPath() {
    String value = firstNonBlank(System.getenv("CONTEXT_PATH"), System.getProperty("server.context-path"));
    if (value == null) {
      return DEFAULT_CONTEXT_PATH;
    }
    value = value.trim();
    if ("/".equals(value)) {
      return "";
    }
    return value.startsWith("/") ? value : "/" + value;
  }

  private static String firstNonBlank(String... values) {
    for (String value : values) {
      if (value != null && !value.trim().isEmpty()) {
        return value;
      }
    }
    return null;
  }
}
