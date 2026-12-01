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
import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;

/**
 * Entry point of the self-contained executable JAR. Starts an embedded Tomcat that serves the JPetStore web
 * application (web.xml, Spring MVC and JSPs bundled in the JAR) so it can run in containers (Amazon ECS, EKS, Fargate)
 * without an external application server.
 * <p>
 * Configuration (12-factor, environment variables):
 * <ul>
 * <li>PORT (or SERVER_PORT) - HTTP listen port (default: 8080)</li>
 * <li>CONTEXT_PATH - web application context path (default: /jpetstore, use "/" for root)</li>
 * </ul>
 */
public final class JpetstoreApplication {

  private static final String WEB_XML_RESOURCE = "webapp/WEB-INF/web.xml";
  private static final String WEBAPP_PATH_IN_JAR = "/webapp";

  private JpetstoreApplication() {
  }

  /**
   * Application entry point.
   *
   * @param args
   *          command line arguments (ignored)
   *
   * @throws Exception
   *           if the server cannot be started
   */
  public static void main(String[] args) throws Exception {
    Tomcat tomcat = start();
    Runtime.getRuntime().addShutdownHook(new Thread(() -> stop(tomcat), "jpetstore-shutdown"));
    tomcat.getServer().await();
  }

  /**
   * Starts the embedded Tomcat using environment based configuration.
   *
   * @return the started Tomcat instance
   *
   * @throws Exception
   *           if the server cannot be started
   */
  public static Tomcat start() throws Exception {
    int port = Integer.parseInt(env("PORT", env("SERVER_PORT", "8080")));
    String contextPath = normalizeContextPath(env("CONTEXT_PATH", "/jpetstore"));

    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());
    tomcat.setPort(port);
    tomcat.getConnector();
    tomcat.getHost().setAutoDeploy(false);

    URL webXml = JpetstoreApplication.class.getClassLoader().getResource(WEB_XML_RESOURCE);
    if (webXml == null) {
      throw new IllegalStateException("Web application content not found on classpath: " + WEB_XML_RESOURCE);
    }

    Context context;
    if ("jar".equals(webXml.getProtocol())) {
      // Running from the executable JAR: serve the bundled webapp directly from the archive.
      Path docBase = Files.createDirectory(baseDir.resolve("docbase"));
      context = tomcat.addWebapp(tomcat.getHost(), contextPath, docBase.toString());
      File jarFile = toFile(((JarURLConnection) webXml.openConnection()).getJarFileURL());
      WebResourceRoot resources = new StandardRoot(context);
      resources.addPreResources(new JarResourceSet(resources, "/", jarFile.getAbsolutePath(), WEBAPP_PATH_IN_JAR));
      context.setResources(resources);
    } else {
      // Running from an exploded classes directory (IDE / tests).
      File webXmlFile = toFile(webXml);
      File docBase = webXmlFile.getParentFile().getParentFile();
      context = tomcat.addWebapp(tomcat.getHost(), contextPath, docBase.getAbsolutePath());
    }
    context.setParentClassLoader(JpetstoreApplication.class.getClassLoader());

    tomcat.start();
    return tomcat;
  }

  /**
   * Stops the given Tomcat instance.
   *
   * @param tomcat
   *          the instance to stop
   */
  public static void stop(Tomcat tomcat) {
    try {
      tomcat.stop();
      tomcat.destroy();
    } catch (LifecycleException e) {
      throw new IllegalStateException("Failed to stop embedded Tomcat", e);
    }
  }

  private static File toFile(URL url) throws IOException {
    try {
      return new File(url.toURI());
    } catch (URISyntaxException e) {
      throw new IOException(e);
    }
  }

  private static String normalizeContextPath(String path) {
    String p = path.trim();
    if ("/".equals(p) || p.isEmpty()) {
      return "";
    }
    return p.startsWith("/") ? p : "/" + p;
  }

  private static String env(String name, String defaultValue) {
    String value = System.getenv(name);
    return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
  }
}
