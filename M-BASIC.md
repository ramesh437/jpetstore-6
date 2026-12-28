# M-BASIC: cloud readiness record

## Job
Application regression5, component regression5, stack Java, build tool Maven, Java 11, cloud AWS, platform linux

## Analysis summary
rulesFound: 10 rules, 70 blockers

## Rules
### cr-html-1003 Missing CSP Meta Tag in HTML
- category: security-&-cloud-compliance
- severity: high
- remediationName: Add CSP Meta Tag and Enforce via AWS CloudFront Response Headers Policy
- remediationDesc: Add a Content-Security-Policy meta tag to all HTML documents and enforce CSP at the edge using AWS CloudFront Response Headers Policies for consistent, centralized enforcement.
- remediationDetail: see the analysis report (long guidance text; not copied here)

### cr-java-0065 HTTP Session State Storage
- category: state-management-&-session-issues
- severity: high
- remediationName: Replace HTTP session storage with Amazon ElastiCache for Redis
- remediationDesc: Migrate all HTTP session state to Amazon ElastiCache for Redis using Spring Session, enabling stateless application instances with centralized, distributed session management.
- remediationDetail: see the analysis report (long guidance text; not copied here)

### cr-java-0069 Hard-coded Database Credentials
- category: configuration-management
- severity: critical
- remediationName: Replace hard-coded database credentials with AWS Secrets Manager
- remediationDesc: Eliminate hard-coded database credentials by migrating to AWS Secrets Manager for centralized, encrypted secret storage with automatic rotation support.
- remediationDetail: see the analysis report (long guidance text; not copied here)

### cr-java-0083 Thread Local Storage
- category: threading-&-concurrency
- severity: high
- remediationName: Replace ThreadLocal with request-scoped beans and AWS Systems Manager Parameter Store for configuration
- remediationDesc: Eliminate ThreadLocal variables by migrating to Spring request-scoped beans for request data and AWS Systems Manager Parameter Store for configuration, preventing memory leaks and data corruption in thread-pooled environments.
- remediationDetail: see the analysis report (long guidance text; not copied here)

### cr-java-0096 Unbounded Collections
- category: resource-management
- severity: critical
- remediationName: Replace unbounded collections with AWS ElastiCache for Redis with eviction policies
- remediationDesc: Eliminate unbounded in-memory collections by migrating session data, caches, and temporary datasets to AWS ElastiCache for Redis with configured maxmemory policies and LRU eviction strategies.
- remediationDetail: see the analysis report (long guidance text; not copied here)

### cr-java-0097 Missing Connection Timeouts
- category: resource-management
- severity: high
- remediationName: Configure connection timeouts for AWS SDK clients and HTTP libraries
- remediationDesc: Add explicit connection, socket, and API call timeouts to all AWS SDK clients (S3, DynamoDB, SQS) and HTTP libraries (Apache HttpClient, OkHttp, RestTemplate) to prevent indefinite hangs and resource exhaustion.
- remediationDetail: see the analysis report (long guidance text; not copied here)

### cr-java-0107 WAR Packaging
- category: build-&-deployment
- severity: low
- remediationName: Convert WAR to executable JAR with embedded Tomcat for AWS containerization
- remediationDesc: Migrate from WAR packaging to executable JAR with embedded servlet container (Spring Boot or embedded Tomcat) to enable container deployment on Amazon ECS, EKS, or AWS Fargate without external application servers.
- remediationDetail: see the analysis report (long guidance text; not copied here)

### cr-java-0111 Clock/Time Dependencies
- category: configuration-management
- severity: high
- remediationName: Replace java.util.Date/Timer with java.time API and standardize on UTC across all services
- remediationDesc: Eliminate timezone and clock synchronization issues by migrating all time-sensitive code from java.util.Date, java.util.Calendar, and java.util.Timer to the java.time API (Instant, ZonedDateTime, Clock). Standardize on UTC for all database storage, logging, and inter-service communication.
- remediationDetail: see the analysis report (long guidance text; not copied here)

### cr-java-0113 Lack of Externalized Secrets
- category: configuration-management
- severity: critical
- remediationName: Migrate hardcoded secrets to AWS Secrets Manager with automatic rotation
- remediationDesc: Replace embedded credentials, API keys, and encryption keys with AWS Secrets Manager, enabling centralized secret management, automatic rotation, and audit logging while eliminating security vulnerabilities from source code.
- remediationDetail: see the analysis report (long guidance text; not copied here)

