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
 * Entry point of the executable jar: starts an embedded Tomcat that serves the same web application (web.xml, JSPs and
 * static pages) that used to be deployed as a WAR. The context path defaults to /jpetstore and the port to 8080, as
 * before; they can be set with the CONTEXT_PATH and PORT environment variables.
 */
public final class Application {

  /** The default context path (the former WAR name). */
  private static final String DEFAULT_CONTEXT_PATH = "/jpetstore";
  /** The default port. */
  private static final String DEFAULT_PORT = "8080";
  /** The web content directory of the project. */
  private static final String WEBAPP_DIR = "src/main/webapp";
  /** The folder inside the jar that holds a copy of the web content directory. */
  private static final String WEBAPP_IN_JAR = "/webapp";

  private Application() {
  }

  /**
   * Starts the embedded server.
   *
   * @param args
   *          the arguments (not used)
   *
   * @throws LifecycleException
   *           when the server cannot start
   * @throws URISyntaxException
   *           when the location of the jar cannot be read
   * @throws IOException
   *           when the working folder of the server cannot be created
   */
  public static void main(String[] args) throws LifecycleException, URISyntaxException, IOException {
    int port = Integer.parseInt(System.getenv().getOrDefault("PORT", DEFAULT_PORT));
    String contextPath = System.getenv().getOrDefault("CONTEXT_PATH", DEFAULT_CONTEXT_PATH);
    Path codeSource = Path.of(Application.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    Path baseDir = Path.of(System.getProperty("java.io.tmpdir"), "jpetstore-tomcat-" + port);

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toAbsolutePath().toString());
    tomcat.setPort(port);
    tomcat.getConnector();

    Context context;
    if (Files.isRegularFile(codeSource)) {
      // Running from the executable jar: the web content is served from the copy packaged in the jar.
      Path docBase = Files.createDirectories(baseDir.resolve("webapp"));
      context = tomcat.addWebapp(contextPath, docBase.toAbsolutePath().toString());
      WebResourceRoot resources = new StandardRoot(context);
      resources.addPreResources(new JarResourceSet(resources, "/", codeSource.toAbsolutePath().toString(), WEBAPP_IN_JAR));
      context.setResources(resources);
    } else {
      // Running from the build output folder: serve the project's web content directory.
      context = tomcat.addWebapp(contextPath, Path.of(WEBAPP_DIR).toAbsolutePath().toString());
    }
    // @WebListener classes are not found by scanning when the classes are on the class path, so register it.
    context.addApplicationListener(StaxFactoryInitializationListener.class.getName());

    tomcat.start();
    tomcat.getServer().await();
  }

}
