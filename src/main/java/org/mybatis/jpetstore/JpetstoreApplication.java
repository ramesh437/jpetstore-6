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
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.apache.jasper.servlet.JasperInitializer;
import org.mybatis.jpetstore.web.configuration.StaxFactoryInitializationListener;

/**
 * Entry point of the executable jar: starts an embedded Tomcat that serves the same web application (web.xml, servlets,
 * JSPs and static pages) that used to be packaged as a WAR.
 */
public final class JpetstoreApplication {

  /** The context path the WAR was deployed under. */
  private static final String CONTEXT_PATH = "/jpetstore";
  /** The port the WAR was served on. */
  private static final int DEFAULT_PORT = 8080;
  /** The existing web-content directory (used when it is on disk, for example when started from the source tree). */
  private static final String WEBAPP_DIRECTORY = "src/main/webapp";
  /** The location of the web content inside the executable jar. */
  private static final String WEBAPP_JAR_PATH = "/webapp";

  private JpetstoreApplication() {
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

    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());
    tomcat.setPort(port);
    tomcat.getConnector();

    Context context;
    Path webappDirectory = Path.of(WEBAPP_DIRECTORY).toAbsolutePath();
    if (Files.isDirectory(webappDirectory.resolve("WEB-INF"))) {
      context = tomcat.addWebapp(CONTEXT_PATH, webappDirectory.toString());
    } else {
      context = addWebappFromJar(tomcat, baseDir);
    }
    // JSP support (tag library discovery) and the listener that used to be found by @WebListener scanning
    context.addServletContainerInitializer(new JasperInitializer(), null);
    context.addApplicationListener(StaxFactoryInitializationListener.class.getName());

    tomcat.start();
    tomcat.getServer().await();
  }

  private static Context addWebappFromJar(Tomcat tomcat, Path baseDir) throws IOException, URISyntaxException {
    Path jar = Path.of(JpetstoreApplication.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    if (!Files.isRegularFile(jar)) {
      throw new IOException("The web content was not found in " + WEBAPP_DIRECTORY + " or in the jar " + jar);
    }
    Path docBase = Files.createDirectories(baseDir.resolve("docbase"));
    Context context = tomcat.addWebapp(CONTEXT_PATH, docBase.toString());
    WebResourceRoot resources = new StandardRoot(context);
    resources.addPreResources(new JarResourceSet(resources, "/", jar.toAbsolutePath().toString(), WEBAPP_JAR_PATH));
    context.setResources(resources);
    return context;
  }

}
