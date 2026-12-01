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
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

/**
 * Entry point of the executable JAR. Starts an embedded Tomcat that serves the JPetStore web application, so the
 * application no longer needs an external application server (suitable for Amazon ECS / EKS / AWS Fargate).
 *
 * <p>
 * Configuration (12-factor) via environment variables:
 * </p>
 * <ul>
 * <li>{@code PORT} (or {@code SERVER_PORT}) - HTTP port, default {@code 8080}</li>
 * <li>{@code CONTEXT_PATH} - web application context path, default {@code /jpetstore}</li>
 * </ul>
 */
public final class EmbeddedServer {

  private static final String WEBAPP_RESOURCE_DIR = "webapp";

  private EmbeddedServer() {
  }

  private static String env(String name, String defaultValue) {
    String value = System.getenv(name);
    return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
  }

  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(env("PORT", env("SERVER_PORT", "8080")));
    String contextPath = env("CONTEXT_PATH", "/jpetstore");
    if ("/".equals(contextPath)) {
      contextPath = "";
    } else if (!contextPath.startsWith("/")) {
      contextPath = "/" + contextPath;
    }

    Path baseDir = Files.createTempDirectory("jpetstore-tomcat");
    Path docBase = resolveDocBase(baseDir);
    Runtime.getRuntime().addShutdownHook(new Thread(() -> deleteQuietly(baseDir)));

    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(baseDir.toString());
    tomcat.setPort(port);
    tomcat.getConnector();
    tomcat.getHost().setAutoDeploy(false);

    Context context = tomcat.addWebapp(contextPath, docBase.toAbsolutePath().toString());
    context.setParentClassLoader(EmbeddedServer.class.getClassLoader());
    // @WebListener classes are not annotation-scanned when running from the classpath, so register it explicitly.
    context.addApplicationListener("org.mybatis.jpetstore.web.configuration.StaxFactoryInitializationListener");

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        tomcat.stop();
        tomcat.destroy();
      } catch (Exception e) {
        // ignore errors during shutdown
      }
    }));

    tomcat.start();
    tomcat.getServer().await();
  }

  /**
   * Locates the web application root. When started from the executable JAR the bundled {@code webapp/} resources are
   * extracted to a temporary directory; when started from {@code target/classes} they are used in place.
   */
  private static Path resolveDocBase(Path baseDir) throws IOException, URISyntaxException {
    File location = new File(EmbeddedServer.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    if (location.isDirectory()) {
      Path webapp = location.toPath().resolve(WEBAPP_RESOURCE_DIR);
      if (Files.isDirectory(webapp)) {
        return webapp;
      }
      return Path.of("src", "main", "webapp");
    }
    Path target = baseDir.resolve("webapp");
    Files.createDirectories(target);
    String prefix = WEBAPP_RESOURCE_DIR + "/";
    try (JarFile jar = new JarFile(location)) {
      Enumeration<JarEntry> entries = jar.entries();
      while (entries.hasMoreElements()) {
        JarEntry entry = entries.nextElement();
        if (!entry.getName().startsWith(prefix) || entry.getName().length() == prefix.length()) {
          continue;
        }
        Path out = target.resolve(entry.getName().substring(prefix.length())).normalize();
        if (!out.startsWith(target)) {
          continue;
        }
        if (entry.isDirectory()) {
          Files.createDirectories(out);
        } else {
          Files.createDirectories(out.getParent());
          try (InputStream in = jar.getInputStream(entry)) {
            Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
          }
        }
      }
    }
    return target;
  }

  private static void deleteQuietly(Path dir) {
    try (Stream<Path> paths = Files.walk(dir)) {
      paths.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
    } catch (IOException e) {
      // ignore
    }
  }
}
