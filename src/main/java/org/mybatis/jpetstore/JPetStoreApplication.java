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

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.catalina.startup.Tomcat;

/**
 * The Class JPetStoreApplication.
 * <p>
 * Executable entry point for the embedded Tomcat (Tomcat 10.1, Jakarta EE 10).
 * </p>
 */
public final class JPetStoreApplication {

  /** The default port. */
  private static final int DEFAULT_PORT = 8080;

  private JPetStoreApplication() {
    // Prevent instantiation.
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
    int port = Integer.parseInt(System.getenv().getOrDefault("PORT", String.valueOf(DEFAULT_PORT)));

    Path baseDir = resolveBaseDir();
    Path webappDir = resolveWebappDir(baseDir);

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());
    tomcat.setPort(port);
    tomcat.getService().addConnector(tomcat.getConnector());
    tomcat.getHost().setAutoDeploy(false);
    tomcat.setSilent(false);

    tomcat.addWebapp("", webappDir.toString());

    tomcat.start();
    System.out.println("JPetStore Demo 6 started on http://localhost:" + port + "/");

    // Let the process run until interrupted.
    Thread.currentThread().join();
  }

  /**
   * Resolves the base directory (the working directory, or a sibling of this JAR).
   *
   * @return the path
   */
  private static Path resolveBaseDir() {
    // The working directory is the base; the webapp directory is resolved from it.
    Path candidate = Paths.get(".").toAbsolutePath().normalize();
    return candidate;
  }

  /**
   * Resolves the webapp directory: src/main/webapp when present (development mode), otherwise the bundled webapp
   * extracted next to the JAR (or from the JAR root).
   *
   * @param baseDir
   *          the base directory
   *
   * @return the path
   */
  private static Path resolveWebappDir(Path baseDir) {
    // Development layout: src/main/webapp relative to the working directory.
    Path dev = baseDir.resolve("src/main/webapp");
    if (Files.isDirectory(dev)) {
      return dev;
    }
    // Deployed layout: a webapp/ directory next to the executable JAR.
    Path deployed = baseDir.resolve("webapp");
    if (Files.isDirectory(deployed)) {
      return deployed;
    }
    throw new IllegalStateException("Webapp directory not found: expected " + dev + " or " + deployed
        + " (the project's web content is not embedded in the JAR; deploy it alongside the JAR)");
  }
}
