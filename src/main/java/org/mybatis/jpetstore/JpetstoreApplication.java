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

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.web.servlet.DispatcherServletAutoConfiguration;
import org.springframework.boot.autoconfigure.web.servlet.ServletWebServerFactoryAutoConfiguration;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;

/**
 * Entry point of the self-contained executable JAR (embedded Tomcat).
 * <p>
 * Replaces the former WAR deployment descriptor (web.xml): the existing Spring XML configuration, the Redis backed
 * session filter and the servlet listeners are bootstrapped by the embedded servlet container. Runtime settings are
 * externalized through environment variables:
 * <ul>
 * <li>{@code PORT} - HTTP port (default 8080, injected by Cloud Run)</li>
 * <li>{@code CONTEXT_PATH} - servlet context path (default {@code /jpetstore})</li>
 * </ul>
 */
@Configuration(proxyBeanMethods = false)
@ImportAutoConfiguration({ ServletWebServerFactoryAutoConfiguration.class, DispatcherServletAutoConfiguration.class })
@ImportResource({ "classpath:applicationContext.xml", "classpath:spring-mvc.xml" })
@ServletComponentScan("org.mybatis.jpetstore.web.configuration")
public class JpetstoreApplication {

  /**
   * Application entry point.
   *
   * @param args
   *          the command line arguments
   */
  public static void main(String[] args) {
    SpringApplication application = new SpringApplication(JpetstoreApplication.class);
    Map<String, Object> defaults = new HashMap<>();
    defaults.put("server.port", System.getenv().getOrDefault("PORT", "8080"));
    defaults.put("server.servlet.context-path", System.getenv().getOrDefault("CONTEXT_PATH", "/jpetstore"));
    defaults.put("server.shutdown", "graceful");
    application.setDefaultProperties(defaults);
    application.run(args);
  }

  /**
   * Registers Tomcat's default servlet, required by {@code <mvc:default-servlet-handler/>} to serve static content.
   *
   * @return the web server factory customizer
   */
  @Bean
  public WebServerFactoryCustomizer<TomcatServletWebServerFactory> defaultServletCustomizer() {
    return factory -> factory.setRegisterDefaultServlet(true);
  }
}