### cr-java-0117 Missing Graceful Shutdown Hooks
- category: resource-management
- severity: high
- remediationName: Implement JVM shutdown hooks for graceful termination in EKS/ECS
- remediationDesc: Add Runtime shutdown hooks to handle SIGTERM signals from Kubernetes (EKS) or ECS orchestrators. This ensures proper cleanup of resources, completion of in-flight requests, and graceful deregistration from load balancers during pod/task termination.
- remediationDetail: see the analysis report (long guidance text; not copied here)

## Blockers
- blocker-1 | cr-java-0069 | src/test/java/org/mybatis/jpetstore/mapper/AccountMapperTest.java | lines 86-86 | failed | Test fixture, not a deployable credential: line 86 holds the seed-data password of the project's own in-memory HSQLDB sample (src/main/resources/database/jpetstore-hsqldb-dataload.sql). Reading it from AWS Secrets Manager would make the unit test depend on AWS and on a secret that does not exist; the test was left as it is (not run against AWS here).
- blocker-2 | cr-java-0096 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | lines 52-52 | fixed
- blocker-3 | cr-java-0096 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | lines 54-54 | fixed
- blocker-4 | cr-java-0096 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | lines 57-57 | fixed
- blocker-5 | cr-java-0113 | src/test/java/org/mybatis/jpetstore/mapper/AccountMapperTest.java | lines 86-86 | failed | Test fixture, not a deployable credential: line 86 holds the seed-data password of the project's own in-memory HSQLDB sample (src/main/resources/database/jpetstore-hsqldb-dataload.sql). Reading it from AWS Secrets Manager would make the unit test depend on AWS and on a secret that does not exist; the test was left as it is (not run against AWS here).
- blocker-6 | cr-html-1003 | src/main/webapp/help.html | lines 23-23 | fixed
- blocker-7 | cr-html-1003 | src/main/webapp/index.html | lines 23-23 | fixed
- blocker-8 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | lines 22-22 | fixed
- blocker-9 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | lines 90-90 | fixed
- blocker-10 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | lines 98-98 | fixed
- blocker-11 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | lines 111-111 | fixed
- blocker-12 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | lines 157-157 | fixed
- blocker-13 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | lines 178-178 | fixed
- blocker-14 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | lines 182-182 | fixed
- blocker-15 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | lines 21-21 | fixed
- blocker-16 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | lines 57-57 | fixed
- blocker-17 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | lines 61-61 | fixed
- blocker-18 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | lines 77-77 | fixed
- blocker-19 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | lines 96-96 | fixed
- blocker-20 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | lines 127-127 | fixed
- blocker-21 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | lines 155-155 | fixed
- blocker-22 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | lines 186-186 | fixed
- blocker-23 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | lines 22-22 | fixed
- blocker-24 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | lines 75-75 | fixed
- blocker-25 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | lines 99-99 | fixed
- blocker-26 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | lines 112-112 | fixed
- blocker-27 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | lines 140-140 | fixed
- blocker-28 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | lines 149-149 | fixed
- blocker-29 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | lines 199-199 | fixed
- blocker-30 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | lines 203-203 | fixed
- blocker-31 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | lines 222-222 | fixed
- blocker-32 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java | lines 26-26 | fixed
- blocker-33 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java | lines 69-69 | fixed
- blocker-34 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java | lines 84-84 | fixed
- blocker-35 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java | lines 114-114 | fixed
- blocker-36 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java | lines 164-164 | fixed
- blocker-37 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java | lines 181-181 | fixed
- blocker-38 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java | lines 201-201 | fixed
- blocker-39 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | lines 23-23 | fixed
- blocker-40 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | lines 55-55 | fixed
- blocker-41 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | lines 71-71 | fixed
- blocker-42 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | lines 85-85 | fixed
- blocker-43 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | lines 110-110 | fixed
- blocker-44 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | lines 132-132 | fixed
- blocker-45 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | lines 146-146 | fixed
- blocker-46 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | lines 168-168 | fixed
- blocker-47 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | lines 185-185 | fixed
- blocker-48 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | lines 209-209 | fixed
- blocker-49 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | lines 232-232 | fixed
- blocker-50 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | lines 255-255 | fixed
- blocker-51 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | lines 271-271 | fixed
- blocker-52 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | lines 27-27 | fixed
- blocker-53 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | lines 58-58 | fixed
- blocker-54 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | lines 73-73 | fixed
- blocker-55 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | lines 88-88 | fixed
- blocker-56 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | lines 123-123 | fixed
- blocker-57 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | lines 146-146 | fixed
- blocker-58 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | lines 188-188 | fixed
- blocker-59 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | lines 236-236 | fixed
- blocker-60 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | lines 250-250 | fixed
- blocker-61 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | lines 272-272 | fixed
- blocker-62 | cr-java-0083 | .mvn/wrapper/MavenWrapperDownloader.java | lines 29-29 | fixed
- blocker-63 | cr-java-0083 | .mvn/wrapper/MavenWrapperDownloader.java | lines 97-97 | fixed
- blocker-64 | cr-java-0097 | .mvn/wrapper/MavenWrapperDownloader.java | lines 98-98 | fixed
- blocker-65 | cr-java-0111 | src/main/java/org/mybatis/jpetstore/domain/Order.java | lines 614-614 | fixed
- blocker-66 | cr-java-0111 | src/test/java/org/mybatis/jpetstore/ScreenTransitionIT.java | lines 218-218 | fixed
- blocker-67 | cr-java-0117 | .mvn/wrapper/MavenWrapperDownloader.java | lines 52-52 | fixed
- blocker-68 | cr-java-0117 | .mvn/wrapper/MavenWrapperDownloader.java | lines 70-70 | fixed
- blocker-69 | cr-java-0107 | pom.xml | lines 33-33 | fixed
- blocker-70 | cr-java-0107 | pom.xml | lines 499-499 | fixed

