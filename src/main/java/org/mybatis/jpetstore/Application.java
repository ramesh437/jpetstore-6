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
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.mybatis.jpetstore.web.configuration.StaxFactoryInitializationListener;

/**
 * Starts JPetStore on an embedded Tomcat, so the application runs as an executable jar.
 * <p>
 * The web content (web.xml, JSPs, static pages) is the project's own {@code src/main/webapp} directory, which is packed
 * into the jar under {@code webapp/}. The port is read from {@code PORT} (default 8080) and the context path from
 * {@code CONTEXT_PATH} (default {@code /jpetstore}), as the war had when it was deployed.
 */
public final class Application {

  /** The default port. */
  private static final int DEFAULT_PORT = 8080;

  /** The default context path, the name the war was deployed under. */
  private static final String DEFAULT_CONTEXT_PATH = "/jpetstore";

  /** The web content directory of the project. */
  private static final String WEB_CONTENT_DIRECTORY = "src/main/webapp";

  /** The place of the web content inside the jar. */
  private static final String WEB_CONTENT_IN_JAR = "/webapp";

  private Application() {
    // main class only
  }

  /**
   * Starts the embedded Tomcat.
   *
   * @param args
   *          the command line arguments
   *
   * @throws Exception
   *           when the server cannot be started
   */
  public static void main(String[] args) throws Exception {
    Tomcat tomcat = new Tomcat();
    tomcat.setPort(Integer.parseInt(System.getenv().getOrDefault("PORT", String.valueOf(DEFAULT_PORT))));
    tomcat.getConnector();

    String contextPath = System.getenv().getOrDefault("CONTEXT_PATH", DEFAULT_CONTEXT_PATH);
    Path codeSource = codeSource();
    Context context;
    if (Files.isRegularFile(codeSource)) {
      // running from the executable jar: the web content is inside it
      Path docBase = Files.createTempDirectory("jpetstore-docbase");
      docBase.toFile().deleteOnExit();
      context = tomcat.addWebapp(contextPath, docBase.toAbsolutePath().toString());
      WebResourceRoot resources = new StandardRoot(context);
      resources.addPreResources(new JarResourceSet(resources, "/", codeSource.toString(), WEB_CONTENT_IN_JAR));
      context.setResources(resources);
    } else {
      // running from the build output: serve the project's web content directory
      context = tomcat.addWebapp(contextPath, Path.of(WEB_CONTENT_DIRECTORY).toAbsolutePath().toString());
    }
    // the listener was found by annotation scanning in a war, here it is registered by name
    context.addApplicationListener(StaxFactoryInitializationListener.class.getName());

    try {
      tomcat.start();
    } catch (LifecycleException e) {
      throw new IllegalStateException("Cannot start the embedded Tomcat", e);
    }
    tomcat.getServer().await();
  }

  private static Path codeSource() throws URISyntaxException {
    return Path.of(Application.class.getProtectionDomain().getCodeSource().getLocation().toURI());
  }
}
