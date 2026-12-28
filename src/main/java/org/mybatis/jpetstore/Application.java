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
import java.nio.file.Paths;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.mybatis.jpetstore.web.configuration.StaxFactoryInitializationListener;

/**
 * Starts the JPetStore web application on an embedded Tomcat (executable jar). The servlet configuration stays in
 * {@code WEB-INF/web.xml} and the web content stays in {@code src/main/webapp}.
 * <p>
 * Settings (environment): {@code PORT} (default 8080) and {@code CONTEXT_PATH} (default /jpetstore).
 */
public final class Application {

  /** The default listen port. */
  private static final int DEFAULT_PORT = 8080;
  /** The default context path (the one the war had). */
  private static final String DEFAULT_CONTEXT_PATH = "/jpetstore";
  /** The folder of the web content inside the executable jar. */
  private static final String JAR_WEBAPP_DIR = "/webapp";
  /** The folder of the web content in the project, used when running from the compiled classes. */
  private static final String PROJECT_WEBAPP_DIR = "src/main/webapp";

  private Application() {
    // main class
  }

  /**
   * Main.
   *
   * @param args
   *          the args
   *
   * @throws Exception
   *           if the server cannot be started
   */
  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(System.getenv().getOrDefault("PORT", String.valueOf(DEFAULT_PORT)));
    String contextPath = System.getenv().getOrDefault("CONTEXT_PATH", DEFAULT_CONTEXT_PATH);
    if ("/".equals(contextPath)) {
      contextPath = "";
    }

    Tomcat tomcat = new Tomcat();
    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    tomcat.setBaseDir(baseDir.toString());
    tomcat.setPort(port);
    tomcat.getConnector();

    Context context = addWebapp(tomcat, baseDir, contextPath);
    context.setParentClassLoader(Application.class.getClassLoader());
    context.addApplicationListener(StaxFactoryInitializationListener.class.getName());

    // Graceful termination on SIGTERM (ECS / EKS): stop accepting requests and let Tomcat finish the open ones.
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        tomcat.stop();
        tomcat.destroy();
      } catch (LifecycleException e) {
        System.err.println("Error while stopping the server: " + e.getMessage());
      }
    }, "jpetstore-shutdown"));

    tomcat.start();
    tomcat.getServer().await();
  }

  private static Context addWebapp(Tomcat tomcat, Path baseDir, String contextPath)
      throws URISyntaxException, java.io.IOException {
    Path location = Paths.get(Application.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    if (Files.isRegularFile(location)) {
      // Running from the executable jar: the web content is packaged under /webapp.
      Path emptyDocBase = Files.createDirectory(baseDir.resolve("webapp"));
      Context context = tomcat.addWebapp(contextPath, emptyDocBase.toString());
      WebResourceRoot resources = new StandardRoot(context);
      resources.addPreResources(new JarResourceSet(resources, "/", location.toString(), JAR_WEBAPP_DIR));
      context.setResources(resources);
      return context;
    }
    // Running from the compiled classes in the project folder.
    return tomcat.addWebapp(contextPath, Paths.get(PROJECT_WEBAPP_DIR).toAbsolutePath().toString());
  }
}
