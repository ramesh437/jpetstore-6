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
 * Executable entry point that runs JPetStore on an embedded Tomcat, so the application is delivered as a
 * self-contained JAR (instead of a WAR deployed to an external application server).
 *
 * <p>
 * Runtime configuration (12-factor, environment variables):
 * <ul>
 * <li>{@code PORT} (or {@code SERVER_PORT}) - HTTP port, defaults to 8080 (Cloud Run / GKE inject {@code PORT})</li>
 * <li>{@code CONTEXT_PATH} - servlet context path, defaults to {@code /jpetstore}; use an empty value for root</li>
 * </ul>
 */
public final class Application {

  private static final String DEFAULT_PORT = "8080";
  private static final String DEFAULT_CONTEXT_PATH = "/jpetstore";
  private static final String WEBAPP_RESOURCE_PATH = "/META-INF/resources";

  private Application() {
  }

  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(firstNonBlank(System.getenv("PORT"), System.getenv("SERVER_PORT"), DEFAULT_PORT));
    String contextPath = normalizeContextPath(System.getenv("CONTEXT_PATH"));

    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    Path docBase = Files.createDirectories(baseDir.resolve("webapp"));

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());
    tomcat.setPort(port);
    tomcat.getConnector();

    Context context = tomcat.addWebapp(contextPath, docBase.toString());
    context.setParentClassLoader(Application.class.getClassLoader());

    WebResourceRoot resources = new StandardRoot(context);
    addWebappResources(resources);
    context.setResources(resources);

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        tomcat.stop();
        tomcat.destroy();
      } catch (LifecycleException e) {
        e.printStackTrace();
      }
    }));

    tomcat.start();
    tomcat.getServer().await();
  }

  private static void addWebappResources(WebResourceRoot resources) throws URISyntaxException {
    File location = new File(Application.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    if (location.isFile()) {
      // running from the executable jar: the webapp is packaged under META-INF/resources
      resources.addPreResources(
          new JarResourceSet(resources, "/", location.getAbsolutePath(), WEBAPP_RESOURCE_PATH));
    } else {
      // running from target/classes (IDE / mvn exec): use the copied webapp or the source tree
      File copied = new File(location, WEBAPP_RESOURCE_PATH);
      File webapp = copied.isDirectory() ? copied : new File("src/main/webapp");
      resources.addPreResources(new DirResourceSet(resources, "/", webapp.getAbsolutePath(), "/"));
    }
  }

  private static String normalizeContextPath(String value) {
    if (value == null) {
      return DEFAULT_CONTEXT_PATH;
    }
    String path = value.trim();
    if (path.isEmpty() || "/".equals(path)) {
      return "";
    }
    return path.startsWith("/") ? path : "/" + path;
  }

  private static String firstNonBlank(String... values) {
    for (String value : values) {
      if (value != null && !value.trim().isEmpty()) {
        return value.trim();
      }
    }
    return null;
  }
}
