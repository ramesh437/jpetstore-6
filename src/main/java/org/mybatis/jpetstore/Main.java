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

import org.apache.catalina.startup.Tomcat;

/**
 * Launches JPetStore as an executable JAR with embedded Tomcat.
 * <p>
 * Serves the existing {@code src/main/webapp} directory under the {@code /jpetstore} context path on port 8080, so the
 * application keeps its old URLs ({@code /jpetstore/...}) and its old port.
 */
public final class Main {

  private Main() {
  }

  public static void main(String[] args) throws Exception {
    File webappDir = new File("src/main/webapp").getAbsoluteFile();
    if (!webappDir.isDirectory()) {
      throw new IllegalStateException("webapp directory not found: " + webappDir);
    }
    Tomcat tomcat = new Tomcat();
    tomcat.setPort(8080);
    tomcat.getConnector();
    tomcat.addContext("/jpetstore", webappDir.getAbsolutePath());
    tomcat.start();
    System.out.println("JPetStore started on http://localhost:8080/jpetstore/");
    tomcat.getServer().await();
  }
}