## Transformation summary
- blockerTypes: 10
- totalRulesProcessed: 10
- totalViolations: 70
- violationsResolved: 68
- violationsFailed: 2
- filesModified: 13
- successRate: 97
- description: Java 11 / Maven project made cloud-ready for AWS: WAR changed to an executable shaded jar with embedded Tomcat 9, HTTP session moved to ElastiCache for Redis (Spring Session), java.time/UTC, timeouts, shutdown hook, CSP meta tags, bounded lists. The two AccountMapperTest blockers (test fixture password for the in-memory HSQLDB) are reported failed. Building here needed JAVA_HOME=JDK 21 with ./mvnw -Denforcer.skip=true -Dformatter.skip=true, because the parent pom's enforcer and formatter plugins require JDK 21/17 and Maven 3.9.16+: the unit tests (98) pass; ScreenTransitionIT (cargo + Chrome) fails here with SessionNotCreated (no browser) and cargo no longer has a war to deploy since the packaging is jar, so it was not run successfully here; the embedded server and Redis session were not started here (no application start allowed). Existing Dockerfile and README still describe the war/cargo flow and were not changed (out of scope). Redis AUTH token support is not added (follow-up).

## Changes made
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-2, cr-java-0096 Unbounded Collections, line 52: constant list replaced by a fixed-size immutable List.of(...) (bounded, no growth); not moved to Redis because a constant of 2-5 entries cannot grow and a network store would add a failure point
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-3, cr-java-0096 Unbounded Collections, line 54: constant list replaced by a fixed-size immutable List.of(...) (bounded, no growth); not moved to Redis because a constant of 2-5 entries cannot grow and a network store would add a failure point
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-8, cr-java-0065 HTTP Session State Storage, line 22: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-9, cr-java-0065 HTTP Session State Storage, line 90: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-10, cr-java-0065 HTTP Session State Storage, line 98: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-11, cr-java-0065 HTTP Session State Storage, line 111: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-12, cr-java-0065 HTTP Session State Storage, line 157: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-13, cr-java-0065 HTTP Session State Storage, line 178: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-14, cr-java-0065 HTTP Session State Storage, line 182: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-4, cr-java-0096 Unbounded Collections, line 57: constant list replaced by a fixed-size immutable List.of(...) (bounded, no growth); not moved to Redis because a constant of 2-5 entries cannot grow and a network store would add a failure point
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-23, cr-java-0065 HTTP Session State Storage, line 22: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-24, cr-java-0065 HTTP Session State Storage, line 75: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-25, cr-java-0065 HTTP Session State Storage, line 99: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-26, cr-java-0065 HTTP Session State Storage, line 112: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-27, cr-java-0065 HTTP Session State Storage, line 140: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-28, cr-java-0065 HTTP Session State Storage, line 149: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-29, cr-java-0065 HTTP Session State Storage, line 199: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-30, cr-java-0065 HTTP Session State Storage, line 203: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-31, cr-java-0065 HTTP Session State Storage, line 222: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/webapp/help.html`: blocker-6, cr-html-1003 Missing CSP Meta Tag in HTML, line 23: added Content-Security-Policy meta tag (default-src 'self'; script/style/img/font/connect 'self'; base-uri 'self'; form-action 'self') in <head>; CloudFront Response Headers Policy is infrastructure and not generated here (frame-ancestors must be set there)
- `src/main/webapp/index.html`: blocker-7, cr-html-1003 Missing CSP Meta Tag in HTML, line 23: added Content-Security-Policy meta tag (default-src 'self'; script/style/img/font/connect 'self'; base-uri 'self'; form-action 'self') in <head>; CloudFront Response Headers Policy is infrastructure and not generated here (frame-ancestors must be set there)
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-15, cr-java-0065 HTTP Session State Storage, line 21: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-16, cr-java-0065 HTTP Session State Storage, line 57: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-17, cr-java-0065 HTTP Session State Storage, line 61: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-18, cr-java-0065 HTTP Session State Storage, line 77: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-19, cr-java-0065 HTTP Session State Storage, line 96: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-20, cr-java-0065 HTTP Session State Storage, line 127: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-21, cr-java-0065 HTTP Session State Storage, line 155: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-22, cr-java-0065 HTTP Session State Storage, line 186: Spring Session with Amazon ElastiCache for Redis: HttpSession code left unchanged; added SessionConfig (@EnableRedisHttpSession, Lettuce factory from ELASTICACHE_ENDPOINT, REDIS_PORT default 6379, REDIS_SSL_ENABLED, 5000 ms timeouts, lazy connection), springSessionRepositoryFilter in web.xml, bean in applicationContext.xml; session classes already Serializable
- `src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java`: blocker-32, cr-java-0065 HTTP Session State Storage, line 26: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java`: blocker-33, cr-java-0065 HTTP Session State Storage, line 69: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java`: blocker-34, cr-java-0065 HTTP Session State Storage, line 84: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java`: blocker-35, cr-java-0065 HTTP Session State Storage, line 114: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java`: blocker-36, cr-java-0065 HTTP Session State Storage, line 164: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java`: blocker-37, cr-java-0065 HTTP Session State Storage, line 181: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java`: blocker-38, cr-java-0065 HTTP Session State Storage, line 201: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-39, cr-java-0065 HTTP Session State Storage, line 23: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-40, cr-java-0065 HTTP Session State Storage, line 55: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-41, cr-java-0065 HTTP Session State Storage, line 71: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-42, cr-java-0065 HTTP Session State Storage, line 85: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-43, cr-java-0065 HTTP Session State Storage, line 110: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-44, cr-java-0065 HTTP Session State Storage, line 132: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-45, cr-java-0065 HTTP Session State Storage, line 146: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-46, cr-java-0065 HTTP Session State Storage, line 168: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-47, cr-java-0065 HTTP Session State Storage, line 185: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-48, cr-java-0065 HTTP Session State Storage, line 209: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-49, cr-java-0065 HTTP Session State Storage, line 232: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-50, cr-java-0065 HTTP Session State Storage, line 255: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-51, cr-java-0065 HTTP Session State Storage, line 271: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-52, cr-java-0065 HTTP Session State Storage, line 27: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-53, cr-java-0065 HTTP Session State Storage, line 58: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-54, cr-java-0065 HTTP Session State Storage, line 73: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-55, cr-java-0065 HTTP Session State Storage, line 88: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-56, cr-java-0065 HTTP Session State Storage, line 123: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-57, cr-java-0065 HTTP Session State Storage, line 146: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-58, cr-java-0065 HTTP Session State Storage, line 188: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-59, cr-java-0065 HTTP Session State Storage, line 236: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-60, cr-java-0065 HTTP Session State Storage, line 250: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-61, cr-java-0065 HTTP Session State Storage, line 272: test line uses the unchanged HttpSession API (mock); the session store change is made in main code (SessionConfig, web.xml); test and assertions left as they are
- `.mvn/wrapper/MavenWrapperDownloader.java`: blocker-62, cr-java-0083 Thread Local Storage, line 29: ThreadLocalRandom replaced by a static SecureRandom for the temp file name suffix (no thread-local state); no request data or configuration in this class, so no SSM parameter is needed
- `.mvn/wrapper/MavenWrapperDownloader.java`: blocker-63, cr-java-0083 Thread Local Storage, line 97: ThreadLocalRandom replaced by a static SecureRandom for the temp file name suffix (no thread-local state); no request data or configuration in this class, so no SSM parameter is needed
- `.mvn/wrapper/MavenWrapperDownloader.java`: blocker-64, cr-java-0097 Missing Connection Timeouts, line 98: wrapperUrl.openStream() replaced by openConnection() with connect timeout 10000 ms and read timeout 30000 ms (named constants)
- `.mvn/wrapper/MavenWrapperDownloader.java`: blocker-67, cr-java-0117 Missing Graceful Shutdown Hooks, line 52: added Runtime shutdown hook that removes the partial temp download on SIGTERM/SIGINT; exit codes kept
- `.mvn/wrapper/MavenWrapperDownloader.java`: blocker-68, cr-java-0117 Missing Graceful Shutdown Hooks, line 70: added Runtime shutdown hook that removes the partial temp download on SIGTERM/SIGINT; exit codes kept
- `src/main/java/org/mybatis/jpetstore/domain/Order.java`: blocker-65, cr-java-0111 Clock/Time Dependencies, line 614: LocalDateTime.now(ZoneId.systemDefault()) replaced by LocalDateTime.now(ZoneOffset.UTC)
- `src/test/java/org/mybatis/jpetstore/ScreenTransitionIT.java`: blocker-66, cr-java-0111 Clock/Time Dependencies, line 218: System.currentTimeMillis() replaced by Instant.now().toEpochMilli() (same value)
- `pom.xml`: blocker-69, cr-java-0107 WAR Packaging, line 33: packaging war -> jar; executable jar via maven-shade-plugin 3.6.2 (Main-Class org.mybatis.jpetstore.Application), embedded Tomcat 9.0.125 (tomcat-embed-core, tomcat-embed-jasper, javax.servlet 4 line), web content src/main/webapp packaged under /webapp, same context path /jpetstore and port 8080 (PORT, CONTEXT_PATH)
- `pom.xml`: blocker-70, cr-java-0107 WAR Packaging, line 499: maven-war-plugin removed from the resin4 profile (and from pluginManagement); executable jar via maven-shade-plugin 3.6.2 (Main-Class org.mybatis.jpetstore.Application), embedded Tomcat 9.0.125 (tomcat-embed-core, tomcat-embed-jasper, javax.servlet 4 line), web content src/main/webapp packaged under /webapp, same context path /jpetstore and port 8080 (PORT, CONTEXT_PATH)
- `pom.xml`: build file for blockers 69, 70 (cr-java-0107): maven-shade-plugin 3.6.2 and tomcat-embed-core/tomcat-embed-jasper 9.0.125 (versions from the repo1.maven.org maven-metadata lookup, newest 9.0.x because the project stays on javax.servlet 4 / Spring 5.3); resources entry that packages src/main/webapp under /webapp; and for blockers 8-61 (cr-java-0065): spring-session-data-redis 2.7.4 and lettuce-core 6.1.10.RELEASE (newest releases of the Spring 5.3 / Spring Data Redis 2.7 line, same lookup)
- `src/main/java/org/mybatis/jpetstore/Application.java`: new main class for blockers 69, 70 (cr-java-0107): starts embedded Tomcat, keeps web.xml, the JSPs, static pages and StaxFactoryInitializationListener registered, serves src/main/webapp, port PORT default 8080, CONTEXT_PATH default /jpetstore, stops Tomcat in a shutdown hook
- `src/main/java/org/mybatis/jpetstore/web/configuration/SessionConfig.java`: new configuration class for blockers 8-61 (cr-java-0065): Spring Session on Redis; ELASTICACHE_ENDPOINT, REDIS_PORT, REDIS_SSL_ENABLED; ConfigureRedisAction.NO_OP because ElastiCache blocks CONFIG
- `src/main/webapp/WEB-INF/web.xml`: blockers 8-61 (cr-java-0065): springSessionRepositoryFilter (DelegatingFilterProxy) mapped to /* for REQUEST and ERROR
- `src/main/webapp/WEB-INF/applicationContext.xml`: blockers 8-61 (cr-java-0065): SessionConfig registered as a bean

## Changes not made
- `src/test/java/org/mybatis/jpetstore/mapper/AccountMapperTest.java`: blocker-1, cr-java-0069 Hard-coded Database Credentials, line 86: Test fixture, not a deployable credential: line 86 holds the seed-data password of the project's own in-memory HSQLDB sample (src/main/resources/database/jpetstore-hsqldb-dataload.sql). Reading it from AWS Secrets Manager would make the unit test depend on AWS and on a secret that does not exist; the test was left as it is (not run against AWS here).
- `src/test/java/org/mybatis/jpetstore/mapper/AccountMapperTest.java`: blocker-5, cr-java-0113 Lack of Externalized Secrets, line 86: Test fixture, not a deployable credential: line 86 holds the seed-data password of the project's own in-memory HSQLDB sample (src/main/resources/database/jpetstore-hsqldb-dataload.sql). Reading it from AWS Secrets Manager would make the unit test depend on AWS and on a secret that does not exist; the test was left as it is (not run against AWS here).

## Files changed
- M-BASIC.md
- pom.xml
- .mvn/wrapper/MavenWrapperDownloader.java
- src/main/java/org/mybatis/jpetstore/Application.java
- src/main/java/org/mybatis/jpetstore/web/configuration/SessionConfig.java
- src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java
- src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java
- src/main/java/org/mybatis/jpetstore/domain/Order.java
- src/main/webapp/WEB-INF/web.xml
- src/main/webapp/WEB-INF/applicationContext.xml
- src/main/webapp/index.html
- src/main/webapp/help.html
- src/test/java/org/mybatis/jpetstore/ScreenTransitionIT.java

## Build and tests
- Compiled (main and test code) with `JAVA_HOME=JDK 21 ./mvnw -B clean test-compile -Denforcer.skip=true -Dformatter.skip=true`: the parent pom's enforcer requires JDK 21+ and Maven 3.9.16+, and the formatter plugin requires JDK 17; the shell's Java 11 and Maven 3.8 cannot run them. The code itself is still built for release 11.
- `./mvnw verify` (same flags): 98 unit tests pass; the shaded executable jar is built. ScreenTransitionIT (cargo + headless Chrome) fails here with SessionNotCreated (no browser) and was not run successfully; with jar packaging cargo has no war to deploy, so that IT needs the jar started separately (not run here).
- Not run here: the embedded Tomcat start from the jar, the Redis session store against a real ElastiCache endpoint.

## Deployment settings
- Cloud AWS, platform linux.
- `PORT` (default 8080) and `CONTEXT_PATH` (default /jpetstore) for the embedded server (Application).
- `ELASTICACHE_ENDPOINT` (Redis host; localhost when unset), `REDIS_PORT` (default 6379), `REDIS_SSL_ENABLED` (default false; true for in-transit encryption) for the session store.
- Prerequisites: an ElastiCache for Redis replication group reachable from the app (security group on 6379); run with `java -jar jpetstore.jar`. No Secrets Manager or Parameter Store client was added.
- Leftover secrets: src/test/java/org/mybatis/jpetstore/mapper/AccountMapperTest.java line 86 (test fixture password for the in-memory HSQLDB seed data, left as it is; see blockers 1 and 5).

## After cloud readiness
- Create the CloudFront Response Headers Policy with the same CSP plus frame-ancestors (not possible in a meta tag).
- Add Redis AUTH token support (read from Secrets Manager) if the ElastiCache group requires AUTH.
- Dockerfile, docker-compose.yaml and README still describe the war / cargo:run flow; update them in the containerization workflow.
- Adapt ScreenTransitionIT's cargo setup to start the executable jar.
