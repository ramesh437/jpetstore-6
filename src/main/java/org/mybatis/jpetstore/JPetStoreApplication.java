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

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.mybatis.jpetstore.web.configuration.StaxFactoryInitializationListener;

/**
 * Entry point of the executable jar: starts an embedded Tomcat that serves the JPetStore web application (the same
 * web.xml, Spring MVC dispatcher servlet, JSPs and static pages that used to be deployed as a WAR).
 */
public final class JPetStoreApplication {

  /** The context path the WAR used to be deployed at. */
  private static final String CONTEXT_PATH = "/jpetstore";
  /** The default listen port, overridable with the PORT environment variable. */
  private static final String DEFAULT_PORT = "8080";
  /** The web content directory of the project, used when the application is not started from the jar. */
  private static final String WEBAPP_DIR = "src/main/webapp";
  /** The location of the web content inside the executable jar. */
  private static final String WEBAPP_IN_JAR = "/META-INF/resources";

  private JPetStoreApplication() {
    // main class only
  }

  /**
   * Starts the embedded server and waits until it is stopped.
   *
   * @param args
   *          the command line arguments (not used)
   *
   * @throws Exception
   *           if the server cannot be started
   */
  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(System.getenv().getOrDefault("PORT", DEFAULT_PORT));

    Path baseDir = Path.of(System.getProperty("java.io.tmpdir"), "jpetstore-tomcat-" + port);
    Files.createDirectories(baseDir);

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());
    tomcat.setPort(port);
    tomcat.getConnector();

    Context context = addWebapp(tomcat, baseDir);
    // Tomcat does not scan the classes of the jar for @WebListener, so register the existing listener explicitly
    context.addApplicationListener(StaxFactoryInitializationListener.class.getName());

    // SIGTERM from the orchestrator: stop accepting requests, let in-flight requests finish, release resources
    Runtime.getRuntime().addShutdownHook(new Thread(() -> stop(tomcat), "jpetstore-shutdown"));

    tomcat.start();
    tomcat.getServer().await();
  }

  private static Context addWebapp(Tomcat tomcat, Path baseDir) throws IOException, URISyntaxException {
    Path jar = Path.of(JPetStoreApplication.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    if (Files.isRegularFile(jar)) {
      // Started with java -jar: the web content is packaged under META-INF/resources of the jar
      Path docBase = baseDir.resolve("webapps").resolve("ROOT");
      Files.createDirectories(docBase);
      Context context = tomcat.addWebapp(CONTEXT_PATH, docBase.toString());
      WebResourceRoot resources = new StandardRoot(context);
      resources.addPreResources(new JarResourceSet(resources, "/", jar.toAbsolutePath().toString(), WEBAPP_IN_JAR));
      context.setResources(resources);
      return context;
    }
    // Started from the build output: serve the project's own web content directory
    return tomcat.addWebapp(CONTEXT_PATH, Path.of(WEBAPP_DIR).toAbsolutePath().toString());
  }

  private static void stop(Tomcat tomcat) {
    try {
      tomcat.stop();
      tomcat.destroy();
    } catch (LifecycleException e) {
      System.err.println("Error while stopping the embedded server: " + e.getMessage());
    }
  }

}
