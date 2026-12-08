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

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.mybatis.jpetstore.web.configuration.StaxFactoryInitializationListener;

/**
 * Starts JPetStore on an embedded Tomcat, so the application runs as an executable jar
 * (<code>java -jar jpetstore.jar</code>) instead of a WAR deployed to an external server.
 * <p>
 * The web application is the same as before: <code>WEB-INF/web.xml</code> (Spring's listener, the dispatcher servlet
 * and the session filter), the JSPs and the static pages are served at the same URLs, under the same context path
 * (<code>/jpetstore</code>). The port is read from <code>PORT</code> and is <code>8080</code> by default.
 * </p>
 */
public final class JpetstoreServer {

  /** The environment variable with the listen port. */
  private static final String PORT_ENV = "PORT";
  /** The default listen port. */
  private static final String DEFAULT_PORT = "8080";
  /** The context path the WAR was deployed under. */
  private static final String CONTEXT_PATH = "/jpetstore";
  /** The web content directory of the project. */
  private static final String SOURCE_WEB_CONTENT_DIR = "src/main/webapp";
  /** The web content directory inside the jar (copied from the web content directory of the project at build time). */
  private static final String PACKAGED_WEB_CONTENT_DIR = "webapp";

  private JpetstoreServer() {
    // main class only
  }

  /**
   * Main.
   *
   * @param args
   *          the args
   *
   * @throws LifecycleException
   *           if the server cannot be started
   * @throws URISyntaxException
   *           if the location of the application cannot be resolved
   */
  public static void main(String[] args) throws LifecycleException, URISyntaxException {
    int port = Integer.parseInt(System.getenv().getOrDefault(PORT_ENV, DEFAULT_PORT));

    File baseDir = new File(System.getProperty("java.io.tmpdir"), "jpetstore-tomcat-" + port);
    File docBase = new File(baseDir, "docbase");
    docBase.mkdirs();

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.getAbsolutePath());
    tomcat.setPort(port);
    tomcat.getConnector();

    File sourceWebContent = new File(SOURCE_WEB_CONTENT_DIR);
    File codeSource = new File(JpetstoreServer.class.getProtectionDomain().getCodeSource().getLocation().toURI());

    Context context;
    if (sourceWebContent.isDirectory()) {
      // started from the project folder: serve the web content directory itself
      context = tomcat.addWebapp(CONTEXT_PATH, sourceWebContent.getAbsolutePath());
    } else if (codeSource.isDirectory()) {
      context = tomcat.addWebapp(CONTEXT_PATH, new File(codeSource, PACKAGED_WEB_CONTENT_DIR).getAbsolutePath());
    } else {
      // started from the executable jar: serve the web content packaged in the jar
      context = tomcat.addWebapp(CONTEXT_PATH, docBase.getAbsolutePath());
      WebResourceRoot resources = new StandardRoot(context);
      resources.addPreResources(
          new JarResourceSet(resources, "/", codeSource.getAbsolutePath(), "/" + PACKAGED_WEB_CONTENT_DIR));
      context.setResources(resources);
    }
    // the listener of the application stays registered
    context.addApplicationListener(StaxFactoryInitializationListener.class.getName());

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        tomcat.stop();
        tomcat.destroy();
      } catch (LifecycleException e) {
        // the JVM is going down
      }
    }));

    tomcat.start();
    tomcat.getServer().await();
  }

}
