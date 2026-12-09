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
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.mybatis.jpetstore.web.configuration.StaxFactoryInitializationListener;

/**
 * Starts the application on an embedded Tomcat, so that it runs as an executable jar ({@code java -jar jpetstore.jar})
 * without an external application server.
 * <p>
 * The web content is the project's own web content directory ({@code src/main/webapp}): the directory itself when the
 * classes run from a build folder, or the copy of it packed under {@code webapp/} in the executable jar. The web.xml,
 * the servlets, the JSPs and the static pages are served at the same URLs as in the war, under the context path
 * {@code /jpetstore} and on port 8080 unless {@code PORT} is set.
 */
public final class EmbeddedServer {

  /** The context path the war was deployed under. */
  private static final String CONTEXT_PATH = "/jpetstore";
  /** The port the application listened on. */
  private static final String DEFAULT_PORT = "8080";
  /** The project's web content directory. */
  private static final String WEBAPP_DIR = "src/main/webapp";
  /** The folder of the executable jar that holds the web content directory. */
  private static final String WEBAPP_IN_JAR = "/webapp";

  private EmbeddedServer() {
    // main class only
  }

  /**
   * Main.
   *
   * @param args
   *          the args
   *
   * @throws Exception
   *           the exception
   */
  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(System.getenv().getOrDefault("PORT", DEFAULT_PORT));

    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());
    tomcat.setPort(port);
    tomcat.getConnector();
    tomcat.getHost().setAutoDeploy(false);

    File codeSource = new File(EmbeddedServer.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    Context context;
    if (codeSource.isFile()) {
      // executable jar: serve the web content directory packed in the jar
      File docBase = Files.createTempDirectory(baseDir, "webapp").toFile();
      context = tomcat.addWebapp(CONTEXT_PATH, docBase.getAbsolutePath());
      WebResourceRoot resources = new StandardRoot(context);
      resources.addPreResources(new JarResourceSet(resources, "/", codeSource.getAbsolutePath(), WEBAPP_IN_JAR));
      context.setResources(resources);
    } else {
      // classes run from a build folder: serve the project's web content directory
      context = tomcat.addWebapp(CONTEXT_PATH, new File(WEBAPP_DIR).getAbsolutePath());
    }
    // the @WebListener of the application is not found by Tomcat's scan when the classes are not in WEB-INF/classes
    context.addApplicationListener(StaxFactoryInitializationListener.class.getName());

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        tomcat.stop();
        tomcat.destroy();
      } catch (Exception e) {
        // shutting down anyway
      }
    }));

    tomcat.start();
    tomcat.getServer().await();
  }

}
