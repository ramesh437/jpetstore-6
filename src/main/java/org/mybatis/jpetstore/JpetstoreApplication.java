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
import java.security.CodeSource;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.mybatis.jpetstore.web.configuration.StaxFactoryInitializationListener;

/**
 * Executable entry point that runs JPetStore on an embedded Tomcat, so the application is delivered as a single
 * self-contained JAR (suitable for GKE, Cloud Run and App Engine flexible).
 * <p>
 * Runtime configuration (12-factor) is read from environment variables or system properties:
 * <ul>
 * <li>PORT (default: 8080) - HTTP port (injected by Cloud Run / App Engine)</li>
 * <li>CONTEXT_PATH (default: empty / root) - servlet context path</li>
 * </ul>
 */
public final class JpetstoreApplication {

  private static final String WEBAPP_JAR_PATH = "/webapp";
  private static final String DEV_WEBAPP_DIR = "src/main/webapp";

  private JpetstoreApplication() {
  }

  /**
   * Starts the embedded server and blocks until it is stopped.
   *
   * @param args
   *          the command line arguments (not used)
   *
   * @throws Exception
   *           if the server cannot be started
   */
  public static void main(String[] args) throws Exception {
    Tomcat tomcat = start(Integer.parseInt(setting("PORT", "8080")), setting("CONTEXT_PATH", ""));
    tomcat.getServer().await();
  }

  /**
   * Creates and starts an embedded Tomcat running the application.
   *
   * @param port
   *          the HTTP port
   * @param contextPath
   *          the context path ("" for root)
   *
   * @return the started Tomcat instance
   *
   * @throws IOException
   *           if the temporary work directory cannot be created
   * @throws LifecycleException
   *           if Tomcat fails to start
   * @throws URISyntaxException
   *           if the application location cannot be resolved
   */
  public static Tomcat start(int port, String contextPath) throws IOException, LifecycleException, URISyntaxException {
    File baseDir = Files.createTempDirectory("jpetstore-tomcat").toFile();
    baseDir.deleteOnExit();

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.getAbsolutePath());
    Connector connector = new Connector();
    connector.setPort(port);
    tomcat.setConnector(connector);
    tomcat.getHost().setAppBase(baseDir.getAbsolutePath());

    File docBase = new File(baseDir, "webapp");
    if (!docBase.mkdirs() && !docBase.isDirectory()) {
      throw new IOException("Unable to create " + docBase);
    }

    Context context = tomcat.addWebapp(contextPath, docBase.getAbsolutePath());
    context.setParentClassLoader(JpetstoreApplication.class.getClassLoader());
    context.addApplicationListener(StaxFactoryInitializationListener.class.getName());

    WebResourceRoot resources = new StandardRoot(context);
    CodeSource codeSource = JpetstoreApplication.class.getProtectionDomain().getCodeSource();
    File location = new File(codeSource.getLocation().toURI());
    if (location.isFile()) {
      // Running from the executable JAR: web resources are bundled under /webapp
      resources.addPostResources(new JarResourceSet(resources, "/", location.getAbsolutePath(), WEBAPP_JAR_PATH));
    } else {
      // Running from an IDE / target/classes: use the web resources from the source tree
      File webapp = new File(location.getParentFile().getParentFile(), DEV_WEBAPP_DIR);
      if (!webapp.isDirectory()) {
        webapp = new File(DEV_WEBAPP_DIR);
      }
      resources.addPostResources(new DirResourceSet(resources, "/", webapp.getAbsolutePath(), "/"));
    }
    context.setResources(resources);

    tomcat.start();
    return tomcat;
  }

  private static String setting(String name, String defaultValue) {
    String value = System.getenv(name);
    if (value == null || value.isEmpty()) {
      value = System.getProperty(name);
    }
    return value == null || value.isEmpty() ? defaultValue : value;
  }
}
