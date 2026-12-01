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
package org.mybatis.jpetstore.web.configuration;

import jakarta.servlet.ServletContextEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link StaxFactoryInitializationListener}.
 */
@ExtendWith(MockitoExtension.class)
class StaxFactoryInitializationListenerTest {

  @Mock
  private ServletContextEvent servletContextEvent;

  private StaxFactoryInitializationListener listener;

  @BeforeEach
  void setUp() {
    listener = new StaxFactoryInitializationListener();
  }

  @AfterEach
  void tearDown() {
    // Clean up system properties set during tests
    System.clearProperty("javax.xml.stream.XMLInputFactory");
    System.clearProperty("javax.xml.stream.XMLOutputFactory");
    System.clearProperty("javax.xml.stream.XMLEventFactory");
  }

  @Test
  void testContextInitialized_setsXmlInputFactoryProperty() {
    listener.contextInitialized(servletContextEvent);
    assertThat(System.getProperty("javax.xml.stream.XMLInputFactory"))
        .isEqualTo("com.sun.xml.internal.stream.XMLInputFactoryImpl");
  }

  @Test
  void testContextInitialized_setsXmlOutputFactoryProperty() {
    listener.contextInitialized(servletContextEvent);
    assertThat(System.getProperty("javax.xml.stream.XMLOutputFactory"))
        .isEqualTo("com.sun.xml.internal.stream.XMLOutputFactoryImpl");
  }

  @Test
  void testContextInitialized_setsXmlEventFactoryProperty() {
    listener.contextInitialized(servletContextEvent);
    assertThat(System.getProperty("javax.xml.stream.XMLEventFactory"))
        .isEqualTo("com.sun.xml.internal.stream.events.XMLEventFactoryImpl");
  }

  @Test
  void testContextDestroyed_doesNotThrow() {
    // Should complete without exception
    listener.contextDestroyed(servletContextEvent);
  }

  @Test
  void testContextInitialized_doesNotThrow() {
    // Should complete without exception
    listener.contextInitialized(servletContextEvent);
  }

  @Test
  void testListenerIsNotNull() {
    assertThat(listener).isNotNull();
  }
}
