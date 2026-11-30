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
import java.security.CodeSource;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.mybatis.jpetstore.web.configuration.StaxFactoryInitializationListener;

/**
 * Entry point of the self-contained (executable JAR) JPetStore application.
 * <p>
 * Starts an embedded Tomcat that serves the web application packaged inside this JAR (under {@code /webapp}) so no
 * external application server / WAR deployment is required. Suitable for GKE, Cloud Run and App Engine flexible.
 * </p>
 * <ul>
 * <li>{@code PORT} - HTTP port to listen on (default {@code 8080}; Cloud Run injects this variable)</li>
 * <li>{@code CONTEXT_PATH} - context path of the application (default: root, i.e. empty)</li>
 * </ul>
 */
public final class EmbeddedServer {

  private static final String WEBAPP_IN_JAR = "/webapp";
  private static final String WEBAPP_IN_SOURCE_TREE = "src/main/webapp";

  private EmbeddedServer() {
    // main class only
  }

  private static String env(String name, String defaultValue) {
    String value = System.getenv(name);
    return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
  }

  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(env("PORT", "8080"));
    String contextPath = env("CONTEXT_PATH", "");
    if (!contextPath.isEmpty() && !contextPath.startsWith("/")) {
      contextPath = "/" + contextPath;
    }
    if ("/".equals(contextPath)) {
      contextPath = "";
    }

    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    baseDir.toFile().deleteOnExit();

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());
    Connector connector = new Connector();
    connector.setPort(port);
    tomcat.setConnector(connector);
    tomcat.getHost().setAutoDeploy(false);

    Path docBase = Files.createDirectories(baseDir.resolve("docBase"));
    StandardContext context = (StandardContext) tomcat.addWebapp(contextPath, docBase.toString());
    context.setParentClassLoader(EmbeddedServer.class.getClassLoader());
    context.addApplicationListener(StaxFactoryInitializationListener.class.getName());

    WebResourceRoot resources = new StandardRoot(context);
    addWebappResources(resources, context);
    context.setResources(resources);

    final Tomcat server = tomcat;
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        server.stop();
        server.destroy();
      } catch (LifecycleException e) {
        // ignore on shutdown
      }
    }, "tomcat-shutdown"));

    tomcat.start();
    tomcat.getServer().await();
  }

  private static void addWebappResources(WebResourceRoot resources, Context context) throws URISyntaxException {
    CodeSource codeSource = EmbeddedServer.class.getProtectionDomain().getCodeSource();
    File location = codeSource == null ? null : new File(codeSource.getLocation().toURI());
    if (location != null && location.isFile()) {
      // Running from the executable JAR: web resources live under /webapp inside the archive.
      resources.addPreResources(new JarResourceSet(resources, "/", location.getAbsolutePath(), WEBAPP_IN_JAR));
    } else {
      // Running from an IDE / exploded classes: use the source tree.
      File webapp = new File(WEBAPP_IN_SOURCE_TREE);
      resources.addPreResources(new DirResourceSet(resources, "/", webapp.getAbsolutePath(), "/"));
    }
  }
}
