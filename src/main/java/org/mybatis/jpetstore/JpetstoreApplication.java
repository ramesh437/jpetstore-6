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

import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;

/**
 * Entry point of the self-contained executable JAR. Starts an embedded Tomcat that serves the web application
 * (web.xml, JSPs and static content are packaged under {@code /webapp} in the JAR).
 * <p>
 * Configuration (12-factor):
 * <ul>
 * <li>{@code PORT} - HTTP port (default 8080; Cloud Run / GKE / App Engine inject this)</li>
 * <li>{@code CONTEXT_PATH} - context path (default {@code /jpetstore}; use {@code /} for root)</li>
 * </ul>
 */
public final class JpetstoreApplication {

  private static final String WEBAPP_RESOURCE_DIR = "webapp";

  private JpetstoreApplication() {
  }

  /**
   * Main.
   *
   * @param args
   *          command line arguments (ignored)
   *
   * @throws Exception
   *           if the server cannot be started
   */
  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(getenv("PORT", "8080"));
    String contextPath = getenv("CONTEXT_PATH", "/jpetstore");
    if ("/".equals(contextPath)) {
      contextPath = "";
    }

    File baseDir = Files.createTempDirectory("jpetstore-tomcat").toFile();
    baseDir.deleteOnExit();
    File docBase = new File(baseDir, "docbase");
    if (!docBase.mkdirs()) {
      throw new IllegalStateException("Cannot create " + docBase);
    }

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.getAbsolutePath());
    tomcat.setPort(port);
    tomcat.getConnector();

    Context context = tomcat.addWebapp(contextPath, docBase.getAbsolutePath());
    context.setParentClassLoader(JpetstoreApplication.class.getClassLoader());

    WebResourceRoot resources = new StandardRoot(context);
    resources.addPreResources(createWebappResources(resources));
    context.setResources(resources);

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        tomcat.stop();
        tomcat.destroy();
      } catch (Exception e) {
        e.printStackTrace();
      }
    }));

    tomcat.start();
    tomcat.getServer().await();
  }

  private static org.apache.catalina.WebResourceSet createWebappResources(WebResourceRoot root)
      throws URISyntaxException {
    File location = new File(
        JpetstoreApplication.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    if (location.isDirectory()) {
      // Running from an IDE / target/classes
      File dir = new File(location, WEBAPP_RESOURCE_DIR);
      if (!dir.isDirectory()) {
        dir = new File("src/main/webapp");
      }
      return new DirResourceSet(root, "/", dir.getAbsolutePath(), "/");
    }
    return new JarResourceSet(root, "/", location.getAbsolutePath(), "/" + WEBAPP_RESOURCE_DIR);
  }

  private static String getenv(String name, String defaultValue) {
    String value = System.getenv(name);
    return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
  }
}
