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
import java.util.logging.Logger;

import org.apache.catalina.startup.Tomcat;

/**
 * Executable entry point for the JPetStore executable JAR.
 *
 * <p>Serves the contents of the webapp directory (default {@code src/main/webapp})
 * with an embedded Tomcat, so the artifact can run without a separate application
 * server. The context path and default port match the traditional WAR deployment
 * ({@code /jpetstore} on port 8080). The port is read from the {@code PORT}
 * environment variable.
 */
public final class Main {

    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    private static final String DEFAULT_CONTEXT_PATH = "/jpetstore";
    private static final String DEFAULT_WEBAPP_DIR = "src/main/webapp";

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        String contextPath = DEFAULT_CONTEXT_PATH;
        String webappDir = System.getenv().getOrDefault("WEBAPP_DIR", DEFAULT_WEBAPP_DIR);

        File webapp = new File(webappDir);
        if (!webapp.isDirectory()) {
            throw new IllegalArgumentException("Webapp directory not found: " + webapp.getAbsolutePath());
        }

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.setBaseDir(
                new File(System.getProperty("java.io.tmpdir"), "jpetstore-tomcat-base").getAbsolutePath());
        tomcat.addWebapp(contextPath, webapp.getAbsolutePath());
        // The embedded Tomcat only creates its HTTP connector once it is asked for; do that now so
        // the server actually listens on the port.
        tomcat.getConnector();
        tomcat.start();
        LOG.info("JPetStore is available at http://localhost:" + port + contextPath + "/");
        tomcat.getServer().await();
    }
}
