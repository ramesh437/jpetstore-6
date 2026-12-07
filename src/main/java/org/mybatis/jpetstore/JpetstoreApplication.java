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

import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;

/**
 * Entry point of the executable jar: starts an embedded Tomcat that serves the existing web content (web.xml, JSPs and
 * static pages) at the same context path and on the same port the WAR used.
 */
public final class JpetstoreApplication {

  /** The context path the application was served at when it was a WAR (the old final name). */
  private static final String CONTEXT_PATH = "/jpetstore";

  /** The port the application listened on, used when PORT is not set. */
  private static final int DEFAULT_PORT = 8080;

  /** The environment variable holding the listen port. */
  private static final String PORT_VARIABLE = "PORT";

  /** The web content directory of the project, used when the application is not run from a jar. */
  private static final String WEBAPP_DIRECTORY = "src/main/webapp";

  /** The folder inside the executable jar that holds the web content. */
  private static final String WEBAPP_JAR_PATH = "/webapp";

  private JpetstoreApplication() {
    // main class only
  }

  /**
   * Starts the embedded server.
   *
   * @param args
   *          the command line arguments
   *
   * @throws Exception
   *           if the server cannot be started
   */
  public static void main(String[] args) throws Exception {
    Tomcat tomcat = new Tomcat();
    tomcat.setPort(readPort());
    tomcat.getConnector();
    tomcat.getHost().setAutoDeploy(false);

    File location = new File(JpetstoreApplication.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    if (location.isFile()) {
      // Executable jar: the web content is packed in the jar under /webapp and served from there.
      File emptyBase = new File(tomcat.getServer().getCatalinaBase(), "webapps");
      if (!emptyBase.isDirectory() && !emptyBase.mkdirs()) {
        throw new IllegalStateException("Cannot create the Tomcat base folder " + emptyBase);
      }
      Context context = tomcat.addWebapp(CONTEXT_PATH, emptyBase.getAbsolutePath());
      WebResourceRoot resources = new StandardRoot(context);
      resources.addPreResources(new JarResourceSet(resources, "/", location.getAbsolutePath(), WEBAPP_JAR_PATH));
      context.setResources(resources);
    } else {
      // Started from the build output: serve the project's web content directory as it is.
      tomcat.addWebapp(CONTEXT_PATH, new File(WEBAPP_DIRECTORY).getAbsolutePath());
    }

    tomcat.start();
    tomcat.getServer().await();
  }

  private static int readPort() {
    String port = System.getenv(PORT_VARIABLE);
    if (port == null || port.trim().isEmpty()) {
      return DEFAULT_PORT;
    }
    try {
      return Integer.parseInt(port.trim());
    } catch (NumberFormatException e) {
      return DEFAULT_PORT;
    }
  }

}
