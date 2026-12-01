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
import org.apache.catalina.LifecycleException;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;

/**
 * Entry point of the self-contained (executable JAR) JPetStore application. It starts an embedded Tomcat that serves
 * the web resources bundled in the JAR, so no external application server / WAR deployment is required.
 * <p>
 * Configuration is read from environment variables (12-factor), compatible with GKE / Cloud Run:
 * <ul>
 * <li>PORT - HTTP port to listen on (default: 8080; Cloud Run injects this variable)</li>
 * <li>CONTEXT_PATH - servlet context path (default: empty, i.e. root)</li>
 * </ul>
 */
public final class JPetStoreApplication {

  private static final String WEBAPP_RESOURCE_DIR = "webapp";

  private JPetStoreApplication() {
    // entry point only
  }

  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(env("PORT", env("SERVER_PORT", "8080")));
    String contextPath = normalizeContextPath(env("CONTEXT_PATH", ""));

    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    Path docBase = Files.createDirectories(baseDir.resolve("webapp"));

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());
    tomcat.setPort(port);
    tomcat.getConnector();

    Context context = tomcat.addWebapp(contextPath, docBase.toString());
    context.setParentClassLoader(JPetStoreApplication.class.getClassLoader());

    WebResourceRoot resources = new StandardRoot(context);
    addWebResources(resources);
    context.setResources(resources);

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        tomcat.stop();
        tomcat.destroy();
      } catch (LifecycleException e) {
        // ignore errors while shutting down
      }
    }));

    tomcat.start();
    tomcat.getServer().await();
  }

  private static void addWebResources(WebResourceRoot resources) throws URISyntaxException {
    File location = new File(JPetStoreApplication.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    if (location.isFile()) {
      // Running from the executable JAR: serve /webapp inside the JAR
      resources.addPreResources(new JarResourceSet(resources, "/", location.getAbsolutePath(), "/" + WEBAPP_RESOURCE_DIR));
    } else {
      // Running from the IDE / exploded classes
      File dir = new File(location, WEBAPP_RESOURCE_DIR);
      if (!dir.isDirectory()) {
        dir = new File("src/main/webapp");
      }
      resources.addPreResources(new DirResourceSet(resources, "/", dir.getAbsolutePath(), "/"));
    }
  }

  private static String normalizeContextPath(String path) {
    if (path == null || path.isEmpty() || "/".equals(path)) {
      return "";
    }
    return path.startsWith("/") ? path : "/" + path;
  }

  private static String env(String name, String defaultValue) {
    String value = System.getenv(name);
    return value == null || value.isEmpty() ? defaultValue : value;
  }
}
