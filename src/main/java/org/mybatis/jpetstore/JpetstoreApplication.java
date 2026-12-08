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
 * Starts the JPetStore web application on an embedded Tomcat, so it runs as an executable jar
 * ({@code java -jar jpetstore.jar}). The servlets, the Spring dispatcher, the filters, {@code WEB-INF/web.xml}, the JSPs
 * and the static pages are the ones of the existing web content directory, served at the same context path as before.
 */
public final class JpetstoreApplication {

  /** The context path the application was deployed at as a WAR. */
  private static final String CONTEXT_PATH = "/jpetstore";

  /** The port the application used to listen on (the default of the former servlet container). */
  private static final int DEFAULT_PORT = 8080;

  /** The environment variable that holds the listen port. */
  private static final String PORT_VARIABLE = "PORT";

  /** The existing web content directory, used when running from the build output. */
  private static final String WEBAPP_DIRECTORY = "src/main/webapp";

  /** The folder of the jar that holds a copy of the web content directory. */
  private static final String WEBAPP_JAR_FOLDER = "/webapp";

  private JpetstoreApplication() {
    // main class only
  }

  /**
   * Main.
   *
   * @param args
   *          the arguments
   *
   * @throws Exception
   *           when the server cannot be started
   */
  public static void main(String[] args) throws Exception {
    Tomcat tomcat = createServer(readPort());
    tomcat.start();
    Runtime.getRuntime().addShutdownHook(new Thread(() -> stop(tomcat)));
    tomcat.getServer().await();
  }

  private static int readPort() {
    String port = System.getenv(PORT_VARIABLE);
    return port == null || port.trim().isEmpty() ? DEFAULT_PORT : Integer.parseInt(port.trim());
  }

  private static Tomcat createServer(int port) throws Exception {
    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());
    tomcat.setPort(port);
    tomcat.getConnector();

    Path codeSource = findCodeSource();
    Path webappDirectory = Path.of(WEBAPP_DIRECTORY);
    boolean fromJar = Files.isRegularFile(codeSource);

    String docBase = fromJar || !Files.isDirectory(webappDirectory) ? baseDir.toString()
        : webappDirectory.toAbsolutePath().toString();
    Context context = tomcat.addWebapp(CONTEXT_PATH, docBase);

    WebResourceRoot resources = new StandardRoot(context);
    if (fromJar) {
      resources.addPreResources(new JarResourceSet(resources, "/WEB-INF/classes", codeSource.toString(), "/"));
      resources.addPreResources(new JarResourceSet(resources, "/", codeSource.toString(), WEBAPP_JAR_FOLDER));
    } else {
      resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes", codeSource.toString(), "/"));
    }
    context.setResources(resources);
    return tomcat;
  }

  private static Path findCodeSource() throws URISyntaxException {
    return Path.of(JpetstoreApplication.class.getProtectionDomain().getCodeSource().getLocation().toURI());
  }

  private static void stop(Tomcat tomcat) {
    try {
      tomcat.stop();
      tomcat.destroy();
    } catch (LifecycleException e) {
      // the JVM is going down anyway
    }
  }
}
