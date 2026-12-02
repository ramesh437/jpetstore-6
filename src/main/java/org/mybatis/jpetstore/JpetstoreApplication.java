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
import java.nio.file.Files;
import java.nio.file.Path;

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
 * Executable entry point that runs JPetStore on an embedded Tomcat, so the application is packaged as a
 * self-contained JAR (no external application server / WAR deployment required).
 * <p>
 * Environment variables: PORT or SERVER_PORT (default 8080), CONTEXT_PATH (default /jpetstore; use an empty value or
 * "/" for the root context), WEBAPP_DIR (optional exploded webapp directory, mainly for local development).
 * </p>
 */
public final class JpetstoreApplication {

  private JpetstoreApplication() {
  }

  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(firstNonBlank(System.getenv("PORT"), System.getenv("SERVER_PORT"), "8080"));
    String contextPath = System.getenv("CONTEXT_PATH") == null ? "/jpetstore" : System.getenv("CONTEXT_PATH").trim();
    if ("/".equals(contextPath)) {
      contextPath = "";
    }

    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    baseDir.toFile().deleteOnExit();

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());
    Connector connector = new Connector();
    connector.setPort(port);
    tomcat.setConnector(connector);
    tomcat.getService().addConnector(connector);
    tomcat.getHost().setAutoDeploy(false);

    File codeSource = locateCodeSource();
    String webappDir = System.getenv("WEBAPP_DIR");

    Path docBase = Files.createDirectory(baseDir.resolve("webapp"));
    Context context;
    if (webappDir != null && !webappDir.isBlank()) {
      context = tomcat.addWebapp(contextPath, new File(webappDir).getAbsolutePath());
    } else {
      context = tomcat.addWebapp(contextPath, docBase.toString());
      WebResourceRoot resources = new StandardRoot(context);
      if (codeSource.isFile()) {
        // Running from the executable JAR: web resources are bundled under /webapp inside the JAR.
        resources.addPreResources(new JarResourceSet(resources, "/", codeSource.getAbsolutePath(), "/webapp"));
      } else {
        // Running from an IDE / exploded classes directory.
        resources.addPreResources(
            new DirResourceSet(resources, "/", new File(codeSource, "webapp").getAbsolutePath(), "/"));
      }
      context.setResources(resources);
    }
    // Annotation scanning is not applied to the fat JAR, so register the @WebListener explicitly.
    context.addApplicationListener(StaxFactoryInitializationListener.class.getName());

    tomcat.start();
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        tomcat.stop();
        tomcat.destroy();
      } catch (LifecycleException e) {
        // ignore on shutdown
      }
    }));
    tomcat.getServer().await();
  }

  private static File locateCodeSource() throws URISyntaxException {
    return new File(JpetstoreApplication.class.getProtectionDomain().getCodeSource().getLocation().toURI());
  }

  private static String firstNonBlank(String... values) {
    for (String v : values) {
      if (v != null && !v.isBlank()) {
        return v.trim();
      }
    }
    return null;
  }
}
