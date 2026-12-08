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
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.mybatis.jpetstore.web.configuration.StaxFactoryInitializationListener;

/**
 * Starts the JPetStore web application on an embedded Tomcat, so that it runs as an executable jar
 * ({@code java -jar jpetstore.jar}).
 * <p>
 * The servlet container serves the same web content as the former WAR ({@code src/main/webapp}:
 * {@code WEB-INF/web.xml}, the JSPs, the static pages), at the same context path and, by default, on the same port.
 * </p>
 */
public final class Main {

  /** The context path the application was deployed at. */
  private static final String CONTEXT_PATH = "/jpetstore";
  /** The port the application listens on when PORT is not set. */
  private static final int DEFAULT_PORT = 8080;
  /** The folder of the web content in a source checkout. */
  private static final String WEBAPP_SOURCE_DIR = "src/main/webapp";
  /** The folder of the web content inside the executable jar (see maven-resources-plugin in the pom). */
  private static final String WEBAPP_JAR_DIR = "/webapp";

  private Main() {
  }

  /**
   * Start the embedded Tomcat.
   *
   * @param args
   *          the command line arguments (not used)
   *
   * @throws Exception
   *           if the server cannot be started
   */
  public static void main(String[] args) throws Exception {
    Tomcat tomcat = new Tomcat();
    tomcat.setPort(Integer.parseInt(System.getenv().getOrDefault("PORT", String.valueOf(DEFAULT_PORT))));
    tomcat.getConnector();

    File baseDir = new File(System.getProperty("java.io.tmpdir"), "jpetstore-tomcat");
    File docBase = new File(baseDir, "docbase");
    if (!docBase.isDirectory() && !docBase.mkdirs()) {
      throw new LifecycleException("Cannot create " + docBase);
    }
    tomcat.setBaseDir(baseDir.getAbsolutePath());

    Context context = tomcat.addWebapp(CONTEXT_PATH, docBase.getAbsolutePath());
    context.setParentClassLoader(Main.class.getClassLoader());
    // @WebListener classes are not found by annotation scanning outside of WEB-INF/classes
    context.addApplicationListener(StaxFactoryInitializationListener.class.getName());

    WebResourceRoot resources = new StandardRoot(context);
    addWebContent(resources);
    context.setResources(resources);

    tomcat.start();
    tomcat.getServer().await();
  }

  private static void addWebContent(WebResourceRoot resources) throws URISyntaxException {
    Path source = Paths.get(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    if (source.toFile().isFile()) {
      // executable jar: the web content is packed in the jar itself
      resources.addPreResources(new JarResourceSet(resources, "/", source.toString(), WEBAPP_JAR_DIR));
    } else {
      // classes folder: serve the web content from the source tree, or from the copy next to the classes
      File webapp = new File(WEBAPP_SOURCE_DIR);
      if (!webapp.isDirectory()) {
        webapp = source.resolve(WEBAPP_JAR_DIR.substring(1)).toFile();
      }
      resources.addPreResources(new DirResourceSet(resources, "/", webapp.getAbsolutePath(), "/"));
    }
  }
}
