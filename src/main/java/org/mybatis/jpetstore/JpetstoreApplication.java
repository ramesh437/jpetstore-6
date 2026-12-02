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
import org.mybatis.jpetstore.web.configuration.StaxFactoryInitializationListener;

/**
 * Executable entry point that runs JPetStore on an embedded Tomcat, so the application is packaged as a self-contained
 * JAR instead of a WAR that needs an external application server.
 * <p>
 * Runtime configuration (12-factor) is read from environment variables:
 * <ul>
 * <li>{@code PORT} (or {@code SERVER_PORT}) - HTTP port, default {@code 8080}</li>
 * <li>{@code CONTEXT_PATH} - servlet context path, default {@code /jpetstore}</li>
 * </ul>
 */
public final class JpetstoreApplication {

  private static final String DEFAULT_PORT = "8080";
  private static final String DEFAULT_CONTEXT_PATH = "/jpetstore";
  private static final String WEB_RESOURCES_IN_JAR = "/META-INF/resources";
  private static final String WEBAPP_SOURCE_DIR = "src/main/webapp";

  private JpetstoreApplication() {
  }

  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(env("PORT", env("SERVER_PORT", DEFAULT_PORT)));
    String contextPath = normalizeContextPath(env("CONTEXT_PATH", DEFAULT_CONTEXT_PATH));

    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    Path docBase = Files.createDirectories(baseDir.resolve("webapp"));

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());
    tomcat.setPort(port);
    tomcat.getConnector();
    tomcat.getHost().setAutoDeploy(false);

    Context context = tomcat.addWebapp(contextPath, docBase.toFile().getAbsolutePath());
    context.setParentClassLoader(JpetstoreApplication.class.getClassLoader());
    // @WebListener classes are not auto-discovered when running from the classpath, register explicitly.
    context.addApplicationListener(StaxFactoryInitializationListener.class.getName());

    WebResourceRoot resources = new StandardRoot(context);
    File source = locateCodeSource();
    if (source.isFile()) {
      resources.addPreResources(new JarResourceSet(resources, "/", source.getAbsolutePath(), WEB_RESOURCES_IN_JAR));
    } else {
      File webapp = new File(WEBAPP_SOURCE_DIR);
      if (webapp.isDirectory()) {
        resources.addPreResources(new DirResourceSet(resources, "/", webapp.getAbsolutePath(), "/"));
      }
    }
    context.setResources(resources);

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        tomcat.stop();
        tomcat.destroy();
      } catch (Exception e) {
        // best effort on shutdown
      }
    }, "jpetstore-shutdown"));

    tomcat.start();
    tomcat.getServer().await();
  }

  private static File locateCodeSource() throws URISyntaxException {
    return new File(JpetstoreApplication.class.getProtectionDomain().getCodeSource().getLocation().toURI());
  }

  private static String env(String name, String defaultValue) {
    String value = System.getenv(name);
    return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
  }

  private static String normalizeContextPath(String path) {
    if ("/".equals(path) || path.isEmpty()) {
      return "";
    }
    return path.startsWith("/") ? path : "/" + path;
  }
}
