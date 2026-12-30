# M-Upgrade — App6 / JPetStore Demo 6 (Java 11 → Java 25)

## Job

- Application: App6 (JPetStore Demo 6)
- Component: App6
- Stack: Java (Maven WAR)
- Build tool: Maven (wrapper maven 3.10.0, parent org.mybatis:mybatis-parent:53)
- Current version: Java 11 (pom `java.version` / `java.release.version` = 11)
- Target version: Java 25

## Analysis summary

- totalIssues: 13 (critical 1, high 4, medium 8, low 0)
- estimatedEffort: 8-16 hours
- upgradeComplexity: Complex
- breakingChanges: 13
- deprecatedApisFound: 0
- compatibilityScore: 40

## Analysis issues

- issue-1 (critical, framework-compatibility): Spring Framework 5.3.39 cannot run on Java 25 — `pom.xml` line 76. Move spring-context/jdbc/web/webmvc/test to the Spring 6.2.x line and perform the whole jakarta migration with it.
- issue-2 (high, framework-compatibility): javax-era web.xml (Java EE 3.0) — `src/main/webapp/WEB-INF/web.xml` line 24. Change to jakarta 6.0 namespace/schema.
- issue-3 (high, framework-compatibility): JSTL binds to legacy java.sun.com URIs — `src/main/webapp/WEB-INF/jsp/common/IncludeTop.jsp` line 19. Rewrite to `http://jakarta.taglibs.org/tags/core|fmt`.
- issue-4 (high, framework-compatibility): javax-era CDI descriptor (beans.xml, EE 8) — `src/main/webapp/WEB-INF/beans.xml` line 18. Change to jakarta CDI 4.0 namespace/schema.
- issue-5 (high, framework-compatibility): javax/EE 8 container profiles in the default build — `pom.xml` line 331. Rewrite tomcat9/jetty12-ee8/liberty26-ee8/tomee8 to jakarta containers; drop glassfish5 and resin4; keep wildfly26.
- issue-6 (medium, framework-compatibility): javax.servlet imports leave the jakarta stack — `StaxFactoryInitializationListener.java` line 18. → jakarta.servlet imports (ServletContextEvent, ServletContextListener, annotation.WebListener).
- issue-7 (medium, framework-compatibility): javax.servlet import — `AccountController.java` line 22. → jakarta.servlet.http.HttpSession.
- issue-8 (medium, framework-compatibility): javax.servlet imports — `CartController.java` line 20. → jakarta.servlet.http.{HttpServletRequest, HttpSession}.
- issue-9 (medium, framework-compatibility): javax.servlet import — `OrderController.java` line 22. → jakarta.servlet.http.HttpSession.
- issue-10 (medium, framework-compatibility): javax.servlet import in the test — `AccountControllerTest.java` line 26. → jakarta.servlet.http.HttpSession.
- issue-11 (medium, framework-compatibility): javax.servlet imports in the test — `CartControllerTest.java` line 22. → jakarta.servlet.http.{HttpServletRequest, HttpSession}.
- issue-12 (medium, framework-compatibility): javax.servlet import in the test — `OrderControllerTest.java` line 27. → jakarta.servlet.http.HttpSession.
- issue-13 (medium, framework-compatibility): javax.sql.DataSource no longer resolves — `MapperTestContext.java` line 18. Analysis recommended jakarta.sql.DataSource (Spring Framework 6 uses jakarta.sql.DataSource), but compilation showed `package jakarta.sql does not exist` — no such artifact; Spring 6.2.19 itself imports `javax.sql.DataSource`. Reverted; the import stays `javax.sql.DataSource` (no code change).

## Dependencies

Incompatible (moved): spring-context/jdbc/web/webmvc (5.3.39 → 6.2.19); spring-test (5.3.39 → 6.2.19); jakarta.servlet-api (4.0.4 → 6.1.0); jakarta.servlet.jsp-api (2.3.6 → 3.1.1); org.apache.taglibs:taglibs-standard-spec (1.2.5 → jakarta.servlet.jsp.jstl-api 3.0.2); org.apache.taglibs:taglibs-standard-impl (1.2.5 → org.glassfish.web:jakarta.servlet.jsp.jstl 3.0.1).

