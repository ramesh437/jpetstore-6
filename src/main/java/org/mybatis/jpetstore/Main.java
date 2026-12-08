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
import java.io.InputStream;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import org.apache.catalina.startup.Tomcat;

/**
 * Entry point for the executable JAR. Starts an embedded Tomcat that serves the existing web application from the
 * original webapp layout, keeping the same URLs and welcome file.
 * <p>
 * The webapp is served from the working directory when it is present, so running from the source tree keeps working
 * exactly as before. Otherwise it is read from the classpath and extracted to a temporary directory.
 */
public final class Main {

  private static final String WEBAPP_RESOURCE = "webapp";

  private Main() {
  }

  /**
   * Main.
   *
   * @param args
   *          the args
   */
  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
    String contextPath = System.getenv().getOrDefault("CONTEXT_PATH", "/jpetstore");
    if (!contextPath.startsWith("/")) {
      contextPath = "/" + contextPath;
    }

    Path webappDir = resolveWebappDir();
    System.out.println("Serving webapp from " + webappDir + " at " + contextPath);

    Tomcat tomcat = new Tomcat();
    tomcat.setPort(port);
    tomcat.setBaseDir(System.getProperty("java.io.tmpdir"));

    tomcat.addWebapp(contextPath, webappDir.toString());
    tomcat.getConnector();

    tomcat.start();
    System.out.println("JPetStore is running on port " + port + contextPath);
    tomcat.getServer().await();
  }

  private static Path resolveWebappDir() throws Exception {
    Path local = Paths.get("src", "main", "webapp");
    if (Files.isDirectory(local)) {
      return local.toAbsolutePath().normalize();
    }
    URL probe = Main.class.getResource("/webapp/WEB-INF");
    if (probe == null) {
      throw new IllegalStateException("Webapp not found: expected src/main/webapp or /webapp/WEB-INF on the classpath");
    }
    if ("file".equals(probe.getProtocol())) {
      Path packaged = Paths.get(probe.toURI()).getParent();
      if (Files.isDirectory(packaged)) {
        return packaged;
      }
    }
    return extractWebappFromJar();
  }

  private static Path extractWebappFromJar() throws Exception {
    Path extracted = Files.createTempDirectory("jpetstore-webapp");
    Enumeration<URL> urls = Main.class.getClassLoader().getResources(WEBAPP_RESOURCE);
    boolean extractedFromJar = false;
    while (urls.hasMoreElements()) {
      URL url = urls.nextElement();
      if ("jar".equals(url.getProtocol())) {
        extractJarEntries(url, extracted);
        extractedFromJar = true;
      }
    }
    if (!extractedFromJar || !Files.isDirectory(extracted.resolve("WEB-INF"))) {
      throw new IllegalStateException("Webapp resources could not be extracted from the jar: " + WEBAPP_RESOURCE);
    }
    return extracted;
  }

  private static void extractJarEntries(URL url, Path target) throws IOException {
    String spec = url.toString();
    if (!spec.startsWith("jar:")) {
      return;
    }
    int idx = spec.indexOf("!");
    if (idx < 0) {
      return;
    }
    String jarPath = spec.substring("jar:".length(), idx);
    String prefix = spec.substring(idx + 1);
    if (prefix.startsWith("/")) {
      prefix = prefix.substring(1);
    }
    if (!prefix.endsWith("/")) {
      prefix = prefix + "/";
    }
    String path = jarPath.startsWith("file:") ? jarPath.substring("file:".length()) : jarPath;
    path = URLDecoder.decode(path, "UTF-8");
    try (JarFile jar = new JarFile(path)) {
      Enumeration<JarEntry> entries = jar.entries();
      while (entries.hasMoreElements()) {
        JarEntry entry = entries.nextElement();
        if (!entry.getName().startsWith(prefix) || entry.isDirectory()) {
          continue;
        }
        String relative = entry.getName().substring(prefix.length());
        Path destination = target.resolve(relative);
        Files.createDirectories(destination.getParent());
        try (InputStream in = jar.getInputStream(entry)) {
          Files.copy(in, destination, StandardCopyOption.REPLACE_EXISTING);
        }
      }
    }
  }
}
