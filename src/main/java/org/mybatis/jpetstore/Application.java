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
 * executable JAR ({@code java -jar jpetstore.jar}) instead of a WAR that needs an external application server.
 *
 * <p>
 * Configuration (12-factor, environment variables or system properties): {@code PORT} or {@code SERVER_PORT} (HTTP
 * port, default 8080) and {@code CONTEXT_PATH} (default {@code /jpetstore}; use an empty value or {@code /} for the
 * root context).
 * </p>
 */
public final class Application {

  private static final String DEFAULT_PORT = "8080";
  private static final String DEFAULT_CONTEXT_PATH = "/jpetstore";
  private static final String WEBAPP_RESOURCE_PATH = "/META-INF/resources";

  private Application() {
  }

  /**
   * Starts the embedded server and blocks until it is stopped.
   *
   * @param args
   *          the command line arguments (not used)
   *
   * @throws Exception
   *           if the server fails to start
   */
  public static void main(String[] args) throws Exception {
    Tomcat tomcat = start();
    Runtime.getRuntime().addShutdownHook(new Thread(() -> stop(tomcat), "jpetstore-shutdown"));
    tomcat.getServer().await();
  }

  /**
   * Starts the embedded Tomcat without blocking.
   *
   * @return the started Tomcat instance
   *
   * @throws IOException
   *           if the work directories cannot be created
   * @throws LifecycleException
   *           if Tomcat fails to start
   * @throws URISyntaxException
   *           if the application location cannot be resolved
   */
  public static Tomcat start() throws IOException, LifecycleException, URISyntaxException {
    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    Path docBase = Files.createDirectories(baseDir.resolve("webapp"));

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());
    tomcat.setPort(Integer.parseInt(setting("PORT", "SERVER_PORT", DEFAULT_PORT)));
    tomcat.getConnector();

    String contextPath = normalizeContextPath(System.getProperty("CONTEXT_PATH", System.getenv("CONTEXT_PATH")));
    Context context = tomcat.addWebapp(contextPath, docBase.toString());
    context.setParentClassLoader(Application.class.getClassLoader());

    // Serve WEB-INF/web.xml, JSPs and static files from the application's own classpath (META-INF/resources).
    WebResourceRoot resources = new StandardRoot(context);
    File location = new File(Application.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    if (location.isFile()) {
      resources.addPreResources(new JarResourceSet(resources, "/", location.getAbsolutePath(), WEBAPP_RESOURCE_PATH));
    } else {
      File classesWebapp = new File(location, WEBAPP_RESOURCE_PATH);
      File webapp = classesWebapp.isDirectory() ? classesWebapp : new File("src/main/webapp");
      resources.addPreResources(new DirResourceSet(resources, "/", webapp.getAbsolutePath(), "/"));
    }
    context.setResources(resources);

    tomcat.start();
    return tomcat;
  }

  /**
   * Stops and destroys the embedded Tomcat.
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

  private static String setting(String primary, String secondary, String defaultValue) {
    for (String name : new String[] { primary, secondary }) {
      String value = System.getProperty(name, System.getenv(name));
      if (value != null && !value.trim().isEmpty()) {
        return value.trim();
      }
    }
    return defaultValue;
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
}
