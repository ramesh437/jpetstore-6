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
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;

/**
 * Entry point that runs JPetStore as a self-contained executable JAR with an embedded Tomcat (Cloud Run / GKE friendly).
 * <p>
 * Configuration is read from environment variables (12-factor):
 * <ul>
 * <li>{@code PORT} - HTTP listen port (default {@code 8080}; Cloud Run injects this variable)</li>
 * <li>{@code CONTEXT_PATH} - servlet context path (default empty, i.e. the root context)</li>
 * </ul>
 */
public final class JpetstoreApplication {

  private static final String WEBAPP_RESOURCE = "webapp";

  private final Tomcat tomcat = new Tomcat();

  /**
   * Create a server instance.
   *
   * @param port
   *          HTTP port
   * @param contextPath
   *          context path ("" for root)
   *
   * @throws IOException
   *           if the web application resources cannot be prepared
   */
  public JpetstoreApplication(int port, String contextPath) throws IOException {
    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    tomcat.setBaseDir(baseDir.toString());
    tomcat.setPort(port);
    tomcat.getConnector();
    tomcat.getHost().setAutoDeploy(false);

    String docBase = resolveDocBase(baseDir);
    Context context = tomcat.addWebapp(contextPath, docBase);
    context.setParentClassLoader(JpetstoreApplication.class.getClassLoader());
  }

  /**
   * Start the server.
   *
   * @throws LifecycleException
   *           if Tomcat fails to start
   */
  public void start() throws LifecycleException {
    tomcat.start();
  }

  /**
   * Stop the server.
   *
   * @throws LifecycleException
   *           if Tomcat fails to stop
   */
  public void stop() throws LifecycleException {
    tomcat.stop();
    tomcat.destroy();
  }

  /**
   * Block the current thread while the server is running.
   */
  public void await() {
    tomcat.getServer().await();
  }

  /**
   * Application main method.
   *
   * @param args
   *          not used
   *
   * @throws Exception
   *           if the server cannot be started
   */
  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(env("PORT", "8080"));
    String contextPath = env("CONTEXT_PATH", "");
    if (!contextPath.isEmpty() && !contextPath.startsWith("/")) {
      contextPath = "/" + contextPath;
    }
    JpetstoreApplication server = new JpetstoreApplication(port, contextPath);
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        server.stop();
      } catch (LifecycleException e) {
        // ignore errors on shutdown
      }
    }));
    server.start();
    server.await();
  }

  private static String env(String name, String defaultValue) {
    String value = System.getenv(name);
    return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
  }

  private static String resolveDocBase(Path baseDir) throws IOException {
    URL marker = JpetstoreApplication.class.getClassLoader().getResource(WEBAPP_RESOURCE + "/WEB-INF/web.xml");
    if (marker == null) {
      throw new IOException("Web application resources not found on the classpath: " + WEBAPP_RESOURCE);
    }
    if ("file".equals(marker.getProtocol())) {
      try {
        // .../webapp/WEB-INF/web.xml -> .../webapp
        return new File(marker.toURI()).getParentFile().getParentFile().getAbsolutePath();
      } catch (URISyntaxException e) {
        throw new IOException(e);
      }
    }
    // Running from an executable JAR: extract the web application to a temporary directory.
    Path target = Files.createDirectories(baseDir.resolve("webapp"));
    JarURLConnection connection = (JarURLConnection) marker.openConnection();
    try (JarFile jar = connection.getJarFile()) {
      String prefix = WEBAPP_RESOURCE + "/";
      Enumeration<JarEntry> entries = jar.entries();
      while (entries.hasMoreElements()) {
        JarEntry entry = entries.nextElement();
        if (!entry.getName().startsWith(prefix) || entry.getName().length() == prefix.length()) {
          continue;
        }
        Path out = target.resolve(entry.getName().substring(prefix.length())).normalize();
        if (!out.startsWith(target)) {
          continue;
        }
        if (entry.isDirectory()) {
          Files.createDirectories(out);
        } else {
          Files.createDirectories(out.getParent());
          try (InputStream in = jar.getInputStream(entry)) {
            Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
          }
        }
      }
    }
    return target.toString();
  }
}
