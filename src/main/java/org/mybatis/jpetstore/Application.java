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
 * Executable entry point that runs JPetStore on an embedded Tomcat, so the application is packaged as a self-contained
 * JAR ({@code java -jar jpetstore.jar}) instead of a WAR deployed to an external application server.
 * <p>
 * Configuration is read from environment variables (12-factor):
 * <ul>
 * <li>PORT (or SERVER_PORT) (default: 8080) - HTTP listen port</li>
 * <li>CONTEXT_PATH (default: /jpetstore) - servlet context path; use "/" to serve from the root</li>
 * </ul>
 */
public final class Application {

  private static final String WEB_RESOURCES_PATH = "/META-INF/resources";

  private Application() {
    // entry point only
  }

  /**
   * Starts the embedded server and blocks until it is stopped.
   *
   * @param args
   *          command line arguments (not used)
   *
   * @throws Exception
   *           if the server cannot be started
   */
  public static void main(String[] args) throws Exception {
    String portValue = env("PORT", env("SERVER_PORT", "8080"));
    Tomcat tomcat = start(Integer.parseInt(portValue), env("CONTEXT_PATH", "/jpetstore"));
    // Graceful shutdown on SIGTERM (e.g. when ECS/EKS stops the task)
    Runtime.getRuntime().addShutdownHook(new Thread(() -> stop(tomcat), "tomcat-shutdown"));
    tomcat.getServer().await();
  }

  /**
   * Starts an embedded Tomcat serving the JPetStore web application.
   *
   * @param port
   *          the HTTP port
   * @param contextPath
   *          the context path
   *
   * @return the started Tomcat instance
   *
   * @throws Exception
   *           if the server cannot be started
   */
  public static Tomcat start(int port, String contextPath) throws Exception {
    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    baseDir.toFile().deleteOnExit();
    Path docBase = Files.createDirectories(baseDir.resolve("webapp"));

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());
    tomcat.setPort(port);
    tomcat.getConnector();

    Context context = tomcat.addWebapp(normalizeContextPath(contextPath), docBase.toString());
    context.setParentClassLoader(Application.class.getClassLoader());

    WebResourceRoot resources = new StandardRoot(context);
    File source = codeSource();
    if (source.isDirectory()) {
      resources.addPreResources(
          new DirResourceSet(resources, "/", new File(source, WEB_RESOURCES_PATH).getAbsolutePath(), "/"));
    } else {
      resources.addPreResources(new JarResourceSet(resources, "/", source.getAbsolutePath(), WEB_RESOURCES_PATH));
    }
    context.setResources(resources);

    tomcat.start();
    return tomcat;
  }

  /**
   * Stops and destroys the given Tomcat instance.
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

  private static File codeSource() throws URISyntaxException {
    return new File(Application.class.getProtectionDomain().getCodeSource().getLocation().toURI());
  }

  private static String normalizeContextPath(String contextPath) {
    if (contextPath == null || contextPath.trim().isEmpty() || "/".equals(contextPath.trim())) {
      return "";
    }
    String path = contextPath.trim();
    return path.startsWith("/") ? path : "/" + path;
  }

  private static String env(String name, String defaultValue) {
    String value = System.getenv(name);
    return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
  }
}