Upgradeable (moved): htmlunit3-driver (4.51.0 → 4.52.0, aligns with the imported selenium-bom 4.52.0); mybatis-spring (2.1.2 → 3.0.6 — the latest 2.x is 2.1.2 itself, built against Spring 5.3.31, incompatible with Spring 6.2; 3.0.6 is built against Spring 6.2.19). Kept: commons-logging 1.4.0 (works on Java 25), byte-buddy 1.18.16, Mockito 5.24.0, hsqldb 2.7.4, surefire/failsafe 3.6.1, war plugin 3.5.1, cargo 1.10.30, maven-wrapper 3.10.0 (the analysis's suggested floor).

Build tool analysis: maven 3.10.0 (wrapper 3.3.4) — kept (recommended). Compiler: inherited mybatis-parent 53 sets maven.compiler.release = `${java.release.version}` and `testRelease` = `${java.test.release.version}`; both now 25. `.mvn/extensions.xml` pins maven-profiler 3.3 — builds run cleanly through it, kept.

## Transformation summary

- updatesCompleted / updatesFailed / filesModified / successRate: see summary.json and the transformation report
- The whole app was moved from javax/EE 8 to jakarta / EE 10 across code, descriptors, JSTL, dependencies, profiles, CI and docs, compiled on Java 25 and verified green (98/98 unit tests).

## Changes made

### Build / dependency changes (pom.xml)

- `java.version` 11 → 25; `java.release.version` 11 → 25; added `java.test.release.version` 25 (parent reads it for testRelease; the inherited default 17 would have compiled tests at 17)
- `spring.version` 5.3.39 → 6.2.19 (Spring 6.2 line; mybatis-spring 3.0.6 is built against exactly this)
- `jakarta.servlet-api` 4.0.4 → 6.1.0 (provided)
- `jakarta.servlet.jsp-api` 2.3.6 → 3.1.1 (provided)
- Replaced `org.apache.taglibs:taglibs-standard-spec` 1.2.5 with `jakarta.servlet.jsp.jstl:jakarta.servlet.jsp.jstl-api` 3.0.2
- Replaced `org.apache.taglibs:taglibs-standard-impl` 1.2.5 with `org.glassfish.web:jakarta.servlet.jsp.jstl` 3.0.1 (Jakarta EE 10 JSTL; jar contains org.apache.taglibs.standard.lang.jstl impl classes)
- `mybatis-spring` 2.1.2 → 3.0.6 (2.x cannot run on Spring 6.2 — verified its pom targets Spring 5.3.31)
- `htmlunit3-driver` 4.51.0 → 4.52.0 (aligns with imported selenium-bom 4.52.0)
- Container profiles: tomcat9 → tomcat10 (default; containerId `tomcat10x`, tomcat 10.1.63); jetty12-ee8 → jetty12-ee10 (ee10 deployer, jetty 12.1.12); liberty26-ee8 → liberty26-ee10 (apache 26.0.0.4 wlp-jakartaee10 zip); tomee8 → tomee10 (10.3.0, plume zip); glassfish5 and resin4 dropped (javax-era); payara5 and wildfly26 kept unchanged.
- `Dockerfile`: CMD `./mvnw cargo:run -P tomcat10`
- `.github/workflows/support.yaml`: matrix tokens → tomcat10/jetty12-ee10/liberty26-ee10/payara5/tomee10/wildfly26; removed the glassfish5 secondary java-8 setup step; JDK for every token → 25 (the old 'payara5 → 17 / others → 21' expression could not compile release 25).
- `.github/workflows/ci.yaml`: java matrix [21, 25, 26] → [25, 26] (21 cannot compile release 25).
- `README.md`: Spring 5 → Spring 6; `-P tomcat10`; profile table updated; stale glassfish5/java-8 and payara/java-17 notes removed.

### Code changes (javax → jakarta)

- `StaxFactoryInitializationListener.java` (line 18-20): 3 servlet imports → jakarta
- `AccountController.java` (line 18): HttpSession → jakarta.servlet.http.HttpSession
- `CartController.java` (lines 18-19): HttpServletRequest + HttpSession → jakarta
- `OrderController.java` (line 18): HttpSession → jakarta
- `AccountControllerTest.java` (line 24), `CartControllerTest.java` (lines 22-23), `OrderControllerTest.java` (line 25): same test import fixes

### Descriptors / pages

- `web.xml`: javaee 3.0 → jakarta `https://jakarta.ee/xml/ns/jakartaee`, `web-app_6_0.xsd`, version 6.0
- `beans.xml`: javaee 1.1 → jakarta `https://jakarta.ee/xml/ns/jakartaee`, `beans_4_0.xsd`, version 4.0 (bean-discovery-mode="all" kept)
- `IncludeTop.jsp`: `http://java.sun.com/jsp/jstl/core|fmt` → `http://jakarta.taglibs.org/tags/core|fmt` (prefixes c/fmt unchanged)

## Changes not made

- issue-13 (`MapperTestContext.java` line 18): `javax.sql.DataSource` → `jakarta.sql.DataSource` was attempted and reverted — no artifact publishes `jakarta.sql.DataSource` and Spring 6.2.19 imports `javax.sql.DataSource` itself; the file is back to the identical `javax.sql.DataSource` import (net-zero change). Kept as `javax.sql.DataSource`.
- `.mvn/extensions.xml` maven-profiler 3.3 — kept unchanged (works on the Java 25 toolchain; the analysis flagged it as unverified, not broken).
- `payara5` profile (5.2022.5) — kept unchanged, including the 300s cargo timeout; CI now runs it on JDK 25 like the others, which is untested here (the container is a 2022-era build; if it cannot boot on JDK 25 the profile/token should be dropped).
- `StaxFactoryInitializationListener` and its test deliberately keep the JDK-fixed `javax.xml.stream.*` property names and `com.sun.xml.internal.stream.*` factory class names — verified to load and instantiate on Java 25 (the StAX factory system-property name is fixed by the JDK, not by the EE stack).
- `ScreenTransitionIT` / integration tests: NOT run here — failsafe errors with `SessionNotCreatedException: Could not start a new session` because no Chrome/Chromium binary exists in the sandbox. The app itself was started by cargo+the WAR build inside `mvn verify` and booted cleanly.

## Files changed

pom.xml, Dockerfile, README.md, .github/workflows/ci.yaml, .github/workflows/support.yaml,
src/main/java/org/mybatis/jpetstore/web/configuration/StaxFactoryInitializationListener.java,
src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java,
src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java,
src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java,
src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java,
src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java,
src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java,
src/main/webapp/WEB-INF/web.xml,
src/main/webapp/WEB-INF/beans.xml,
src/main/webapp/WEB-INF/jsp/common/IncludeTop.jsp
(plus this M-UPGRADE.md)

## Build, tests and target

- Compile (`./mvnw -B -fae clean test-compile`): green
- Unit tests (`./mvnw -B -fae test` and the tail of `mvn -fae verify`): **98 run, 0 failures, 0 errors, 0 skipped**
- `mvn -B -fae verify`: framework/build green — the WAR built, Tomcat 10.1.63 started with the WAR deployed and shut down cleanly, jacoco report generated; failsafe IT failed only at the browser step (`SessionNotCreatedException` — no Chrome binary in the sandbox)
- target check (`check_target`): 46 classes read, none older than Java 25

## After the upgrade

postTransformationGuidelines:

- jakarta migration is end-to-end: code imports, web.xml (6.0), beans.xml (CDI 4.0), JSTL (EE 10 artifacts + jakarta taglib URIs), servlet/JSP API deps, container profiles. Tomcat 10.1.63 / TomEE 10.3.0 / Liberty 26.0.0.4 / Jetty 12.1.12 / WildFly 26 (kept, jakarta) are the jakarta containers now; glassfish5 and resin4 were removed.
- Spring 6.2.19 with mybatis-spring 3.0.6: Spring 6 no longer imports jakarta.sql — `javax.sql.DataSource` is correct in shared test code. Do not attempt the jakarta.sql.* switch.
- `java.test.release.version` 25 additionally needed because the parent reads it for `testRelease` (its inherited default is 17).
- Public types in controllers changed from javax.servlet to jakarta.servlet — required by the EE migration, same component, same signatures apart from the package.
- `payara5` kept by request but its CI cell runs on JDK 25 like the others — watch for a 2022-era container that cannot boot on 25; drop the token in `.github/workflows/support.yaml` or the profile in `pom.xml` if it fails there.
- ScreenTransitionIT (Selenium + headless Chrome) cannot be verified without a browser; CI keeps it green via `support.yaml`.
- No in-memory/stand-in database was added; the app keeps its embedded HSQLDB (`jdbc:hsqldb:mem:dataSource`).

Manual follow-up (non-blocking):

- Run `./mvnw clean verify -P tomcat10` on a machine with Chrome to confirm the failsafe IT online.
- Run the `support.yaml` matrix on GitHub to validate the four renamed/jakarta container tokens (tomcat10, jetty12-ee10, liberty26-ee10, tomee10), wildfly26 and payara5 on JDK 25.
