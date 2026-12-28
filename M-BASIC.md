# M-BASIC: cloud readiness record

## Job

- Application regression2app, component regression2app
- Stack Java, build tool Maven, Java 11
- Cloud AWS, platform linux

## Analysis summary

- rulesFound: 10
- rules: 10
- blockers: 70

## Rules

### cr-html-1003 - Missing CSP Meta Tag in HTML

- category: security-&-cloud-compliance
- severity: high
- remediationName: Add CSP Meta Tag and Enforce via AWS CloudFront Response Headers Policy
- remediationDesc: Add a Content-Security-Policy meta tag to all HTML documents and enforce CSP at the edge using AWS CloudFront Response Headers Policies for consistent, centralized enforcement.
- remediationDetail:

  > **Root Cause:** Without a Content-Security-Policy, browsers allow unrestricted resource loading, enabling XSS attacks, data injection, and clickjacking. HTML files missing the CSP meta tag fail SOC2 compliance checks and cloud security audits. CloudFront Response Headers Policies provide centralized CSP enforcement at the CDN edge, complementing inline meta tags.
  > 
  > **Step-by-step Migration:**
  > 1. Add a `<meta http-equiv='Content-Security-Policy'>` tag to the `<head>` of every HTML file.
  > 2. Define a strict CSP policy: start with `default-src 'self'` and progressively add required source exceptions.
  > 3. Use CSP Report-Only mode first (`Content-Security-Policy-Report-Only`) to identify violations before enforcing.
  > 4. Create an AWS CloudFront Response Headers Policy with your CSP value for edge-level enforcement.
  > 5. Associate the Response Headers Policy with your CloudFront distribution's cache behavior.
  > 6. Set up a CSP violation reporting endpoint using an API Gateway + Lambda function.
  > 7. Regularly audit and tighten the policy using browser developer tools and violation reports.
  > 
  > **Before:**
  > ```html
  > <!DOCTYPE html>
  > <html lang='en'>
  > <head>
  >   <!-- No CSP meta tag -->
  >   <meta charset='UTF-8'>
  >   <meta name='viewport' content='width=device-width, initial-scale=1.0'>
  >   <title>My App</title>
  >   <script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script>
  > </head>
  > <body>
  >   <h1>Hello World</h1>
  > </body>
  > </html>
  > ```
  > 
  > **After:**
  > ```html
  > <!DOCTYPE html>
  > <html lang='en'>
  > <head>
  >   <!-- CSP meta tag added - defense-in-depth alongside CloudFront header -->
  >   <meta charset='UTF-8'>
  >   <meta name='viewport' content='width=device-width, initial-scale=1.0'>
  >   <meta http-equiv='Content-Security-Policy'
  >     content="default-src 'self';
  >              script-src 'self' https://cdn.jsdelivr.net;
  >              style-src 'self' https://cdn.jsdelivr.net 'unsafe-inline';
  >              img-src 'self' data: https:;
  >              font-src 'self' https://fonts.gstatic.com;
  >              connect-src 'self' https://api.myapp.com;
  >              frame-ancestors 'none';
  >              base-uri 'self';
  >              form-action 'self';
  >              upgrade-insecure-requests;
  >              report-uri https://csp-reports.myapp.com/collect">
  >   <title>My App</title>
  >   <script
  >     src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'
  >     integrity='sha384-ENjdO4Dr2bkBIFxQpeoTz1HIcje39Wm4jDKdf19U8gI4ddQ3GYNS7NTKfAdVzdl'
  >     crossorigin='anonymous'></script>
  > </head>
  > <body>
  >   <h1>Hello World</h1>
  > </body>
  > </html>
  > ```
  > 
  > **AWS CloudFront Response Headers Policy (CloudFormation):**
  > ```yaml
  > AWSTemplateFormatVersion: '2010-09-09'
  > Resources:
  >   CSPResponseHeadersPolicy:
  >     Type: AWS::CloudFront::ResponseHeadersPolicy
  >     Properties:
  >       ResponseHeadersPolicyConfig:
  >         Name: MyAppCSPPolicy
  >         SecurityHeadersConfig:
  >           ContentSecurityPolicy:
  >             ContentSecurityPolicy: "default-src 'self'; script-src 'self' https://cdn.jsdelivr.net; style-src 'self' https://cdn.jsdelivr.net 'unsafe-inline'; img-src 'self' data: https:; frame-ancestors 'none'; base-uri 'self'; form-action 'self'; upgrade-insecure-requests"
  >             Override: true
  >           StrictTransportSecurity:
  >             AccessControlMaxAgeSec: 31536000
  >             IncludeSubdomains: true
  >             Preload: true
  >             Override: true
  >           XContentTypeOptions:
  >             Override: true
  >           XFrameOptions:
  >             FrameOption: DENY
  >             Override: true
  >           XSSProtection:
  >             ModeBlock: true
  >             Protection: true
  >             Override: true
  > 
  >   MyCloudFrontDistribution:
  >     Type: AWS::CloudFront::Distribution
  >     Properties:
  >       DistributionConfig:
  >         DefaultCacheBehavior:
  >           ResponseHeadersPolicyId: !Ref CSPResponseHeadersPolicy
  >           ViewerProtocolPolicy: redirect-to-https
  > ```
  > 
  > **Pitfalls:**
  > - CSP meta tags do not support `frame-ancestors` directive; this must be set via HTTP response headers (CloudFront policy).
  > - Starting with an overly strict policy will break your application; always use Report-Only mode first to identify violations.
  > - `'unsafe-inline'` and `'unsafe-eval'` in script-src defeat much of CSP's protection; refactor inline scripts to external files.
  > - CloudFront Response Headers Policies override meta tag CSP if both are present; ensure they are consistent.

### cr-java-0065 - HTTP Session State Storage

- category: state-management-&-session-issues
- severity: high
- remediationName: Replace HTTP session storage with Amazon ElastiCache for Redis
- remediationDesc: Migrate all HTTP session state to Amazon ElastiCache for Redis using Spring Session, enabling stateless application instances with centralized, distributed session management.
- remediationDetail:

  > HTTP session objects (HttpSession) store state in server memory, creating sticky sessions that bind users to specific instances. When an instance terminates or traffic is redistributed, session data is lost. This prevents autoscaling, zero-downtime deployments, and multi-region failover. In cloud environments, ephemeral compute resources make in-memory sessions unsuitable for production workloads.
  > 
  > Amazon ElastiCache for Redis provides sub-millisecond latency, automatic failover, and cluster-mode scaling. Spring Session transparently externalizes session data to Redis, requiring minimal code changes while enabling true stateless architecture.
  > 
  > ---
  > ### Step 1: Add Spring Session Redis dependencies
  > 
  > **Maven (pom.xml):**
  > ```xml
  > <dependency>
  >     <groupId>org.springframework.session</groupId>
  >     <artifactId>spring-session-data-redis</artifactId>
  >     <version>3.2.0</version>
  > </dependency>
  > <dependency>
  >     <groupId>io.lettuce</groupId>
  >     <artifactId>lettuce-core</artifactId>
  >     <version>6.3.1.RELEASE</version>
  > </dependency>
  > ```
  > 
  > **Gradle (build.gradle):**
  > ```gradle
  > implementation 'org.springframework.session:spring-session-data-redis:3.2.0'
  > implementation 'io.lettuce:lettuce-core:6.3.1.RELEASE'
  > ```
  > 
  > ---
  > ### Step 2: Configure Spring Session to use Redis
  > 
  > **application.yml:**
  > ```yaml
  > spring:
  >   session:
  >     store-type: redis
  >     timeout: 1800s  # 30 minutes
  >     redis:
  >       namespace: spring:session
  >       flush-mode: on_save
  >   data:
  >     redis:
  >       host: ${ELASTICACHE_ENDPOINT}
  >       port: 6379
  >       password: ${REDIS_PASSWORD}
  >       ssl:
  >         enabled: true
  >       lettuce:
  >         pool:
  >           max-active: 20
  >           max-idle: 10
  >           min-idle: 5
  > ```
  > 
  > **Java Configuration:**
  > ```java
  > import org.springframework.context.annotation.Bean;
  > import org.springframework.context.annotation.Configuration;
  > import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;
  > import org.springframework.data.redis.connection.RedisConnectionFactory;
  > import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
  > 
  > @Configuration
  > @EnableRedisHttpSession(maxInactiveIntervalInSeconds = 1800)
  > public class SessionConfig {
  >     
  >     @Bean
  >     public RedisConnectionFactory redisConnectionFactory() {
  >         return new LettuceConnectionFactory(
  >             System.getenv("ELASTICACHE_ENDPOINT"),
  >             6379
  >         );
  >     }
  > }
  > ```
  > 
  > ---
  > ### Step 3: Migrate session access patterns
  > 
  > **Before:**
  > ```java
  > @Controller
  > public class UserController {
  >     
  >     @PostMapping("/login")
  >     public String login(HttpSession session, @RequestParam String username) {
  >         User user = userService.authenticate(username);
  >         session.setAttribute("userId", user.getId());
  >         session.setAttribute("userName", user.getName());
  >         session.setAttribute("permissions", user.getPermissions());
  >         return "redirect:/dashboard";
  >     }
  >     
  >     @GetMapping("/dashboard")
  >     public String dashboard(HttpSession session, Model model) {
  >         Long userId = (Long) session.getAttribute("userId");
  >         String userName = (String) session.getAttribute("userName");
  >         model.addAttribute("user", userName);
  >         return "dashboard";
  >     }
  >     
  >     @PostMapping("/logout")
  >     public String logout(HttpSession session) {
  >         session.invalidate();
  >         return "redirect:/login";
  >     }
  > }
  > ```
  > 
  > **After (using Spring Session Redis - code remains identical):**
  > ```java
  > // AWS SDK for Java v2: software.amazon.awssdk:elasticache:2.20.0
  > // Spring Session: org.springframework.session:spring-session-data-redis:3.2.0
  > // Lettuce: io.lettuce:lettuce-core:6.3.1.RELEASE
  > 
  > @Controller
  > public class UserController {
  >     
  >     @PostMapping("/login")
  >     public String login(HttpSession session, @RequestParam String username) {
  >         // Spring Session automatically stores in Redis
  >         User user = userService.authenticate(username);
  >         session.setAttribute("userId", user.getId());
  >         session.setAttribute("userName", user.getName());
  >         session.setAttribute("permissions", user.getPermissions());
  >         return "redirect:/dashboard";
  >     }
  >     
  >     @GetMapping("/dashboard")
  >     public String dashboard(HttpSession session, Model model) {
  >         // Retrieved transparently from Redis across any instance
  >         Long userId = (Long) session.getAttribute("userId");
  >         String userName = (String) session.getAttribute("userName");
  >         model.addAttribute("user", userName);
  >         return "dashboard";
  >     }
  >     
  >     @PostMapping("/logout")
  >     public String logout(HttpSession session) {
  >         // Invalidation propagates to Redis immediately
  >         session.invalidate();
  >         return "redirect:/login";
  >     }
  > }
  > ```
  > 
  > ---
  > ### Step 4: Provision ElastiCache Redis cluster
  > 
  > **Terraform (infrastructure/elasticache.tf):**
  > ```hcl
  > resource "aws_elasticache_replication_group" "session_store" {
  >   replication_group_id       = "app-session-redis"
  >   replication_group_description = "Session storage for stateless application"
  >   engine                     = "redis"
  >   engine_version             = "7.0"
  >   node_type                  = "cache.r6g.large"
  >   num_cache_clusters         = 2
  >   parameter_group_name       = "default.redis7"
  >   port                       = 6379
  >   subnet_group_name          = aws_elasticache_subnet_group.main.name
  >   security_group_ids         = [aws_security_group.redis.id]
  >   automatic_failover_enabled = true
  >   at_rest_encryption_enabled = true
  >   transit_encryption_enabled = true
  >   auth_token                 = var.redis_auth_token
  >   snapshot_retention_limit   = 5
  >   snapshot_window            = "03:00-05:00"
  >   maintenance_window         = "sun:05:00-sun:07:00"
  > 
  >   tags = {
  >     Name        = "session-redis"
  >     Environment = "production"
  >   }
  > }
  > 
  > resource "aws_security_group" "redis" {
  >   name   = "elasticache-redis-sg"
  >   vpc_id = var.vpc_id
  > 
  >   ingress {
  >     from_port       = 6379
  >     to_port         = 6379
  >     protocol        = "tcp"
  >     security_groups = [var.app_security_group_id]
  >   }
  > }
  > ```
  > 
  > ---
  > ### Step 5: Configure environment variables
  > 
  > **ECS Task Definition:**
  > ```json
  > {
  >   "containerDefinitions": [
  >     {
  >       "name": "app",
  >       "environment": [
  >         {
  >           "name": "ELASTICACHE_ENDPOINT",
  >           "value": "app-session-redis.abc123.ng.0001.use1.cache.amazonaws.com"
  >         }
  >       ],
  >       "secrets": [
  >         {
  >           "name": "REDIS_PASSWORD",
  >           "valueFrom": "arn:aws:secretsmanager:us-east-1:123456789012:secret:redis-auth-token"
  >         }
  >       ]
  >     }
  >   ]
  > }
  > ```
  > 
  > ---
  > ### Step 6: Test session persistence across instances
  > 
  > **Integration test:**
  > ```java
  > @SpringBootTest
  > @AutoConfigureMockMvc
  > class SessionPersistenceTest {
  > 
  >     @Autowired
  >     private MockMvc mockMvc;
  > 
  >     @Test
  >     void sessionDataPersistsAcrossRequests() throws Exception {
  >         MvcResult result = mockMvc.perform(post("/login")
  >                 .param("username", "testuser"))
  >             .andExpect(status().is3xxRedirection())
  >             .andReturn();
  > 
  >         String sessionId = result.getResponse().getCookie("SESSION").getValue();
  > 
  >         // Simulate request to different instance
  >         mockMvc.perform(get("/dashboard")
  >                 .cookie(new Cookie("SESSION", sessionId)))
  >             .andExpect(status().isOk())
  >             .andExpect(model().attributeExists("user"));
  >     }
  > }
  > ```
  > 
  > ---
  > ### Common Pitfalls:
  > 
  > 1. **Serialization failures:** Ensure all session objects implement `Serializable`. Non-serializable objects cause runtime exceptions.
  > 
  > 2. **Large session payloads:** Redis has memory limits. Store only essential data (user ID, roles). Retrieve full objects from database on demand.
  > 
  > 3. **Session timeout misalignment:** Sync Redis TTL (`maxInactiveIntervalInSeconds`) with application session timeout to prevent premature expiration.
  > 
  > 4. **Network latency:** Place ElastiCache in the same VPC and availability zones as compute resources. Cross-region Redis adds 50-200ms latency.
  > 
  > 5. **Connection pooling:** Configure Lettuce connection pool to match peak concurrent users. Default pool size (8) is insufficient for high-traffic applications.
  > 
  > 6. **AUTH token rotation:** Store Redis AUTH token in AWS Secrets Manager. Enable automatic rotation every 90 days without application downtime.
  > 
  > 7. **Cluster mode:** For >500k sessions, enable Redis Cluster mode with multiple shards. Update configuration to use `RedisClusterConfiguration`.
  > 
  > ---
  > ### Validation Checklist:
  > - [ ] All `HttpSession` usage remains unchanged in code
  > - [ ] Spring Session dependency added and `@EnableRedisHttpSession` configured
  > - [ ] ElastiCache endpoint injected via environment variables
  > - [ ] Security group allows traffic from ECS/EKS to Redis port 6379
  > - [ ] Session data survives instance termination and load balancer redistribution
  > - [ ] Redis AUTH token stored in Secrets Manager
  > - [ ] CloudWatch alarms configured for `EngineCPUUtilization` and `DatabaseMemoryUsagePercentage`

### cr-java-0069 - Hard-coded Database Credentials

- category: configuration-management
- severity: critical
- remediationName: Replace hard-coded database credentials with AWS Secrets Manager
- remediationDesc: Eliminate hard-coded database credentials by migrating to AWS Secrets Manager for centralized, encrypted secret storage with automatic rotation support.
- remediationDetail:

  > Hard-coded database credentials embedded in source code (e.g., `jdbc:mysql://host:3306/db?user=admin&password=P@ssw0rd`) create critical security vulnerabilities. Credentials become visible in version control history, compiled artifacts, container images, and deployment logs. This violates the principle of least privilege, prevents credential rotation, and exposes secrets to unauthorized access. In cloud environments, credentials must be externalized, encrypted at rest, auditable, and rotatable without code changes.
  > 
  > AWS Secrets Manager provides centralized secret storage with automatic rotation, encryption using AWS KMS, fine-grained IAM access control, and audit logging via CloudTrail. By migrating to Secrets Manager, applications retrieve credentials dynamically at runtime, ensuring secrets never appear in code or configuration files.
  > 
  > ---
  > ### Step 1: Identify all hard-coded credentials
  > Search the codebase for these patterns:
  > - JDBC connection strings: `jdbc:mysql://...?user=...&password=...`
  > - `DriverManager.getConnection(url, username, password)`
  > - Spring DataSource beans with hard-coded values
  > - Properties files with `db.username`, `db.password`
  > - Environment variable defaults: `System.getenv().getOrDefault("DB_PASS", "admin123")`
  > 
  > ---
  > ### Step 2: Store credentials in AWS Secrets Manager
  > 
  > **Create secret via AWS CLI:**
  > ```bash
  > aws secretsmanager create-secret \
  >   --name prod/myapp/db-credentials \
  >   --description "RDS PostgreSQL credentials for production" \
  >   --secret-string '{
  >     "username": "dbadmin",
  >     "password": "GeneratedSecurePassword123!",
  >     "host": "mydb.cluster-xyz.us-east-1.rds.amazonaws.com",
  >     "port": 5432,
  >     "database": "production_db"
  >   }' \
  >   --region us-east-1
  > ```
  > 
  > ---
  > ### Step 3: Add AWS SDK dependency
  > 
  > **Maven (pom.xml):**
  > ```xml
  > <dependency>
  >   <groupId>software.amazon.awssdk</groupId>
  >   <artifactId>secretsmanager</artifactId>
  >   <version>2.20.26</version>
  > </dependency>
  > <dependency>
  >   <groupId>com.fasterxml.jackson.core</groupId>
  >   <artifactId>jackson-databind</artifactId>
  >   <version>2.15.2</version>
  > </dependency>
  > ```
  > 
  > **Gradle (build.gradle):**
  > ```groovy
  > implementation 'software.amazon.awssdk:secretsmanager:2.20.26'
  > implementation 'com.fasterxml.jackson.core:jackson-databind:2.15.2'
  > ```
  > 
  > ---
  > ### Step 4: Replace hard-coded credentials with dynamic retrieval
  > 
  > **Before (Hard-coded):**
  > ```java
  > public class DatabaseConfig {
  >     private static final String DB_URL = "jdbc:postgresql://mydb.example.com:5432/production_db";
  >     private static final String DB_USER = "dbadmin";
  >     private static final String DB_PASSWORD = "P@ssw0rd123!";
  > 
  >     public Connection getConnection() throws SQLException {
  >         return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
  >     }
  > }
  > ```
  > 
  > **After (AWS Secrets Manager with AWS SDK for Java v2):**
  > ```java
  > import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
  > import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
  > import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;
  > import com.fasterxml.jackson.databind.JsonNode;
  > import com.fasterxml.jackson.databind.ObjectMapper;
  > import java.sql.Connection;
  > import java.sql.DriverManager;
  > import java.sql.SQLException;
  > 
  > public class DatabaseConfig {
  >     private static final String SECRET_NAME = System.getenv("DB_SECRET_NAME"); // "prod/myapp/db-credentials"
  >     private static final SecretsManagerClient secretsClient = SecretsManagerClient.builder().build();
  >     private static final ObjectMapper objectMapper = new ObjectMapper();
  > 
  >     private JsonNode cachedSecret;
  >     private long lastFetchTime = 0;
  >     private static final long CACHE_TTL_MS = 300_000; // 5 minutes
  > 
  >     private JsonNode getSecret() {
  >         long now = System.currentTimeMillis();
  >         if (cachedSecret == null || (now - lastFetchTime) > CACHE_TTL_MS) {
  >             GetSecretValueRequest request = GetSecretValueRequest.builder()
  >                 .secretId(SECRET_NAME)
  >                 .build();
  >             
  >             GetSecretValueResponse response = secretsClient.getSecretValue(request);
  >             try {
  >                 cachedSecret = objectMapper.readTree(response.secretString());
  >                 lastFetchTime = now;
  >             } catch (Exception e) {
  >                 throw new RuntimeException("Failed to parse secret JSON", e);
  >             }
  >         }
  >         return cachedSecret;
  >     }
  > 
  >     public Connection getConnection() throws SQLException {
  >         JsonNode secret = getSecret();
  >         String host = secret.get("host").asText();
  >         int port = secret.get("port").asInt();
  >         String database = secret.get("database").asText();
  >         String username = secret.get("username").asText();
  >         String password = secret.get("password").asText();
  >         
  >         String jdbcUrl = String.format("jdbc:postgresql://%s:%d/%s", host, port, database);
  >         return DriverManager.getConnection(jdbcUrl, username, password);
  >     }
  > }
  > ```
  > 
  > ---
  > ### Step 5: Configure IAM permissions
  > 
  > **IAM Policy (attach to ECS task role, EC2 instance profile, or Lambda execution role):**
  > ```json
  > {
  >   "Version": "2012-10-17",
  >   "Statement": [
  >     {
  >       "Effect": "Allow",
  >       "Action": [
  >         "secretsmanager:GetSecretValue",
  >         "secretsmanager:DescribeSecret"
  >       ],
  >       "Resource": "arn:aws:secretsmanager:us-east-1:123456789012:secret:prod/myapp/db-credentials-*"
  >     },
  >     {
  >       "Effect": "Allow",
  >       "Action": "kms:Decrypt",
  >       "Resource": "arn:aws:kms:us-east-1:123456789012:key/abc-def-ghi",
  >       "Condition": {
  >         "StringEquals": {
  >           "kms:ViaService": "secretsmanager.us-east-1.amazonaws.com"
  >         }
  >       }
  >     }
  >   ]
  > }
  > ```
  > 
  > ---
  > ### Step 6: Update deployment configuration
  > 
  > **ECS Task Definition (Fargate):**
  > ```json
  > {
  >   "family": "myapp-task",
  >   "taskRoleArn": "arn:aws:iam::123456789012:role/MyAppTaskRole",
  >   "containerDefinitions": [
  >     {
  >       "name": "app",
  >       "image": "myapp:latest",
  >       "environment": [
  >         {
  >           "name": "DB_SECRET_NAME",
  >           "value": "prod/myapp/db-credentials"
  >         }
  >       ]
  >     }
  >   ]
  > }
  > ```
  > 
  > ---
  > ### Common Pitfalls:
  > 1. **No caching**: Fetching secrets on every connection causes latency and API throttling. Implement TTL-based caching (5-15 minutes).
  > 2. **Missing KMS permissions**: Secrets Manager uses KMS for encryption. Ensure `kms:Decrypt` is granted for the CMK.
  > 3. **Hardcoded secret names**: Use environment variables for secret names to support multiple environments.
  > 4. **Logging secrets**: Never log secret values. Redact credentials in exception messages.
  > 5. **No rotation strategy**: Enable automatic rotation in Secrets Manager for RDS/Aurora databases.
  > 6. **Region mismatch**: Ensure Secrets Manager client uses the same region as the secret.
  > 
  > ---
  > ### Validation:
  > - Remove all hard-coded credentials from source code
  > - Verify IAM role has `secretsmanager:GetSecretValue` permission
  > - Test connection in dev/staging before production
  > - Enable CloudTrail logging to audit secret access
  > - Configure secret rotation policy (30-90 days)

### cr-java-0083 - Thread Local Storage

- category: threading-&-concurrency
- severity: high
- remediationName: Replace ThreadLocal with request-scoped beans and AWS Systems Manager Parameter Store for configuration
- remediationDesc: Eliminate ThreadLocal variables by migrating to Spring request-scoped beans for request data and AWS Systems Manager Parameter Store for configuration, preventing memory leaks and data corruption in thread-pooled environments.
- remediationDetail:

  > ThreadLocal variables store data per thread, creating a 1:1 mapping between thread and data. In traditional application servers, this pattern worked because each request often received a dedicated thread. However, in modern cloud environments (AWS ECS, EKS, Lambda, Elastic Beanstalk), application servers use thread pools where threads are recycled across multiple requests. When a ThreadLocal variable is not explicitly cleared, residual data from a previous request persists and leaks into subsequent requests handled by the same thread, causing:
  > 
  > 1. **Memory leaks**: ThreadLocal data remains in heap memory even after request completion, growing unbounded as threads accumulate stale references
  > 2. **Data corruption**: User A's data (authentication token, session info, tenant ID) may be exposed to User B if the thread is reused
  > 3. **Unpredictable behavior**: Race conditions and non-deterministic failures across horizontal scaling
  > 
  > In containerized and serverless environments, these issues are amplified because container orchestration (ECS/EKS) frequently scales pods up/down, and Lambda execution contexts are reused across invocations.
  > 
  > ---
  > ### Step 1: Identify all ThreadLocal usage patterns
  > 
  > Search the codebase for:
  > - `ThreadLocal<T>` declarations
  > - `ThreadLocal.withInitial(...)`
  > - `.get()` and `.set()` calls on ThreadLocal variables
  > - Common patterns: storing user context, request IDs, security principals, database connections
  > 
  > **Example legacy patterns:**
  > ```java
  > public class UserContextHolder {
  >     private static final ThreadLocal<UserContext> userContext = new ThreadLocal<>();
  >     
  >     public static void setUserContext(UserContext context) {
  >         userContext.set(context);
  >     }
  >     
  >     public static UserContext getUserContext() {
  >         return userContext.get();
  >     }
  > }
  > ```
  > 
  > ---
  > ### Step 2: Replace with Spring request-scoped beans for request data
  > 
  > **Before:**
  > ```java
  > // Legacy ThreadLocal pattern
  > public class RequestContextHolder {
  >     private static final ThreadLocal<RequestContext> context = new ThreadLocal<>();
  >     
  >     public static void setContext(String userId, String tenantId) {
  >         RequestContext ctx = new RequestContext();
  >         ctx.setUserId(userId);
  >         ctx.setTenantId(tenantId);
  >         context.set(ctx);
  >     }
  >     
  >     public static String getUserId() {
  >         return context.get().getUserId();
  >     }
  > }
  > 
  > @RestController
  > public class OrderController {
  >     @PostMapping("/orders")
  >     public Order createOrder(@RequestBody OrderRequest req) {
  >         RequestContextHolder.setContext(req.getUserId(), req.getTenantId());
  >         // Business logic uses RequestContextHolder.getUserId()
  >         return orderService.createOrder(req);
  >     }
  > }
  > ```
  > 
  > **After:**
  > ```java
  > // Add to pom.xml:
  > // <dependency>
  > //   <groupId>org.springframework.boot</groupId>
  > //   <artifactId>spring-boot-starter-web</artifactId>
  > // </dependency>
  > // <dependency>
  > //   <groupId>software.amazon.awssdk</groupId>
  > //   <artifactId>ssm</artifactId>
  > //   <version>2.20.26</version>
  > // </dependency>
  > 
  > import org.springframework.context.annotation.Scope;
  > import org.springframework.context.annotation.ScopedProxyMode;
  > import org.springframework.stereotype.Component;
  > import org.springframework.web.context.WebApplicationContext;
  > 
  > @Component
  > @Scope(value = WebApplicationContext.SCOPE_REQUEST, proxyMode = ScopedProxyMode.TARGET_CLASS)
  > public class RequestContext {
  >     private String userId;
  >     private String tenantId;
  >     private String requestId;
  >     
  >     // Getters and setters
  >     public String getUserId() { return userId; }
  >     public void setUserId(String userId) { this.userId = userId; }
  >     public String getTenantId() { return tenantId; }
  >     public void setTenantId(String tenantId) { this.tenantId = tenantId; }
  > }
  > 
  > @RestController
  > public class OrderController {
  >     private final RequestContext requestContext;
  >     private final OrderService orderService;
  >     
  >     public OrderController(RequestContext requestContext, OrderService orderService) {
  >         this.requestContext = requestContext;
  >         this.orderService = orderService;
  >     }
  >     
  >     @PostMapping("/orders")
  >     public Order createOrder(@RequestBody OrderRequest req) {
  >         requestContext.setUserId(req.getUserId());
  >         requestContext.setTenantId(req.getTenantId());
  >         return orderService.createOrder(req);
  >     }
  > }
  > 
  > @Service
  > public class OrderService {
  >     private final RequestContext requestContext;
  >     
  >     public OrderService(RequestContext requestContext) {
  >         this.requestContext = requestContext;
  >     }
  >     
  >     public Order createOrder(OrderRequest req) {
  >         String userId = requestContext.getUserId(); // No static access
  >         // Business logic
  >     }
  > }
  > ```
  > 
  > ---
  > ### Step 3: Migrate configuration data to AWS Systems Manager Parameter Store
  > 
  > For ThreadLocal variables storing configuration (feature flags, environment settings), migrate to Parameter Store:
  > 
  > **Before:**
  > ```java
  > public class ConfigHolder {
  >     private static final ThreadLocal<Properties> config = ThreadLocal.withInitial(() -> {
  >         Properties props = new Properties();
  >         props.setProperty("feature.new-checkout", "true");
  >         return props;
  >     });
  >     
  >     public static String getConfig(String key) {
  >         return config.get().getProperty(key);
  >     }
  > }
  > ```
  > 
  > **After:**
  > ```java
  > import software.amazon.awssdk.services.ssm.SsmClient;
  > import software.amazon.awssdk.services.ssm.model.GetParameterRequest;
  > import software.amazon.awssdk.services.ssm.model.GetParameterResponse;
  > import org.springframework.cache.annotation.Cacheable;
  > import org.springframework.stereotype.Service;
  > 
  > @Service
  > public class ConfigService {
  >     private final SsmClient ssmClient;
  >     
  >     public ConfigService() {
  >         this.ssmClient = SsmClient.builder().build();
  >     }
  >     
  >     @Cacheable(value = "config", key = "#parameterName")
  >     public String getParameter(String parameterName) {
  >         GetParameterRequest request = GetParameterRequest.builder()
  >             .name(parameterName)
  >             .withDecryption(true)
  >             .build();
  >         
  >         GetParameterResponse response = ssmClient.getParameter(request);
  >         return response.parameter().value();
  >     }
  >     
  >     public boolean isFeatureEnabled(String featureName) {
  >         String value = getParameter("/app/features/" + featureName);
  >         return Boolean.parseBoolean(value);
  >     }
  > }
  > ```
  > 
  > **Store parameters in AWS Systems Manager:**
  > ```bash
  > aws ssm put-parameter \
  >   --name "/app/features/new-checkout" \
  >   --value "true" \
  >   --type "String" \
  >   --description "Enable new checkout flow"
  > ```
  > 
  > ---
  > ### Step 4: Configure IAM permissions for Parameter Store access
  > 
  > **IAM Policy for ECS Task Role / EKS Pod Service Account:**
  > ```json
  > {
  >   "Version": "2012-10-17",
  >   "Statement": [
  >     {
  >       "Effect": "Allow",
  >       "Action": [
  >         "ssm:GetParameter",
  >         "ssm:GetParameters",
  >         "ssm:GetParametersByPath"
  >       ],
  >       "Resource": "arn:aws:ssm:us-east-1:123456789012:parameter/app/*"
  >     }
  >   ]
  > }
  > ```
  > 
  > **ECS Task Definition snippet:**
  > ```json
  > {
  >   "family": "my-app",
  >   "taskRoleArn": "arn:aws:iam::123456789012:role/EcsTaskRole",
  >   "containerDefinitions": [
  >     {
  >       "name": "app",
  >       "image": "my-app:latest",
  >       "environment": [
  >         {
  >           "name": "AWS_REGION",
  >           "value": "us-east-1"
  >         }
  >       ]
  >     }
  >   ]
  > }
  > ```
  > 
  > ---
  > ### Step 5: Add caching to reduce Parameter Store API calls
  > 
  > **Spring Cache Configuration:**
  > ```java
  > import org.springframework.cache.annotation.EnableCaching;
  > import org.springframework.context.annotation.Configuration;
  > import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
  > import org.springframework.context.annotation.Bean;
  > 
  > @Configuration
  > @EnableCaching
  > public class CacheConfig {
  >     @Bean
  >     public ConcurrentMapCacheManager cacheManager() {
  >         return new ConcurrentMapCacheManager("config");
  >     }
  > }
  > ```
  > 
  > For production, use **Amazon ElastiCache for Redis**:
  > 
  > ```xml
  > <!-- pom.xml -->
  > <dependency>
  >     <groupId>org.springframework.boot</groupId>
  >     <artifactId>spring-boot-starter-data-redis</artifactId>
  > </dependency>
  > ```
  > 
  > ```yaml
  > # application.yml
  > spring:
  >   redis:
  >     host: my-cluster.abc123.ng.0001.use1.cache.amazonaws.com
  >     port: 6379
  >     ssl: true
  >   cache:
  >     type: redis
  >     redis:
  >       time-to-live: 600000  # 10 minutes
  > ```
  > 
  > ---
  > ### Common Pitfalls
  > 
  > 1. **Forgetting to remove ThreadLocal.remove() calls**: Even with request-scoped beans, old cleanup code may remain. Remove all `.remove()` invocations.
  > 
  > 2. **Not configuring proxyMode**: Without `proxyMode = ScopedProxyMode.TARGET_CLASS`, Spring cannot inject request-scoped beans into singleton services. Always specify proxy mode.
  > 
  > 3. **Parameter Store rate limiting**: Without caching, Parameter Store API calls can exceed throughput limits (40 TPS standard, 1000 TPS higher throughput tier). Always implement caching.
  > 
  > 4. **Missing IAM permissions**: ECS tasks and EKS pods need explicit IAM roles. Use Task Roles (ECS) or IRSA (EKS), never embed credentials.
  > 
  > 5. **Not handling missing parameters**: Parameter Store throws exceptions if parameters don't exist. Implement graceful defaults:
  > ```java
  > public String getParameter(String name, String defaultValue) {
  >     try {
  >         return getParameter(name);
  >     } catch (ParameterNotFoundException e) {
  >         return defaultValue;
  >     }
  > }
  > ```
  > 
  > 6. **Using ThreadLocal in Lambda**: Lambda execution contexts are reused across invocations. ThreadLocal data persists between invocations, exposing data across different events. Use instance variables or Parameter Store exclusively.

### cr-java-0096 - Unbounded Collections

- category: resource-management
- severity: critical
- remediationName: Replace unbounded collections with AWS ElastiCache for Redis with eviction policies
- remediationDesc: Eliminate unbounded in-memory collections by migrating session data, caches, and temporary datasets to AWS ElastiCache for Redis with configured maxmemory policies and LRU eviction strategies.
- remediationDetail:

  > Unbounded collections such as `HashMap`, `ArrayList`, or `HashSet` that grow without limits are a critical memory leak vector. In containerized environments (EKS, ECS, Fargate) with strict memory limits (e.g., 512MB–2GB), uncontrolled collection growth triggers OOMKilled events, causing pod restarts and service degradation. Legacy applications often accumulate session data, cache entries, or event logs in-memory without expiration logic.
  > 
  > AWS ElastiCache for Redis provides a managed, distributed cache with built-in eviction policies (`allkeys-lru`, `volatile-lru`, `allkeys-lfu`) that automatically remove least-recently-used entries when memory limits are reached. This ensures bounded memory usage while maintaining high-performance data access.
  > 
  > ---
  > ### Step 1: Identify unbounded collection patterns
  > Search for:
  > - `Map<K,V> cache = new HashMap<>()` with continuous `put()` operations
  > - `List<T> buffer = new ArrayList<>()` with unbounded `add()` calls
  > - Static collections: `private static final Map<String, Object> SESSION_STORE = new ConcurrentHashMap<>()`
  > - Missing `.remove()`, `.clear()`, or size checks
  > 
  > ---
  > ### Step 2: Add Redis client dependency
  > **Maven (pom.xml):**
  > ```xml
  > <dependency>
  >     <groupId>redis.clients</groupId>
  >     <artifactId>jedis</artifactId>
  >     <version>5.1.0</version>
  > </dependency>
  > ```
  > 
  > **Gradle (build.gradle):**
  > ```gradle
  > implementation 'redis.clients:jedis:5.1.0'
  > ```
  > 
  > ---
  > ### Step 3: Migrate unbounded cache to ElastiCache
  > 
  > **Before:**
  > ```java
  > private static final Map<String, UserSession> sessionCache = new ConcurrentHashMap<>();
  > 
  > public void storeSession(String sessionId, UserSession session) {
  >     sessionCache.put(sessionId, session); // Unbounded growth
  > }
  > 
  > public UserSession getSession(String sessionId) {
  >     return sessionCache.get(sessionId);
  > }
  > ```
  > 
  > **After:**
  > ```java
  > // Add Jedis dependency: redis.clients:jedis:5.1.0
  > import redis.clients.jedis.JedisPool;
  > import redis.clients.jedis.JedisPoolConfig;
  > import com.fasterxml.jackson.databind.ObjectMapper;
  > 
  > private static JedisPool jedisPool;
  > private static ObjectMapper objectMapper = new ObjectMapper();
  > 
  > static {
  >     JedisPoolConfig poolConfig = new JedisPoolConfig();
  >     poolConfig.setMaxTotal(50);
  >     poolConfig.setMaxIdle(10);
  >     
  >     String redisHost = System.getenv("REDIS_ENDPOINT"); // my-cluster.abc123.0001.use1.cache.amazonaws.com
  >     int redisPort = Integer.parseInt(System.getenv().getOrDefault("REDIS_PORT", "6379"));
  >     
  >     jedisPool = new JedisPool(poolConfig, redisHost, redisPort);
  > }
  > 
  > public void storeSession(String sessionId, UserSession session) throws Exception {
  >     try (var jedis = jedisPool.getResource()) {
  >         String json = objectMapper.writeValueAsString(session);
  >         jedis.setex("session:" + sessionId, 3600, json); // 1-hour TTL
  >     }
  > }
  > 
  > public UserSession getSession(String sessionId) throws Exception {
  >     try (var jedis = jedisPool.getResource()) {
  >         String json = jedis.get("session:" + sessionId);
  >         return json != null ? objectMapper.readValue(json, UserSession.class) : null;
  >     }
  > }
  > ```
  > 
  > ---
  > ### Step 4: Configure ElastiCache cluster with eviction policy
  > **CloudFormation (elasticache.yaml):**
  > ```yaml
  > Resources:
  >   SessionCacheCluster:
  >     Type: AWS::ElastiCache::CacheCluster
  >     Properties:
  >       CacheNodeType: cache.t3.micro
  >       Engine: redis
  >       NumCacheNodes: 1
  >       CacheParameterGroupName: !Ref CacheParameterGroup
  >       VpcSecurityGroupIds:
  >         - !Ref CacheSecurityGroup
  >       CacheSubnetGroupName: !Ref CacheSubnetGroup
  > 
  >   CacheParameterGroup:
  >     Type: AWS::ElastiCache::ParameterGroup
  >     Properties:
  >       CacheParameterGroupFamily: redis7
  >       Description: "LRU eviction with 256MB limit"
  >       Properties:
  >         maxmemory-policy: "allkeys-lru"  # Evict least-recently-used keys
  >         maxmemory: "256mb"               # Hard memory limit
  > 
  >   CacheSecurityGroup:
  >     Type: AWS::EC2::SecurityGroup
  >     Properties:
  >       GroupDescription: "Allow Redis access from EKS pods"
  >       VpcId: !Ref VpcId
  >       SecurityGroupIngress:
  >         - IpProtocol: tcp
  >           FromPort: 6379
  >           ToPort: 6379
  >           SourceSecurityGroupId: !Ref EksNodeSecurityGroup
  > ```
  > 
  > ---
  > ### Step 5: Replace unbounded event buffers with bounded collections
  > 
  > **Before:**
  > ```java
  > private List<Event> eventBuffer = new ArrayList<>(); // Grows indefinitely
  > 
  > public void addEvent(Event event) {
  >     eventBuffer.add(event);
  > }
  > ```
  > 
  > **After (bounded + overflow to S3):**
  > ```java
  > import java.util.concurrent.ArrayBlockingQueue;
  > import software.amazon.awssdk.services.s3.S3Client;
  > import software.amazon.awssdk.core.sync.RequestBody;
  > 
  > private ArrayBlockingQueue<Event> eventBuffer = new ArrayBlockingQueue<>(1000);
  > private S3Client s3Client = S3Client.builder().build();
  > 
  > public void addEvent(Event event) {
  >     if (!eventBuffer.offer(event)) {
  >         // Queue full - archive to S3
  >         String key = "events/overflow/" + System.currentTimeMillis() + ".json";
  >         s3Client.putObject(
  >             r -> r.bucket(System.getenv("EVENT_BUCKET")).key(key),
  >             RequestBody.fromString(new ObjectMapper().writeValueAsString(event))
  >         );
  >     }
  > }
  > ```
  > 
  > ---
  > ### Step 6: Use Caffeine for bounded in-memory caching
  > **Dependency:**
  > ```xml
  > <dependency>
  >     <groupId>com.github.ben-manes.caffeine</groupId>
  >     <artifactId>caffeine</artifactId>
  >     <version>3.1.8</version>
  > </dependency>
  > ```
  > 
  > **Before:**
  > ```java
  > Map<String, Product> productCache = new HashMap<>();
  > ```
  > 
  > **After:**
  > ```java
  > // Add Caffeine dependency: com.github.ben-manes.caffeine:caffeine:3.1.8
  > import com.github.benmanes.caffeine.cache.Cache;
  > import com.github.benmanes.caffeine.cache.Caffeine;
  > import java.time.Duration;
  > 
  > Cache<String, Product> productCache = Caffeine.newBuilder()
  >     .maximumSize(10_000)              // Max 10K entries
  >     .expireAfterWrite(Duration.ofMinutes(30)) // 30-min TTL
  >     .build();
  > 
  > productCache.put("id123", product);
  > Product cached = productCache.getIfPresent("id123");
  > ```
  > 
  > ---
  > ### Pitfalls:
  > 1. **Serialization overhead**: Use efficient formats (MessagePack, Protobuf) for large objects instead of JSON
  > 2. **Redis memory fragmentation**: Monitor `used_memory_rss` vs `used_memory` metrics; enable `activedefrag` if >1.5x ratio
  > 3. **Connection pool exhaustion**: Set `JedisPoolConfig.maxTotal` based on concurrent request count (typically 2x–5x pod count)
  > 4. **TTL consistency**: Align Redis TTLs with business logic (session expiration, cache invalidation)
  > 5. **Network latency**: Deploy ElastiCache in the same VPC/AZ as application pods to minimize cross-AZ latency
  > 6. **Failover handling**: Use Redis Cluster mode with automatic failover for production workloads
  > 
  > ---
  > ### Monitoring:
  > ```java
  > // Add CloudWatch metrics for cache hit rate
  > import software.amazon.awssdk.services.cloudwatch.CloudWatchClient;
  > import software.amazon.awssdk.services.cloudwatch.model.*;
  > 
  > public void recordCacheHit(boolean hit) {
  >     cloudWatchClient.putMetricData(
  >         PutMetricDataRequest.builder()
  >             .namespace("AppCache")
  >             .metricData(MetricDatum.builder()
  >                 .metricName("CacheHitRate")
  >                 .value(hit ? 1.0 : 0.0)
  >                 .unit(StandardUnit.COUNT)
  >                 .build())
  >             .build()
  >     );
  > }
  > ```

### cr-java-0097 - Missing Connection Timeouts

- category: resource-management
- severity: high
- remediationName: Configure connection timeouts for AWS SDK clients and HTTP libraries
- remediationDesc: Add explicit connection, socket, and API call timeouts to all AWS SDK clients (S3, DynamoDB, SQS) and HTTP libraries (Apache HttpClient, OkHttp, RestTemplate) to prevent indefinite hangs and resource exhaustion.
- remediationDetail:

  > Missing timeouts on network connections cause threads to block indefinitely when downstream services become unresponsive. In cloud environments, network issues (AZ failures, service throttling, DNS resolution delays) are normal operational conditions. Without timeouts, blocked threads accumulate, exhausting connection pools and thread pools, leading to cascading failures.
  > 
  > Legacy applications often use default configurations that either have no timeout or use excessively long values (60+ seconds). In microservices architectures on EKS/ECS, a single slow dependency can block hundreds of concurrent requests, causing the entire application to become unresponsive.
  > 
  > AWS SDK v2 provides granular timeout controls: `apiCallTimeout` (overall request deadline), `apiCallAttemptTimeout` (per-retry attempt), and underlying HTTP client timeouts (connection establishment, socket read/write).
  > 
  > ---
  > ### Step 1: Identify timeout-missing patterns
  > Search for:
  > - AWS SDK clients without `.overrideConfiguration()` calls
  > - `HttpClient`, `RestTemplate`, `OkHttpClient` with default constructors
  > - JDBC connections without `connectTimeout`, `socketTimeout`
  > - WebSocket connections without handshake timeouts
  > 
  > ---
  > ### Step 2: Configure AWS SDK S3 client timeouts
  > 
  > **Before:**
  > ```java
  > import software.amazon.awssdk.services.s3.S3Client;
  > 
  > S3Client s3Client = S3Client.builder().build(); // No timeouts - hangs on network issues
  > 
  > GetObjectRequest request = GetObjectRequest.builder()
  >     .bucket("my-bucket")
  >     .key("large-file.zip")
  >     .build();
  > 
  > ResponseBytes<GetObjectResponse> object = s3Client.getObjectAsBytes(request);
  > ```
  > 
  > **After:**
  > ```java
  > // Add dependency: software.amazon.awssdk:s3:2.20.0
  > import software.amazon.awssdk.services.s3.S3Client;
  > import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration;
  > import software.amazon.awssdk.core.retry.RetryPolicy;
  > import software.amazon.awssdk.core.retry.backoff.BackoffStrategy;
  > import software.amazon.awssdk.http.apache.ApacheHttpClient;
  > import java.time.Duration;
  > 
  > ApacheHttpClient httpClient = ApacheHttpClient.builder()
  >     .connectionTimeout(Duration.ofSeconds(5))      // TCP connection timeout
  >     .socketTimeout(Duration.ofSeconds(30))         // Socket read timeout
  >     .connectionTimeToLive(Duration.ofMinutes(5))   // Connection pool TTL
  >     .maxConnections(100)                           // Connection pool size
  >     .build();
  > 
  > ClientOverrideConfiguration overrideConfig = ClientOverrideConfiguration.builder()
  >     .apiCallTimeout(Duration.ofSeconds(60))        // Total API call deadline
  >     .apiCallAttemptTimeout(Duration.ofSeconds(20)) // Per-attempt timeout
  >     .retryPolicy(RetryPolicy.builder()
  >         .numRetries(3)
  >         .backoffStrategy(BackoffStrategy.defaultThrottlingStrategy())
  >         .build())
  >     .build();
  > 
  > S3Client s3Client = S3Client.builder()
  >     .httpClient(httpClient)
  >     .overrideConfiguration(overrideConfig)
  >     .build();
  > 
  > // Usage remains the same
  > GetObjectRequest request = GetObjectRequest.builder()
  >     .bucket("my-bucket")
  >     .key("large-file.zip")
  >     .build();
  > 
  > try {
  >     ResponseBytes<GetObjectResponse> object = s3Client.getObjectAsBytes(request);
  > } catch (ApiCallTimeoutException e) {
  >     // Handle timeout gracefully
  >     logger.error("S3 request timed out after 60s", e);
  >     throw new ServiceUnavailableException("Storage service temporarily unavailable");
  > }
  > ```
  > 
  > ---
  > ### Step 3: Configure DynamoDB client with adaptive timeouts
  > 
  > **Before:**
  > ```java
  > DynamoDbClient ddbClient = DynamoDbClient.builder().build();
  > ```
  > 
  > **After:**
  > ```java
  > // Add dependency: software.amazon.awssdk:dynamodb:2.20.0
  > import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
  > import software.amazon.awssdk.http.nio.netty.NettyNioAsyncHttpClient;
  > import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration;
  > import java.time.Duration;
  > 
  > NettyNioAsyncHttpClient httpClient = NettyNioAsyncHttpClient.builder()
  >     .connectionTimeout(Duration.ofSeconds(3))
  >     .readTimeout(Duration.ofSeconds(10))
  >     .writeTimeout(Duration.ofSeconds(10))
  >     .maxConcurrency(50)
  >     .build();
  > 
  > ClientOverrideConfiguration overrideConfig = ClientOverrideConfiguration.builder()
  >     .apiCallTimeout(Duration.ofSeconds(15))        // DynamoDB should respond quickly
  >     .apiCallAttemptTimeout(Duration.ofSeconds(5))  // Fast-fail per attempt
  >     .build();
  > 
  > DynamoDbClient ddbClient = DynamoDbClient.builder()
  >     .httpClient(httpClient)
  >     .overrideConfiguration(overrideConfig)
  >     .build();
  > ```
  > 
  > ---
  > ### Step 4: Configure RestTemplate for service-to-service calls
  > 
  > **Before:**
  > ```java
  > import org.springframework.web.client.RestTemplate;
  > 
  > RestTemplate restTemplate = new RestTemplate(); // No timeouts
  > 
  > String response = restTemplate.getForObject(
  >     "http://internal-service/api/data",
  >     String.class
  > );
  > ```
  > 
  > **After:**
  > ```java
  > // Add dependency: org.apache.httpcomponents:httpclient:4.5.14
  > import org.springframework.web.client.RestTemplate;
  > import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
  > import org.apache.http.impl.client.CloseableHttpClient;
  > import org.apache.http.impl.client.HttpClients;
  > import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
  > import java.util.concurrent.TimeUnit;
  > 
  > PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
  > connectionManager.setMaxTotal(200);                // Total connections
  > connectionManager.setDefaultMaxPerRoute(50);       // Per-host connections
  > connectionManager.closeIdleConnections(30, TimeUnit.SECONDS);
  > 
  > CloseableHttpClient httpClient = HttpClients.custom()
  >     .setConnectionManager(connectionManager)
  >     .setConnectionTimeToLive(5, TimeUnit.MINUTES)
  >     .build();
  > 
  > HttpComponentsClientHttpRequestFactory requestFactory = 
  >     new HttpComponentsClientHttpRequestFactory(httpClient);
  > requestFactory.setConnectTimeout(3000);            // 3s connection timeout
  > requestFactory.setReadTimeout(10000);              // 10s read timeout
  > requestFactory.setConnectionRequestTimeout(2000);  // 2s pool wait timeout
  > 
  > RestTemplate restTemplate = new RestTemplate(requestFactory);
  > 
  > try {
  >     String response = restTemplate.getForObject(
  >         "http://internal-service/api/data",
  >         String.class
  >     );
  > } catch (ResourceAccessException e) {
  >     logger.error("Service call timed out", e);
  >     // Return cached data or fail gracefully
  > }
  > ```
  > 
  > ---
  > ### Step 5: Configure JDBC connection timeouts for RDS
  > 
  > **Before:**
  > ```java
  > String url = "jdbc:postgresql://mydb.abc123.us-east-1.rds.amazonaws.com:5432/appdb";
  > Connection conn = DriverManager.getConnection(url, username, password);
  > ```
  > 
  > **After:**
  > ```java
  > import com.zaxxer.hikari.HikariConfig;
  > import com.zaxxer.hikari.HikariDataSource;
  > 
  > HikariConfig config = new HikariConfig();
  > config.setJdbcUrl("jdbc:postgresql://mydb.abc123.us-east-1.rds.amazonaws.com:5432/appdb");
  > config.setUsername(username);
  > config.setPassword(password);
  > 
  > // Connection timeouts
  > config.setConnectionTimeout(5000);              // 5s to get connection from pool
  > config.setValidationTimeout(3000);              // 3s for connection validation
  > config.setIdleTimeout(600000);                  // 10m idle connection timeout
  > config.setMaxLifetime(1800000);                 // 30m max connection lifetime
  > 
  > // Pool configuration
  > config.setMaximumPoolSize(20);
  > config.setMinimumIdle(5);
  > 
  > // Query timeout (via connection properties)
  > config.addDataSourceProperty("connectTimeout", "5");        // 5s TCP connect
  > config.addDataSourceProperty("socketTimeout", "30");        // 30s query execution
  > config.addDataSourceProperty("loginTimeout", "10");         // 10s auth timeout
  > config.addDataSourceProperty("tcpKeepAlive", "true");
  > 
  > HikariDataSource dataSource = new HikariDataSource(config);
  > 
  > try (Connection conn = dataSource.getConnection()) {
  >     Statement stmt = conn.createStatement();
  >     stmt.setQueryTimeout(30);  // 30s per-query timeout
  >     ResultSet rs = stmt.executeQuery("SELECT * FROM orders WHERE status = 'pending'");
  > }
  > ```
  > 
  > **application.properties (Spring Boot):**
  > ```properties
  > spring.datasource.hikari.connection-timeout=5000
  > spring.datasource.hikari.validation-timeout=3000
  > spring.datasource.hikari.idle-timeout=600000
  > spring.datasource.hikari.max-lifetime=1800000
  > spring.datasource.hikari.maximum-pool-size=20
  > 
  > spring.datasource.hikari.data-source-properties.connectTimeout=5
  > spring.datasource.hikari.data-source-properties.socketTimeout=30
  > spring.datasource.hikari.data-source-properties.loginTimeout=10
  > ```
  > 
  > ---
  > ### Step 6: Add circuit breaker for cascading failure prevention
  > 
  > **After:**
  > ```java
  > // Add dependency: io.github.resilience4j:resilience4j-circuitbreaker:2.1.0
  > import io.github.resilience4j.circuitbreaker.*;
  > import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
  > import java.time.Duration;
  > 
  > CircuitBreakerConfig config = CircuitBreakerConfig.custom()
  >     .failureRateThreshold(50)                          // Open after 50% failures
  >     .slowCallRateThreshold(50)                         // Open after 50% slow calls
  >     .slowCallDurationThreshold(Duration.ofSeconds(5))  // Define "slow" call
  >     .waitDurationInOpenState(Duration.ofSeconds(30))   // Stay open 30s
  >     .slidingWindowSize(100)                            // Evaluate last 100 calls
  >     .minimumNumberOfCalls(10)                          // Need 10 calls before evaluation
  >     .build();
  > 
  > CircuitBreakerRegistry registry = CircuitBreakerRegistry.of(config);
  > CircuitBreaker circuitBreaker = registry.circuitBreaker("externalService");
  > 
  > public String callExternalService() {
  >     return circuitBreaker.executeSupplier(() -> {
  >         return restTemplate.getForObject(
  >             "http://external-api/data",
  >             String.class
  >         );
  >     });
  > }
  > ```
  > 
  > ---
  > ### Pitfalls:
  > 1. **Too aggressive timeouts**: Setting 1–2s timeouts for cross-region calls causes false failures; analyze p99 latency before tuning
  > 2. **Retry storms**: Combine timeouts with exponential backoff to avoid overwhelming failing services
  > 3. **Connection pool starvation**: Ensure `maxConnections` ≥ (concurrent requests × 1.2); monitor `PoolExhausted` metrics
  > 4. **DNS caching**: JVM caches DNS indefinitely by default; set `networkaddress.cache.ttl=60` for RDS failover compatibility
  > 5. **Timeout inconsistency**: Align timeouts across layers (API Gateway: 30s → ALB: 60s → App: 10s causes premature client disconnects)
  > 
  > ---
  > ### Monitoring with CloudWatch:
  > ```java
  > import software.amazon.awssdk.services.cloudwatch.CloudWatchClient;
  > import software.amazon.awssdk.services.cloudwatch.model.*;
  > 
  > public void recordTimeout(String service, boolean timedOut) {
  >     cloudWatchClient.putMetricData(
  >         PutMetricDataRequest.builder()
  >             .namespace("AppMetrics")
  >             .metricData(MetricDatum.builder()
  >                 .metricName("ServiceTimeout")
  >                 .value(timedOut ? 1.0 : 0.0)
  >                 .unit(StandardUnit.COUNT)
  >                 .dimensions(Dimension.builder()
  >                     .name("Service")
  >                     .value(service)
  >                     .build())
  >                 .build())
  >             .build()
  >     );
  > }
  > ```
  > 
  > **CloudWatch Alarm:**
  > ```yaml
  > TimeoutAlarm:
  >   Type: AWS::CloudWatch::Alarm
  >   Properties:
  >     AlarmName: HighServiceTimeoutRate
  >     MetricName: ServiceTimeout
  >     Namespace: AppMetrics
  >     Statistic: Sum
  >     Period: 300
  >     EvaluationPeriods: 2
  >     Threshold: 10
  >     ComparisonOperator: GreaterThanThreshold
  > ```

### cr-java-0107 - WAR Packaging

- category: build-&-deployment
- severity: low
- remediationName: Convert WAR to executable JAR with embedded Tomcat for AWS containerization
- remediationDesc: Migrate from WAR packaging to executable JAR with embedded servlet container (Spring Boot or embedded Tomcat) to enable container deployment on Amazon ECS, EKS, or AWS Fargate without external application servers.
- remediationDetail:

  > WAR files assume deployment to an external application server (Tomcat, JBoss, WebLogic) which introduces operational complexity in cloud environments. These servers require separate installation, configuration, licensing, and maintenance. In containerized AWS environments (ECS, EKS, Fargate), embedding the servlet container within an executable JAR simplifies deployment, reduces attack surface, and enables true immutable infrastructure.
  > 
  > The root cause is the traditional Java EE deployment model where application logic is separated from the runtime container. This creates a two-layer deployment problem: first deploy the server, then deploy the application. Cloud-native applications bundle everything into a single executable artifact that contains the application code, dependencies, and HTTP server.
  > 
  > ---
  > ### Step 1: Identify current WAR packaging configuration
  > Search for:
  > - `<packaging>war</packaging>` in `pom.xml`
  > - `apply plugin: 'war'` in `build.gradle`
  > - `WEB-INF/web.xml` deployment descriptors
  > - External server configurations (server.xml, context.xml)
  > 
  > ---
  > ### Step 2: Add Spring Boot with embedded Tomcat
  > 
  > **Before (pom.xml):**
  > ```xml
  > <project>
  >   <packaging>war</packaging>
  >   <dependencies>
  >     <dependency>
  >       <groupId>javax.servlet</groupId>
  >       <artifactId>javax.servlet-api</artifactId>
  >       <version>4.0.1</version>
  >       <scope>provided</scope>
  >     </dependency>
  >   </dependencies>
  > </project>
  > ```
  > 
  > **After (pom.xml):**
  > ```xml
  > <project>
  >   <packaging>jar</packaging>
  >   <parent>
  >     <groupId>org.springframework.boot</groupId>
  >     <artifactId>spring-boot-starter-parent</artifactId>
  >     <version>3.2.0</version>
  >   </parent>
  >   <dependencies>
  >     <!-- Embedded Tomcat included by default -->
  >     <dependency>
  >       <groupId>org.springframework.boot</groupId>
  >       <artifactId>spring-boot-starter-web</artifactId>
  >     </dependency>
  >     <!-- Convert existing servlets to Spring MVC controllers -->
  >     <dependency>
  >       <groupId>org.springframework.boot</groupId>
  >       <artifactId>spring-boot-starter-tomcat</artifactId>
  >     </dependency>
  >   </dependencies>
  >   <build>
  >     <plugins>
  >       <plugin>
  >         <groupId>org.springframework.boot</groupId>
  >         <artifactId>spring-boot-maven-plugin</artifactId>
  >       </plugin>
  >     </plugins>
  >   </build>
  > </project>
  > ```
  > 
  > ---
  > ### Step 3: Create main application class
  > 
  > **Before:** No main class, WAR deployed to external Tomcat
  > 
  > **After:**
  > ```java
  > // src/main/java/com/example/Application.java
  > import org.springframework.boot.SpringApplication;
  > import org.springframework.boot.autoconfigure.SpringBootApplication;
  > import org.springframework.boot.web.servlet.ServletComponentScan;
  > 
  > @SpringBootApplication
  > @ServletComponentScan // Enables @WebServlet, @WebFilter annotations
  > public class Application {
  >     public static void main(String[] args) {
  >         SpringApplication.run(Application.class, args);
  >     }
  > }
  > ```
  > 
  > ---
  > ### Step 4: Migrate servlets to Spring MVC controllers
  > 
  > **Before:**
  > ```java
  > @WebServlet("/api/users")
  > public class UserServlet extends HttpServlet {
  >     protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
  >         resp.setContentType("application/json");
  >         resp.getWriter().write("{\"users\":[...]}");
  >     }
  > }
  > ```
  > 
  > **After:**
  > ```java
  > @RestController
  > @RequestMapping("/api")
  > public class UserController {
  >     @GetMapping("/users")
  >     public ResponseEntity<List<User>> getUsers() {
  >         return ResponseEntity.ok(userService.findAll());
  >     }
  > }
  > ```
  > 
  > ---
  > ### Step 5: Configure embedded Tomcat
  > 
  > **application.yml:**
  > ```yaml
  > server:
  >   port: 8080
  >   tomcat:
  >     threads:
  >       max: 200
  >       min-spare: 10
  >     connection-timeout: 20s
  >     max-connections: 8192
  >   compression:
  >     enabled: true
  >     mime-types: application/json,text/html,text/xml
  > ```
  > 
  > ---
  > ### Step 6: Create Dockerfile for AWS ECS/EKS
  > 
  > ```dockerfile
  > FROM amazoncorretto:17-alpine
  > WORKDIR /app
  > COPY target/application.jar app.jar
  > EXPOSE 8080
  > ENTRYPOINT ["java", "-jar", "/app/app.jar"]
  > ```
  > 
  > ---
  > ### Step 7: Build and test
  > 
  > ```bash
  > mvn clean package
  > java -jar target/application.jar
  > # Test: curl http://localhost:8080/api/users
  > ```
  > 
  > ---
  > ### Step 8: Deploy to Amazon ECS Fargate
  > 
  > **ECS Task Definition (task-def.json):**
  > ```json
  > {
  >   "family": "java-app",
  >   "networkMode": "awsvpc",
  >   "requiresCompatibilities": ["FARGATE"],
  >   "cpu": "512",
  >   "memory": "1024",
  >   "containerDefinitions": [
  >     {
  >       "name": "app",
  >       "image": "123456789012.dkr.ecr.us-east-1.amazonaws.com/java-app:latest",
  >       "portMappings": [
  >         {
  >           "containerPort": 8080,
  >           "protocol": "tcp"
  >         }
  >       ],
  >       "logConfiguration": {
  >         "logDriver": "awslogs",
  >         "options": {
  >           "awslogs-group": "/ecs/java-app",
  >           "awslogs-region": "us-east-1",
  >           "awslogs-stream-prefix": "ecs"
  >         }
  >       }
  >     }
  >   ]
  > }
  > ```
  > 
  > ---
  > ### Common Pitfalls:
  > 1. **JSP Dependencies**: If using JSPs, add `spring-boot-starter-tomcat` and `tomcat-embed-jasper` explicitly
  > 2. **Servlet Filters**: Ensure filters are registered via `@WebFilter` or `FilterRegistrationBean`
  > 3. **Context Path**: Configure `server.servlet.context-path` if application expects non-root context
  > 4. **Static Resources**: Move from `src/main/webapp` to `src/main/resources/static` or `src/main/resources/public`
  > 5. **Security Manager**: Remove Java Security Manager configurations (deprecated in Java 17+)
  > 6. **JNDI Resources**: Replace with Spring-managed DataSource beans or AWS Secrets Manager integration

### cr-java-0111 - Clock/Time Dependencies

- category: configuration-management
- severity: high
- remediationName: Replace java.util.Date/Timer with java.time API and standardize on UTC across all services
- remediationDesc: Eliminate timezone and clock synchronization issues by migrating all time-sensitive code from java.util.Date, java.util.Calendar, and java.util.Timer to the java.time API (Instant, ZonedDateTime, Clock). Standardize on UTC for all database storage, logging, and inter-service communication.
- remediationDetail:

  > Legacy Java time APIs (`java.util.Date`, `java.util.Calendar`, `SimpleDateFormat`) are timezone-dependent, mutable, and non-thread-safe, causing subtle bugs in distributed cloud environments. When applications run across multiple AWS regions, availability zones, or container instances, inconsistent timezone settings lead to:
  > 1. **Scheduling failures**: Cron jobs or timers using local system time may execute at different wall-clock times across instances.
  > 2. **Data corruption**: Timestamps stored with implicit local timezone (e.g., EST) become ambiguous when read by a service in a different region (e.g., UTC in eu-west-1).
  > 3. **Clock skew issues**: `System.currentTimeMillis()` relies on the host OS clock, which can drift in virtual machines, especially after VM snapshots or migration.
  > 4. **DST bugs**: Daylight saving time transitions cause logic errors when scheduling or calculating durations.
  > 
  > The `java.time` API (JSR-310, introduced in Java 8) provides immutable, thread-safe classes with explicit timezone handling:
  > - `Instant`: Represents a point on the UTC timeline (no timezone).
  > - `ZonedDateTime`: Explicit timezone-aware timestamp.
  > - `Clock`: Abstraction for time sources, enabling testability and synchronization with external time services (NTP, AWS Time Sync Service).
  > 
  > In AWS, all services (CloudWatch, RDS, DynamoDB) use UTC internally. Applications should store and transmit timestamps in UTC (ISO 8601 format) and convert to local timezones only at the presentation layer.
  > 
  > ---
  > ### Step 1: Audit time-related code patterns
  > Search for:
  > - `new Date()`, `new Date(long)`
  > - `Calendar.getInstance()`
  > - `SimpleDateFormat`, `DateFormat`
  > - `System.currentTimeMillis()`
  > - `java.util.Timer`, `TimerTask`
  > - Implicit timezone usage: any date/time operation without explicit timezone or using `TimeZone.getDefault()`
  > 
  > **Anti-patterns:**
  > ```java
  > Date now = new Date(); // Uses system default timezone
  > Calendar cal = Calendar.getInstance(); // Timezone-dependent
  > SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"); // Not thread-safe, uses default timezone
  > String formatted = sdf.format(now); // Ambiguous timezone
  > ```
  > 
  > ---
  > ### Step 2: Replace java.util.Date/Calendar with java.time.Instant and ZonedDateTime
  > 
  > **Before (legacy Date with implicit timezone):**
  > ```java
  > import java.util.Date;
  > import java.text.SimpleDateFormat;
  > 
  > Date now = new Date(); // System default timezone (e.g., America/New_York on dev laptop, UTC in production)
  > SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
  > String timestamp = sdf.format(now); // "2026-04-15 14:30:00" (but which timezone?)
  > 
  > // Store in database (ambiguous)
  > statement.setString(1, timestamp);
  > ```
  > 
  > **After (java.time with explicit UTC):**
  > ```java
  > import java.time.Instant;
  > import java.time.ZonedDateTime;
  > import java.time.ZoneId;
  > import java.time.format.DateTimeFormatter;
  > 
  > // Always use Instant for storage/transmission (UTC)
  > Instant now = Instant.now(); // 2026-04-15T18:30:00Z (unambiguous)
  > 
  > // Store in database as UTC timestamp (ISO 8601)
  > statement.setString(1, now.toString()); // "2026-04-15T18:30:00Z"
  > 
  > // For display, convert to user's timezone
  > ZonedDateTime userTime = now.atZone(ZoneId.of("America/New_York")); // 2026-04-15T14:30:00-04:00[America/New_York]
  > String displayTime = userTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")); // "2026-04-15 14:30:00"
  > ```
  > 
  > **Storing in PostgreSQL (RDS):**
  > ```java
  > // Use TIMESTAMP WITH TIME ZONE column type
  > PreparedStatement ps = connection.prepareStatement(
  >     "INSERT INTO events (id, event_time) VALUES (?, ?)"
  > );
  > ps.setObject(1, eventId);
  > ps.setObject(2, OffsetDateTime.now(ZoneOffset.UTC)); // PostgreSQL automatically stores as UTC
  > ```
  > 
  > **DynamoDB (store as Unix epoch seconds or ISO 8601 string):**
  > ```java
  > // Add dependency: software.amazon.awssdk:dynamodb:2.20.0
  > import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
  > import software.amazon.awssdk.services.dynamodb.model.*;
  > 
  > Map<String, AttributeValue> item = new HashMap<>();
  > item.put("id", AttributeValue.builder().s(eventId).build());
  > item.put("timestamp", AttributeValue.builder().n(String.valueOf(Instant.now().getEpochSecond())).build()); // Unix epoch
  > // OR
  > item.put("timestamp_iso", AttributeValue.builder().s(Instant.now().toString()).build()); // ISO 8601
  > 
  > PutItemRequest putRequest = PutItemRequest.builder()
  >     .tableName("Events")
  >     .item(item)
  >     .build();
  > 
  > dynamoDbClient.putItem(putRequest);
  > ```
  > 
  > ---
  > ### Step 3: Replace java.util.Timer with ScheduledExecutorService or AWS EventBridge
  > 
  > **Before (java.util.Timer - local, not distributed):**
  > ```java
  > import java.util.Timer;
  > import java.util.TimerTask;
  > 
  > Timer timer = new Timer();
  > timer.schedule(new TimerTask() {
  >     @Override
  >     public void run() {
  >         processExpiredRecords();
  >     }
  > }, 0, 60000); // Every 60 seconds
  > ```
  > 
  > **Problem:** `Timer` runs only on the local JVM. In ECS/EKS with multiple instances, each container runs its own timer, causing duplicate execution.
  > 
  > **After Option 1 (ScheduledExecutorService with distributed locking via DynamoDB):**
  > ```java
  > import java.util.concurrent.*;
  > import java.time.Instant;
  > 
  > ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
  > 
  > scheduler.scheduleAtFixedRate(() -> {
  >     if (acquireDistributedLock("process-expired-records")) {
  >         try {
  >             processExpiredRecords();
  >         } finally {
  >             releaseDistributedLock("process-expired-records");
  >         }
  >     }
  > }, 0, 60, TimeUnit.SECONDS);
  > 
  > private boolean acquireDistributedLock(String lockName) {
  >     try {
  >         // Use DynamoDB conditional write for distributed locking
  >         Map<String, AttributeValue> item = new HashMap<>();
  >         item.put("lockName", AttributeValue.builder().s(lockName).build());
  >         item.put("owner", AttributeValue.builder().s(getInstanceId()).build());
  >         item.put("expiresAt", AttributeValue.builder().n(String.valueOf(Instant.now().plusSeconds(120).getEpochSecond())).build());
  >         
  >         PutItemRequest putRequest = PutItemRequest.builder()
  >             .tableName("DistributedLocks")
  >             .item(item)
  >             .conditionExpression("attribute_not_exists(lockName) OR expiresAt < :now")
  >             .expressionAttributeValues(Map.of(
  >                 ":now", AttributeValue.builder().n(String.valueOf(Instant.now().getEpochSecond())).build()
  >             ))
  >             .build();
  >         
  >         dynamoDbClient.putItem(putRequest);
  >         return true;
  >     } catch (ConditionalCheckFailedException e) {
  >         return false; // Lock already held
  >     }
  > }
  > ```
  > 
  > **After Option 2 (AWS EventBridge Scheduler - fully managed, distributed):**
  > 
  > **EventBridge rule (CloudFormation):**
  > ```yaml
  > Resources:
  >   ProcessExpiredRecordsRule:
  >     Type: AWS::Events::Rule
  >     Properties:
  >       Name: process-expired-records-every-minute
  >       Description: Triggers Lambda to process expired records
  >       ScheduleExpression: rate(1 minute)
  >       State: ENABLED
  >       Targets:
  >         - Arn: !GetAtt ProcessExpiredRecordsFunction.Arn
  >           Id: ProcessExpiredRecordsTarget
  > 
  >   ProcessExpiredRecordsFunction:
  >     Type: AWS::Lambda::Function
  >     Properties:
  >       FunctionName: process-expired-records
  >       Runtime: java17
  >       Handler: com.myapp.handlers.ProcessExpiredRecordsHandler::handleRequest
  >       Code:
  >         S3Bucket: my-lambda-code-bucket
  >         S3Key: functions/process-expired-records.jar
  >       Timeout: 300
  >       MemorySize: 512
  >       Role: !GetAtt LambdaExecutionRole.Arn
  > 
  >   PermissionForEventsToInvokeLambda:
  >     Type: AWS::Lambda::Permission
  >     Properties:
  >       FunctionName: !Ref ProcessExpiredRecordsFunction
  >       Action: lambda:InvokeFunction
  >       Principal: events.amazonaws.com
  >       SourceArn: !GetAtt ProcessExpiredRecordsRule.Arn
  > ```
  > 
  > **Lambda handler (Java):**
  > ```java
  > package com.myapp.handlers;
  > 
  > import com.amazonaws.services.lambda.runtime.Context;
  > import com.amazonaws.services.lambda.runtime.RequestHandler;
  > import java.time.Instant;
  > 
  > public class ProcessExpiredRecordsHandler implements RequestHandler<Object, String> {
  >     @Override
  >     public String handleRequest(Object input, Context context) {
  >         context.getLogger().log("Processing expired records at " + Instant.now());
  >         
  >         // Query DynamoDB for expired records
  >         QueryRequest queryRequest = QueryRequest.builder()
  >             .tableName("Records")
  >             .indexName("status-expiresAt-index")
  >             .keyConditionExpression("#status = :active AND expiresAt < :now")
  >             .expressionAttributeNames(Map.of("#status", "status"))
  >             .expressionAttributeValues(Map.of(
  >                 ":active", AttributeValue.builder().s("active").build(),
  >                 ":now", AttributeValue.builder().n(String.valueOf(Instant.now().getEpochSecond())).build()
  >             ))
  >             .build();
  >         
  >         QueryResponse response = dynamoDbClient.query(queryRequest);
  >         
  >         for (Map<String, AttributeValue> item : response.items()) {
  >             // Process each expired record
  >             String recordId = item.get("id").s();
  >             context.getLogger().log("Processing record: " + recordId);
  >             // Update status, send notifications, etc.
  >         }
  >         
  >         return "Processed " + response.count() + " expired records";
  >     }
  > }
  > ```
  > 
  > ---
  > ### Step 4: Standardize JVM timezone to UTC in all deployments
  > 
  > **Dockerfile:**
  > ```dockerfile
  > FROM public.ecr.aws/amazoncorretto/amazoncorretto:17-al2-jdk
  > 
  > # Set system timezone to UTC
  > ENV TZ=UTC
  > RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
  > 
  > # Set JVM timezone explicitly
  > ENV JAVA_OPTS="-Duser.timezone=UTC -XX:+UseG1GC"
  > 
  > WORKDIR /app
  > COPY target/myapp.jar /app/app.jar
  > 
  > ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
  > ```
  > 
  > **ECS task definition (ensure consistent timezone):**
  > ```json
  > {
  >   "containerDefinitions": [
  >     {
  >       "name": "myapp",
  >       "image": "123456789012.dkr.ecr.us-east-1.amazonaws.com/myapp:latest",
  >       "environment": [
  >         {
  >           "name": "TZ",
  >           "value": "UTC"
  >         },
  >         {
  >           "name": "JAVA_OPTS",
  >           "value": "-Duser.timezone=UTC"
  >         }
  >       ]
  >     }
  >   ]
  > }
  > ```
  > 
  > **Spring Boot application.yml:**
  > ```yaml
  > spring:
  >   jackson:
  >     time-zone: UTC
  >     serialization:
  >       write-dates-as-timestamps: false # Use ISO 8601 strings
  > 
  > logging:
  >   pattern:
  >     console: "%d{yyyy-MM-dd'T'HH:mm:ss.SSSXXX, UTC} %level %logger{36} - %msg%n"
  > ```
  > 
  > ---
  > ### Step 5: Use AWS Time Sync Service for clock synchronization
  > 
  > EC2 and ECS instances should use NTP to synchronize with AWS Time Sync Service (169.254.169.123) to prevent clock drift.
  > 
  > **EC2 user data script (Amazon Linux 2):**
  > ```bash
  > #!/bin/bash
  > # Configure chrony to use AWS Time Sync Service
  > cat > /etc/chrony.conf <<EOF
  > server 169.254.169.123 prefer iburst minpoll 4 maxpoll 4
  > driftfile /var/lib/chrony/drift
  > makestep 1.0 3
  > rtcsync
  > EOF
  > 
  > systemctl restart chronyd
  > systemctl enable chronyd
  > 
  > # Verify sync
  > chronyc sources
  > ```
  > 
  > **ECS container (use host's time via volume mount):**
  > ```json
  > {
  >   "containerDefinitions": [
  >     {
  >       "mountPoints": [
  >         {
  >           "sourceVolume": "tz-config",
  >           "containerPath": "/etc/localtime",
  >           "readOnly": true
  >         }
  >       ]
  >     }
  >   ],
  >   "volumes": [
  >     {
  >       "name": "tz-config",
  >       "host": {
  >         "sourcePath": "/usr/share/zoneinfo/UTC"
  >       }
  >     }
  >   ]
  > }
  > ```
  > 
  > ---
  > ### Step 6: Common pitfalls
  > 1. **Mixed legacy and new APIs**: Gradually migrate all Date/Calendar usage to java.time; avoid conversions between `Date.from(instant.toEpochMilli())` in production code.
  > 2. **Database column types**: Use `TIMESTAMP WITH TIME ZONE` (PostgreSQL) or store as `BIGINT` Unix epoch (DynamoDB, MySQL) to avoid ambiguity.
  > 3. **JSON serialization**: Configure Jackson to serialize `Instant` as ISO 8601 strings, not Unix timestamps: `@JsonFormat(shape = JsonFormat.Shape.STRING)`.
  > 4. **EventBridge vs Timer**: EventBridge has eventual consistency (slight delay in rule triggering); for sub-second precision, use ScheduledExecutorService with distributed locking.
  > 5. **Timezone display**: Never use `TimeZone.getDefault()` or `ZoneId.systemDefault()` in business logic; only in UI layer with explicit user preference.
  > 6. **Clock skew in distributed systems**: For distributed transactions, use DynamoDB's server-side timestamps (`attribute_not_exists()` conditions) or AWS SQS message timestamps instead of client clocks.
  > 7. **Testing**: Inject `Clock` instances in constructors to enable time-based testing: `Clock.fixed(Instant.parse("2026-04-15T12:00:00Z"), ZoneOffset.UTC)`.

### cr-java-0113 - Lack of Externalized Secrets

- category: configuration-management
- severity: critical
- remediationName: Migrate hardcoded secrets to AWS Secrets Manager with automatic rotation
- remediationDesc: Replace embedded credentials, API keys, and encryption keys with AWS Secrets Manager, enabling centralized secret management, automatic rotation, and audit logging while eliminating security vulnerabilities from source code.
- remediationDetail:

  > **Root Cause:**
  > Applications frequently embed sensitive credentials directly in source code, configuration files (application.properties, application.yml), or environment variables committed to version control. This practice creates severe security risks including credential exposure through code repositories, inability to rotate secrets without redeployment, lack of access auditing, and violation of security compliance standards (SOC 2, PCI-DSS, HIPAA). In cloud environments, these hardcoded secrets prevent proper secret lifecycle management, complicate credential rotation, and increase the attack surface.
  > 
  > AWS Secrets Manager provides secure, centralized storage for secrets with built-in rotation capabilities, encryption at rest using AWS KMS, fine-grained IAM access control, and comprehensive audit logging through CloudTrail. Migrating to Secrets Manager eliminates hardcoded secrets and enables zero-trust security architectures.
  > 
  > ---
  > ### Step 1: Identify all hardcoded secrets in codebase
  > Search for these patterns:
  > - Database credentials: `jdbc:mysql://host:3306/db?user=admin&password=secret123`
  > - API keys: `api.key=sk_live_abc123xyz789`
  > - AWS access keys: `aws.accessKeyId=AKIAIOSFODNN7EXAMPLE`
  > - Encryption keys: `encryption.key=AES256:a1b2c3d4e5f6...`
  > - OAuth tokens: `oauth.token=Bearer eyJhbGc...`
  > - Service passwords: `service.password=P@ssw0rd123`
  > 
  > ---
  > ### Step 2: Add AWS Secrets Manager SDK dependency
  > 
  > **Maven (pom.xml):**
  > ```xml
  > <dependency>
  >     <groupId>software.amazon.awssdk</groupId>
  >     <artifactId>secretsmanager</artifactId>
  >     <version>2.20.26</version>
  > </dependency>
  > ```
  > 
  > **Gradle (build.gradle):**
  > ```gradle
  > implementation 'software.amazon.awssdk:secretsmanager:2.20.26'
  > ```
  > 
  > ---
  > ### Step 3: Replace hardcoded database credentials
  > 
  > **Before:**
  > ```java
  > import java.sql.Connection;
  > import java.sql.DriverManager;
  > 
  > public class DatabaseConnection {
  >     // SECURITY VULNERABILITY: Credentials in source code
  >     private static final String DB_URL = "jdbc:postgresql://db.example.com:5432/mydb";
  >     private static final String DB_USER = "app_user";
  >     private static final String DB_PASSWORD = "HardcodedPassword123!";
  >     
  >     public Connection getConnection() throws Exception {
  >         return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
  >     }
  > }
  > ```
  > 
  > **After:**
  > ```java
  > import com.fasterxml.jackson.databind.JsonNode;
  > import com.fasterxml.jackson.databind.ObjectMapper;
  > import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
  > import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
  > import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;
  > import java.sql.Connection;
  > import java.sql.DriverManager;
  > import java.util.Map;
  > import java.util.concurrent.ConcurrentHashMap;
  > 
  > public class DatabaseConnection {
  >     private static final String SECRET_NAME = "prod/myapp/database";
  >     private final SecretsManagerClient secretsClient;
  >     private final ObjectMapper objectMapper;
  >     private final Map<String, CachedSecret> secretCache;
  >     
  >     public DatabaseConnection() {
  >         // AWS SDK automatically uses IAM role credentials
  >         this.secretsClient = SecretsManagerClient.builder()
  >             .region(Region.of(System.getenv("AWS_REGION")))
  >             .build();
  >         this.objectMapper = new ObjectMapper();
  >         this.secretCache = new ConcurrentHashMap<>();
  >     }
  >     
  >     public Connection getConnection() throws Exception {
  >         DatabaseCredentials creds = getDatabaseCredentials();
  >         String jdbcUrl = String.format(
  >             "jdbc:postgresql://%s:%d/%s",
  >             creds.getHost(),
  >             creds.getPort(),
  >             creds.getDatabase()
  >         );
  >         return DriverManager.getConnection(jdbcUrl, creds.getUsername(), creds.getPassword());
  >     }
  >     
  >     private DatabaseCredentials getDatabaseCredentials() throws Exception {
  >         CachedSecret cached = secretCache.get(SECRET_NAME);
  >         
  >         // Cache secrets for 5 minutes to reduce API calls
  >         if (cached != null && !cached.isExpired(300)) {
  >             return cached.getCredentials();
  >         }
  >         
  >         GetSecretValueRequest request = GetSecretValueRequest.builder()
  >             .secretId(SECRET_NAME)
  >             .build();
  >         
  >         GetSecretValueResponse response = secretsClient.getSecretValue(request);
  >         String secretString = response.secretString();
  >         
  >         // Parse JSON secret
  >         JsonNode secretJson = objectMapper.readTree(secretString);
  >         DatabaseCredentials creds = new DatabaseCredentials(
  >             secretJson.get("host").asText(),
  >             secretJson.get("port").asInt(),
  >             secretJson.get("database").asText(),
  >             secretJson.get("username").asText(),
  >             secretJson.get("password").asText()
  >         );
  >         
  >         secretCache.put(SECRET_NAME, new CachedSecret(creds));
  >         return creds;
  >     }
  > }
  > 
  > class DatabaseCredentials {
  >     private final String host;
  >     private final int port;
  >     private final String database;
  >     private final String username;
  >     private final String password;
  >     
  >     // Constructor, getters
  >     public DatabaseCredentials(String host, int port, String database, 
  >                               String username, String password) {
  >         this.host = host;
  >         this.port = port;
  >         this.database = database;
  >         this.username = username;
  >         this.password = password;
  >     }
  >     
  >     public String getHost() { return host; }
  >     public int getPort() { return port; }
  >     public String getDatabase() { return database; }
  >     public String getUsername() { return username; }
  >     public String getPassword() { return password; }
  > }
  > 
  > class CachedSecret {
  >     private final DatabaseCredentials credentials;
  >     private final long timestamp;
  >     
  >     public CachedSecret(DatabaseCredentials credentials) {
  >         this.credentials = credentials;
  >         this.timestamp = System.currentTimeMillis();
  >     }
  >     
  >     public boolean isExpired(int ttlSeconds) {
  >         return (System.currentTimeMillis() - timestamp) > (ttlSeconds * 1000L);
  >     }
  >     
  >     public DatabaseCredentials getCredentials() {
  >         return credentials;
  >     }
  > }
  > ```
  > 
  > ---
  > ### Step 4: Replace hardcoded API keys
  > 
  > **Before:**
  > ```java
  > public class PaymentService {
  >     // SECURITY VULNERABILITY: API key in source code
  >     private static final String STRIPE_API_KEY = "sk_live_51HqK2jL...";
  >     
  >     public void processPayment(PaymentRequest request) {
  >         Stripe.apiKey = STRIPE_API_KEY;
  >         // Process payment
  >     }
  > }
  > ```
  > 
  > **After:**
  > ```java
  > import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
  > import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
  > import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;
  > 
  > public class PaymentService {
  >     private final SecretsManagerClient secretsClient;
  >     private volatile String cachedApiKey;
  >     private volatile long lastFetchTime;
  >     private static final long CACHE_TTL_MS = 300_000; // 5 minutes
  >     
  >     public PaymentService() {
  >         this.secretsClient = SecretsManagerClient.builder().build();
  >     }
  >     
  >     public void processPayment(PaymentRequest request) {
  >         String apiKey = getStripeApiKey();
  >         Stripe.apiKey = apiKey;
  >         // Process payment
  >     }
  >     
  >     private String getStripeApiKey() {
  >         long now = System.currentTimeMillis();
  >         
  >         if (cachedApiKey == null || (now - lastFetchTime) > CACHE_TTL_MS) {
  >             synchronized (this) {
  >                 if (cachedApiKey == null || (now - lastFetchTime) > CACHE_TTL_MS) {
  >                     GetSecretValueRequest request = GetSecretValueRequest.builder()
  >                         .secretId("prod/myapp/stripe-api-key")
  >                         .build();
  >                     
  >                     GetSecretValueResponse response = secretsClient.getSecretValue(request);
  >                     cachedApiKey = response.secretString();
  >                     lastFetchTime = now;
  >                 }
  >             }
  >         }
  >         
  >         return cachedApiKey;
  >     }
  > }
  > ```
  > 
  > ---
  > ### Step 5: Create secrets in AWS Secrets Manager
  > 
  > **Using AWS CLI:**
  > ```bash
  > # Create database credentials secret
  > aws secretsmanager create-secret \
  >     --name prod/myapp/database \
  >     --description "Production database credentials" \
  >     --secret-string '{
  >         "host": "mydb.cluster-abc123.us-east-1.rds.amazonaws.com",
  >         "port": 5432,
  >         "database": "myapp",
  >         "username": "app_user",
  >         "password": "GeneratedStrongPassword123!"
  >     }' \
  >     --region us-east-1
  > 
  > # Create API key secret
  > aws secretsmanager create-secret \
  >     --name prod/myapp/stripe-api-key \
  >     --description "Stripe API key for payment processing" \
  >     --secret-string "sk_live_51HqK2jL..." \
  >     --region us-east-1
  > 
  > # Create encryption key secret
  > aws secretsmanager create-secret \
  >     --name prod/myapp/encryption-key \
  >     --description "AES-256 encryption key" \
  >     --secret-string '{"key": "base64EncodedKey...", "algorithm": "AES256"}' \
  >     --region us-east-1
  > ```
  > 
  > **Using CloudFormation:**
  > ```yaml
  > Resources:
  >   DatabaseSecret:
  >     Type: AWS::SecretsManager::Secret
  >     Properties:
  >       Name: prod/myapp/database
  >       Description: Production database credentials
  >       SecretString: !Sub |
  >         {
  >           "host": "${DatabaseCluster.Endpoint.Address}",
  >           "port": ${DatabaseCluster.Endpoint.Port},
  >           "database": "myapp",
  >           "username": "app_user",
  >           "password": "${DatabasePassword}"
  >         }
  >       KmsKeyId: !Ref SecretsKMSKey
  > 
  >   StripeApiKeySecret:
  >     Type: AWS::SecretsManager::Secret
  >     Properties:
  >       Name: prod/myapp/stripe-api-key
  >       Description: Stripe API key
  >       SecretString: !Ref StripeApiKey
  >       KmsKeyId: !Ref SecretsKMSKey
  > 
  >   SecretsKMSKey:
  >     Type: AWS::KMS::Key
  >     Properties:
  >       Description: KMS key for encrypting application secrets
  >       KeyPolicy:
  >         Version: '2012-10-17'
  >         Statement:
  >           - Sid: Enable IAM User Permissions
  >             Effect: Allow
  >             Principal:
  >               AWS: !Sub 'arn:aws:iam::${AWS::AccountId}:root'
  >             Action: 'kms:*'
  >             Resource: '*'
  >           - Sid: Allow ECS Task Role
  >             Effect: Allow
  >             Principal:
  >               AWS: !GetAtt ECSTaskRole.Arn
  >             Action:
  >               - 'kms:Decrypt'
  >               - 'kms:DescribeKey'
  >             Resource: '*'
  > ```
  > 
  > ---
  > ### Step 6: Configure IAM permissions
  > 
  > **IAM Policy for ECS Task Role:**
  > ```json
  > {
  >   "Version": "2012-10-17",
  >   "Statement": [
  >     {
  >       "Effect": "Allow",
  >       "Action": [
  >         "secretsmanager:GetSecretValue",
  >         "secretsmanager:DescribeSecret"
  >       ],
  >       "Resource": [
  >         "arn:aws:secretsmanager:us-east-1:123456789012:secret:prod/myapp/*"
  >       ]
  >     },
  >     {
  >       "Effect": "Allow",
  >       "Action": [
  >         "kms:Decrypt",
  >         "kms:DescribeKey"
  >       ],
  >       "Resource": "arn:aws:kms:us-east-1:123456789012:key/12345678-1234-1234-1234-123456789012"
  >     }
  >   ]
  > }
  > ```
  > 
  > ---
  > ### Step 7: Enable automatic secret rotation
  > 
  > **Rotation Lambda for RDS credentials:**
  > ```yaml
  > Resources:
  >   SecretRotationSchedule:
  >     Type: AWS::SecretsManager::RotationSchedule
  >     Properties:
  >       SecretId: !Ref DatabaseSecret
  >       RotationLambdaARN: !GetAtt SecretRotationFunction.Arn
  >       RotationRules:
  >         AutomaticallyAfterDays: 30
  > 
  >   SecretRotationFunction:
  >     Type: AWS::Serverless::Function
  >     Properties:
  >       Runtime: python3.9
  >       Handler: index.lambda_handler
  >       CodeUri: ./rotation-function
  >       Environment:
  >         Variables:
  >           DB_CLUSTER_ARN: !GetAtt DatabaseCluster.ClusterArn
  >       Policies:
  >         - AWSSecretsManagerRotationPolicy:
  >             FunctionName: !Ref SecretRotationFunction
  >         - Statement:
  >             - Effect: Allow
  >               Action:
  >                 - rds:ModifyDBClusterParameterGroup
  >                 - rds:DescribeDBClusters
  >               Resource: !GetAtt DatabaseCluster.ClusterArn
  > ```
  > 
  > ---
  > ### Step 8: Implement secret refresh mechanism
  > 
  > **Background refresh thread:**
  > ```java
  > import java.util.concurrent.Executors;
  > import java.util.concurrent.ScheduledExecutorService;
  > import java.util.concurrent.TimeUnit;
  > 
  > public class SecretRefreshManager {
  >     private final SecretsManagerClient client;
  >     private final ScheduledExecutorService scheduler;
  >     private volatile Map<String, String> secrets;
  >     
  >     public SecretRefreshManager(List<String> secretNames) {
  >         this.client = SecretsManagerClient.builder().build();
  >         this.secrets = new ConcurrentHashMap<>();
  >         this.scheduler = Executors.newScheduledThreadPool(1);
  >         
  >         // Initial load
  >         refreshSecrets(secretNames);
  >         
  >         // Schedule refresh every 5 minutes
  >         scheduler.scheduleAtFixedRate(
  >             () -> refreshSecrets(secretNames),
  >             5, 5, TimeUnit.MINUTES
  >         );
  >     }
  >     
  >     private void refreshSecrets(List<String> secretNames) {
  >         for (String secretName : secretNames) {
  >             try {
  >                 GetSecretValueResponse response = client.getSecretValue(
  >                     GetSecretValueRequest.builder()
  >                         .secretId(secretName)
  >                         .build()
  >                 );
  >                 secrets.put(secretName, response.secretString());
  >             } catch (Exception e) {
  >                 // Log error but don't fail - keep using cached value
  >                 logger.error("Failed to refresh secret: " + secretName, e);
  >             }
  >         }
  >     }
  >     
  >     public String getSecret(String secretName) {
  >         return secrets.get(secretName);
  >     }
  >     
  >     public void shutdown() {
  >         scheduler.shutdown();
  >         client.close();
  >     }
  > }
  > ```
  > 
  > ---
  > ### Common Pitfalls:
  > 1. **Not caching secrets:** Fetching on every request causes rate limiting and latency; cache for 5-10 minutes
  > 2. **Missing IAM permissions:** Task role needs `secretsmanager:GetSecretValue` and `kms:Decrypt` permissions
  > 3. **Hardcoding secret names:** Use environment variables for secret ARNs/names to support different environments
  > 4. **Not handling rotation:** Implement connection pool draining when secrets rotate
  > 5. **Exposing secrets in logs:** Never log secret values; use structured logging with secret filtering
  > 6. **Cross-region access:** Secrets Manager is region-specific; replicate secrets if multi-region
  > 7. **Cost optimization:** Excessive API calls cost money; implement proper caching and batching
  > 8. **Version management:** Use version stages (AWSCURRENT, AWSPENDING) during rotation for zero-downtime updates

### cr-java-0117 - Missing Graceful Shutdown Hooks

- category: resource-management
- severity: high
- remediationName: Implement JVM shutdown hooks for graceful termination in EKS/ECS
- remediationDesc: Add Runtime shutdown hooks to handle SIGTERM signals from Kubernetes (EKS) or ECS orchestrators. This ensures proper cleanup of resources, completion of in-flight requests, and graceful deregistration from load balancers during pod/task termination.
- remediationDetail:

  > ### Root Cause
  > 
  > Container orchestrators (Amazon EKS, ECS) manage application lifecycle through Unix signals:
  > - **SIGTERM**: Polite shutdown request ("please terminate gracefully")
  > - **SIGKILL**: Forced termination after grace period (default 30s in Kubernetes, 120s in ECS)
  > 
  > When orchestrators scale down, update deployments, or replace unhealthy containers, they:
  > 1. Send SIGTERM to the application process
  > 2. Wait for the configured grace period (e.g., `terminationGracePeriodSeconds: 30`)
  > 3. Send SIGKILL if the process hasn't exited
  > 
  > Without graceful shutdown handling:
  > - **In-flight requests fail**: HTTP requests being processed are abruptly terminated, returning 502/504 errors to clients
  > - **Data corruption**: Database transactions may be incomplete, message processing half-finished
  > - **Resource leaks**: Database connections, file handles, thread pools remain open
  > - **Load balancer errors**: ALB/NLB target health checks fail immediately, causing connection resets
  > - **Distributed system inconsistency**: Service mesh sidecars (Envoy) terminate before app, dropping requests
  > 
  > Java applications don't handle SIGTERM by default—the JVM terminates immediately when it receives the signal, bypassing servlet container shutdown procedures.
  > 
  > ---
  > 
  > ### Step 1: Identify shutdown-critical resources
  > 
  > Audit the application for resources requiring cleanup:
  > - HTTP server (Tomcat, Jetty, Undertow)
  > - Database connection pools (HikariCP, C3P0)
  > - Message queue consumers (SQS, RabbitMQ, Kafka)
  > - Thread pools and ExecutorServices
  > - Open file handles and streams
  > - Cache connections (Redis, Memcached)
  > - Health check endpoints
  > 
  > ---
  > 
  > ### Step 2: Implement shutdown hook for Spring Boot applications
  > 
  > **Before (no graceful shutdown):**
  > ```java
  > @SpringBootApplication
  > public class Application {
  >     public static void main(String[] args) {
  >         SpringApplication.run(Application.class, args);
  >         // SIGTERM kills JVM immediately - no cleanup
  >     }
  > }
  > ```
  > 
  > **After (with Spring Boot 2.3+ graceful shutdown):**
  > 
  > **application.yml:**
  > ```yaml
  > server:
  >   shutdown: graceful  # Enable graceful shutdown
  >   
  > spring:
  >   lifecycle:
  >     timeout-per-shutdown-phase: 25s  # Must be < K8s terminationGracePeriodSeconds
  > 
  > management:
  >   endpoint:
  >     health:
  >       probes:
  >         enabled: true  # Enable liveness/readiness probes
  >   health:
  >     livenessState:
  >       enabled: true
  >     readinessState:
  >       enabled: true
  > ```
  > 
  > **Java configuration:**
  > ```java
  > import org.springframework.boot.SpringApplication;
  > import org.springframework.boot.autoconfigure.SpringBootApplication;
  > import org.springframework.context.ConfigurableApplicationContext;
  > import jakarta.annotation.PreDestroy;
  > import org.slf4j.Logger;
  > import org.slf4j.LoggerFactory;
  > 
  > @SpringBootApplication
  > public class Application {
  >     
  >     private static final Logger log = LoggerFactory.getLogger(Application.class);
  >     
  >     public static void main(String[] args) {
  >         ConfigurableApplicationContext context = 
  >             SpringApplication.run(Application.class, args);
  >         
  >         // Register JVM shutdown hook
  >         Runtime.getRuntime().addShutdownHook(new Thread(() -> {
  >             log.info("SIGTERM received - initiating graceful shutdown");
  >             
  >             try {
  >                 // Spring Boot handles shutdown automatically via context.close()
  >                 // This hook is for non-Spring managed resources
  >                 cleanupCustomResources();
  >                 
  >             } catch (Exception e) {
  >                 log.error("Error during shutdown", e);
  >             }
  >         }, "shutdown-hook"));
  >     }
  >     
  >     private static void cleanupCustomResources() {
  >         log.info("Cleaning up custom resources");
  >         // Additional cleanup logic
  >     }
  > }
  > ```
  > 
  > ---
  > 
  > ### Step 3: Implement graceful shutdown for non-Spring applications
  > 
  > **For standalone Tomcat/Jetty:**
  > ```java
  > import org.eclipse.jetty.server.Server;
  > import org.eclipse.jetty.server.ServerConnector;
  > import org.eclipse.jetty.servlet.ServletContextHandler;
  > import org.slf4j.Logger;
  > import org.slf4j.LoggerFactory;
  > 
  > public class JettyApplication {
  >     
  >     private static final Logger log = LoggerFactory.getLogger(JettyApplication.class);
  >     private static Server server;
  >     
  >     public static void main(String[] args) throws Exception {
  >         server = new Server();
  >         
  >         ServerConnector connector = new ServerConnector(server);
  >         connector.setPort(8080);
  >         server.addConnector(connector);
  >         
  >         ServletContextHandler context = new ServletContextHandler();
  >         context.setContextPath("/");
  >         server.setHandler(context);
  >         
  >         // Register shutdown hook BEFORE starting server
  >         Runtime.getRuntime().addShutdownHook(new Thread(() -> {
  >             log.info("Shutdown signal received");
  >             try {
  >                 // Stop accepting new requests
  >                 log.info("Stopping server connector");
  >                 connector.close();
  >                 
  >                 // Wait for in-flight requests to complete
  >                 log.info("Waiting for active requests to complete");
  >                 server.setStopTimeout(20000); // 20 seconds
  >                 server.stop();
  >                 
  >                 log.info("Server stopped gracefully");
  >             } catch (Exception e) {
  >                 log.error("Error during graceful shutdown", e);
  >             }
  >         }, "jetty-shutdown"));
  >         
  >         server.start();
  >         log.info("Jetty server started on port 8080");
  >         server.join();
  >     }
  > }
  > ```
  > 
  > ---
  > 
  > ### Step 4: Implement graceful shutdown for background workers
  > 
  > **SQS message consumer:**
  > ```java
  > import software.amazon.awssdk.services.sqs.SqsClient;
  > import software.amazon.awssdk.services.sqs.model.*;
  > import java.util.concurrent.atomic.AtomicBoolean;
  > import java.util.concurrent.ExecutorService;
  > import java.util.concurrent.Executors;
  > import java.util.concurrent.TimeUnit;
  > 
  > @Service
  > public class SqsMessageProcessor {
  >     
  >     private static final Logger log = LoggerFactory.getLogger(SqsMessageProcessor.class);
  >     private final SqsClient sqsClient;
  >     private final AtomicBoolean shutdownRequested = new AtomicBoolean(false);
  >     private final ExecutorService executor = Executors.newFixedThreadPool(10);
  >     
  >     @PostConstruct
  >     public void startProcessing() {
  >         String queueUrl = System.getenv("SQS_QUEUE_URL");
  >         
  >         // Register shutdown hook
  >         Runtime.getRuntime().addShutdownHook(new Thread(() -> {
  >             log.info("Shutting down SQS processor");
  >             shutdownRequested.set(true);
  >             
  >             try {
  >                 // Stop accepting new messages
  >                 executor.shutdown();
  >                 
  >                 // Wait for in-flight messages to complete
  >                 if (!executor.awaitTermination(20, TimeUnit.SECONDS)) {
  >                     log.warn("Forcing executor shutdown");
  >                     executor.shutdownNow();
  >                 }
  >                 
  >                 log.info("SQS processor stopped gracefully");
  >             } catch (InterruptedException e) {
  >                 log.error("Shutdown interrupted", e);
  >                 Thread.currentThread().interrupt();
  >             }
  >         }, "sqs-shutdown"));
  >         
  >         // Message processing loop
  >         while (!shutdownRequested.get()) {
  >             try {
  >                 ReceiveMessageResponse response = sqsClient.receiveMessage(
  >                     ReceiveMessageRequest.builder()
  >                         .queueUrl(queueUrl)
  >                         .maxNumberOfMessages(10)
  >                         .waitTimeSeconds(20) // Long polling
  >                         .build()
  >                 );
  >                 
  >                 for (Message message : response.messages()) {
  >                     if (shutdownRequested.get()) {
  >                         log.info("Shutdown requested - stopping message fetch");
  >                         break;
  >                     }
  >                     
  >                     executor.submit(() -> processMessage(message, queueUrl));
  >                 }
  >                 
  >             } catch (Exception e) {
  >                 if (!shutdownRequested.get()) {
  >                     log.error("Error receiving messages", e);
  >                 }
  >             }
  >         }
  >     }
  >     
  >     private void processMessage(Message message, String queueUrl) {
  >         try {
  >             // Process message
  >             log.info("Processing message: {}", message.messageId());
  >             // ... business logic ...
  >             
  >             // Delete message after successful processing
  >             sqsClient.deleteMessage(DeleteMessageRequest.builder()
  >                 .queueUrl(queueUrl)
  >                 .receiptHandle(message.receiptHandle())
  >                 .build());
  >                 
  >         } catch (Exception e) {
  >             log.error("Error processing message", e);
  >         }
  >     }
  > }
  > ```
  > 
  > ---
  > 
  > ### Step 5: Configure Kubernetes graceful shutdown
  > 
  > **Deployment manifest:**
  > ```yaml
  > apiVersion: apps/v1
  > kind: Deployment
  > metadata:
  >   name: java-app
  > spec:
  >   replicas: 3
  >   strategy:
  >     type: RollingUpdate
  >     rollingUpdate:
  >       maxUnavailable: 1
  >       maxSurge: 1
  >   template:
  >     spec:
  >       containers:
  >       - name: app
  >         image: myapp:latest
  >         ports:
  >         - containerPort: 8080
  >           name: http
  >         
  >         # Readiness probe - stops receiving traffic during shutdown
  >         readinessProbe:
  >           httpGet:
  >             path: /actuator/health/readiness
  >             port: 8080
  >           initialDelaySeconds: 10
  >           periodSeconds: 5
  >           failureThreshold: 1
  >         
  >         # Liveness probe - prevents restart loops
  >         livenessProbe:
  >           httpGet:
  >             path: /actuator/health/liveness
  >             port: 8080
  >           initialDelaySeconds: 30
  >           periodSeconds: 10
  >           failureThreshold: 3
  >         
  >         # Lifecycle hooks
  >         lifecycle:
  >           preStop:
  >             exec:
  >               # Sleep to allow load balancer to deregister
  >               command: ["/bin/sh", "-c", "sleep 5"]
  >       
  >       # CRITICAL: Graceful termination period
  >       terminationGracePeriodSeconds: 30
  > ```
  > 
  > **Explanation:**
  > 1. **preStop hook**: Delays SIGTERM by 5s to allow AWS ALB target deregistration (takes 1-5s)
  > 2. **terminationGracePeriodSeconds**: Total time K8s waits before SIGKILL (must exceed app shutdown time)
  > 3. **Readiness probe**: Fails immediately when shutdown starts, removing pod from service endpoints
  > 
  > ---
  > 
  > ### Step 6: Configure ECS graceful shutdown
  > 
  > **Task definition:**
  > ```json
  > {
  >   "family": "java-app",
  >   "containerDefinitions": [
  >     {
  >       "name": "app",
  >       "image": "myapp:latest",
  >       "stopTimeout": 120,
  >       "healthCheck": {
  >         "command": [
  >           "CMD-SHELL",
  >           "curl -f http://localhost:8080/actuator/health || exit 1"
  >         ],
  >         "interval": 30,
  >         "timeout": 5,
  >         "retries": 3,
  >         "startPeriod": 60
  >       },
  >       "portMappings": [
  >         {
  >           "containerPort": 8080,
  >           "protocol": "tcp"
  >         }
  >       ]
  >     }
  >   ],
  >   "requiresCompatibilities": ["FARGATE"],
  >   "cpu": "1024",
  >   "memory": "2048"
  > }
  > ```
  > 
  > **Key parameter:**
  > - `stopTimeout`: Time ECS waits between SIGTERM and SIGKILL (default 30s, max 120s)
  > 
  > ---
  > 
  > ### Step 7: Implement health check state transitions
  > 
  > **Spring Boot Actuator:**
  > ```java
  > import org.springframework.boot.availability.AvailabilityChangeEvent;
  > import org.springframework.boot.availability.ReadinessState;
  > import org.springframework.context.ApplicationEventPublisher;
  > import org.springframework.stereotype.Component;
  > import jakarta.annotation.PreDestroy;
  > 
  > @Component
  > public class GracefulShutdownManager {
  >     
  >     private final ApplicationEventPublisher eventPublisher;
  >     
  >     public GracefulShutdownManager(ApplicationEventPublisher eventPublisher) {
  >         this.eventPublisher = eventPublisher;
  >     }
  >     
  >     @PreDestroy
  >     public void onShutdown() {
  >         // Mark application as NOT_READY - stops receiving traffic
  >         AvailabilityChangeEvent.publish(
  >             eventPublisher,
  >             this,
  >             ReadinessState.REFUSING_TRAFFIC
  >         );
  >         
  >         log.info("Application marked as NOT_READY - no longer receiving traffic");
  >         
  >         // Allow time for load balancer to deregister
  >         try {
  >             Thread.sleep(5000);
  >         } catch (InterruptedException e) {
  >             Thread.currentThread().interrupt();
  >         }
  >     }
  > }
  > ```
  > 
  > ---
  > 
  > ### Step 8: Configure AWS Application Load Balancer deregistration delay
  > 
  > **CDK configuration:**
  > ```typescript
  > import * as elbv2 from 'aws-cdk-lib/aws-elasticloadbalancingv2';
  > 
  > const targetGroup = new elbv2.ApplicationTargetGroup(this, 'AppTargetGroup', {
  >   vpc,
  >   port: 8080,
  >   protocol: elbv2.ApplicationProtocol.HTTP,
  >   targetType: elbv2.TargetType.IP,
  >   
  >   healthCheck: {
  >     path: '/actuator/health/readiness',
  >     interval: cdk.Duration.seconds(30),
  >     timeout: cdk.Duration.seconds(5),
  >     healthyThresholdCount: 2,
  >     unhealthyThresholdCount: 2,
  >   },
  >   
  >   // CRITICAL: Deregistration delay
  >   deregistrationDelay: cdk.Duration.seconds(10),
  > });
  > ```
  > 
  > **Terraform:**
  > ```hcl
  > resource "aws_lb_target_group" "app" {
  >   name     = "java-app-tg"
  >   port     = 8080
  >   protocol = "HTTP"
  >   vpc_id   = var.vpc_id
  >   
  >   health_check {
  >     path                = "/actuator/health/readiness"
  >     interval            = 30
  >     timeout             = 5
  >     healthy_threshold   = 2
  >     unhealthy_threshold = 2
  >   }
  >   
  >   # Deregistration delay - time ALB waits before removing target
  >   deregistration_delay = 10
  > }
  > ```
  > 
  > ---
  > 
  > ### Common Pitfalls
  > 
  > 1. **Insufficient termination grace period**: If app takes 25s to shut down but `terminationGracePeriodSeconds: 20`, SIGKILL interrupts cleanup.
  >    - **Solution**: Set grace period 5-10s higher than app shutdown time
  > 
  > 2. **Missing preStop delay**: Load balancer takes 1-5s to deregister targets. Without delay, new requests arrive during shutdown.
  >    - **Solution**: Add `sleep 5` in preStop hook
  > 
  > 3. **Database connection leaks**: Connection pools don't close automatically.
  >    ```java
  >    @PreDestroy
  >    public void closeDataSource() {
  >        if (dataSource instanceof HikariDataSource) {
  >            ((HikariDataSource) dataSource).close();
  >        }
  >    }
  >    ```
  > 
  > 4. **Thread pool executor not shut down**:
  >    ```java
  >    @PreDestroy
  >    public void shutdownExecutor() {
  >        executor.shutdown();
  >        try {
  >            if (!executor.awaitTermination(15, TimeUnit.SECONDS)) {
  >                executor.shutdownNow();
  >            }
  >        } catch (InterruptedException e) {
  >            executor.shutdownNow();
  >        }
  >    }
  >    ```
  > 
  > 5. **Health check continues returning 200 OK during shutdown**:
  >    - Use Spring Boot Actuator readiness probe that automatically returns 503 during shutdown
  > 
  > 6. **Service mesh sidecar terminates before app**: In Istio/App Mesh, sidecar may kill connections.
  >    - **Solution**: Add preStop hook to sidecar with longer delay:
  >    ```yaml
  >    annotations:
  >      sidecar.istio.io/proxyShutdownDurationSeconds: "30"
  >    ```
  > 
  > 7. **Ignoring interrupted exceptions**:
  >    ```java
  >    try {
  >        Thread.sleep(5000);
  >    } catch (InterruptedException e) {
  >        // WRONG: Ignoring interrupt
  >    }
  >    
  >    // CORRECT:
  >    catch (InterruptedException e) {
  >        Thread.currentThread().interrupt(); // Preserve interrupt status
  >        log.warn("Shutdown interrupted");
  >    }
  >    ```

## Blockers

| id | ruleId | filePath | beginLine | endLine | status |
|---|---|---|---|---|---|
| blocker-1 | cr-java-0069 | src/test/java/org/mybatis/jpetstore/mapper/AccountMapperTest.java | 86 | 86 | failed: Line 86 is the seeded sample login (ACID/ACID) of the in-memory HSQLDB data that AccountMapperTest asserts against; it is not a database credential and its value must match src/main/resources/database data, so reading it from AWS Secrets Manager would make this unit test depend on AWS (not run here) and change the test's assertions' data. |
| blocker-2 | cr-java-0096 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | 52 | 52 | failed: Line 52 is a static unmodifiable list of two constants (english, japanese) that never grows; moving it to ElastiCache for Redis (Jedis) would make rendering the account forms depend on the cache and add a new failure path without bounding anything, so no change was made. |
| blocker-3 | cr-java-0096 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | 54 | 54 | failed: Line 54 is a static unmodifiable list of five constant category names that never grows; moving it to ElastiCache for Redis would add a cache dependency and failure path without bounding anything, so no change was made. |
| blocker-4 | cr-java-0096 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | 57 | 57 | failed: Line 57 is a static unmodifiable list of three constant card types that never grows; moving it to ElastiCache for Redis would add a cache dependency and failure path without bounding anything, so no change was made. |
| blocker-5 | cr-java-0113 | src/test/java/org/mybatis/jpetstore/mapper/AccountMapperTest.java | 86 | 86 | failed: Same line 86 as blocker-1: the sample user password of the test fixture matches the seeded HSQLDB row; moving it to AWS Secrets Manager would make the test need AWS and a stored secret (not run here), so it was left as it is. |
| blocker-6 | cr-html-1003 | src/main/webapp/help.html | 23 | 23 | fixed |
| blocker-7 | cr-html-1003 | src/main/webapp/index.html | 23 | 23 | fixed |
| blocker-8 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | 22 | 22 | fixed |
| blocker-9 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | 90 | 90 | fixed |
| blocker-10 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | 98 | 98 | fixed |
| blocker-11 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | 111 | 111 | fixed |
| blocker-12 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | 157 | 157 | fixed |
| blocker-13 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | 178 | 178 | fixed |
| blocker-14 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java | 182 | 182 | fixed |
| blocker-15 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | 21 | 21 | fixed |
| blocker-16 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | 57 | 57 | fixed |
| blocker-17 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | 61 | 61 | fixed |
| blocker-18 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | 77 | 77 | fixed |
| blocker-19 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | 96 | 96 | fixed |
| blocker-20 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | 127 | 127 | fixed |
| blocker-21 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | 155 | 155 | fixed |
| blocker-22 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java | 186 | 186 | fixed |
| blocker-23 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | 22 | 22 | fixed |
| blocker-24 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | 75 | 75 | fixed |
| blocker-25 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | 99 | 99 | fixed |
| blocker-26 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | 112 | 112 | fixed |
| blocker-27 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | 140 | 140 | fixed |
| blocker-28 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | 149 | 149 | fixed |
| blocker-29 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | 199 | 199 | fixed |
| blocker-30 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | 203 | 203 | fixed |
| blocker-31 | cr-java-0065 | src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java | 222 | 222 | fixed |
| blocker-32 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java | 26 | 26 | fixed |
| blocker-33 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java | 69 | 69 | fixed |
| blocker-34 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java | 84 | 84 | fixed |
| blocker-35 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java | 114 | 114 | fixed |
| blocker-36 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java | 164 | 164 | fixed |
| blocker-37 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java | 181 | 181 | fixed |
| blocker-38 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java | 201 | 201 | fixed |
| blocker-39 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | 23 | 23 | fixed |
| blocker-40 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | 55 | 55 | fixed |
| blocker-41 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | 71 | 71 | fixed |
| blocker-42 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | 85 | 85 | fixed |
| blocker-43 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | 110 | 110 | fixed |
| blocker-44 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | 132 | 132 | fixed |
| blocker-45 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | 146 | 146 | fixed |
| blocker-46 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | 168 | 168 | fixed |
| blocker-47 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | 185 | 185 | fixed |
| blocker-48 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | 209 | 209 | fixed |
| blocker-49 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | 232 | 232 | fixed |
| blocker-50 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | 255 | 255 | fixed |
| blocker-51 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java | 271 | 271 | fixed |
| blocker-52 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | 27 | 27 | fixed |
| blocker-53 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | 58 | 58 | fixed |
| blocker-54 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | 73 | 73 | fixed |
| blocker-55 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | 88 | 88 | fixed |
| blocker-56 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | 123 | 123 | fixed |
| blocker-57 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | 146 | 146 | fixed |
| blocker-58 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | 188 | 188 | fixed |
| blocker-59 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | 236 | 236 | fixed |
| blocker-60 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | 250 | 250 | fixed |
| blocker-61 | cr-java-0065 | src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java | 272 | 272 | fixed |
| blocker-62 | cr-java-0083 | .mvn/wrapper/MavenWrapperDownloader.java | 29 | 29 | fixed |
| blocker-63 | cr-java-0083 | .mvn/wrapper/MavenWrapperDownloader.java | 97 | 97 | fixed |
| blocker-64 | cr-java-0097 | .mvn/wrapper/MavenWrapperDownloader.java | 98 | 98 | fixed |
| blocker-65 | cr-java-0111 | src/main/java/org/mybatis/jpetstore/domain/Order.java | 614 | 614 | fixed |
| blocker-66 | cr-java-0111 | src/test/java/org/mybatis/jpetstore/ScreenTransitionIT.java | 218 | 218 | fixed |
| blocker-67 | cr-java-0117 | .mvn/wrapper/MavenWrapperDownloader.java | 52 | 52 | fixed |
| blocker-68 | cr-java-0117 | .mvn/wrapper/MavenWrapperDownloader.java | 70 | 70 | fixed |
| blocker-69 | cr-java-0107 | pom.xml | 33 | 33 | fixed |
| blocker-70 | cr-java-0107 | pom.xml | 499 | 499 | fixed |

## Transformation summary

- blockerTypes: 10
- totalRulesProcessed: 10
- totalViolations: 70
- violationsResolved: 65
- violationsFailed: 5
- filesModified: 12
- successRate: 93
- description: Replaced HTTP session storage with Spring Session on ElastiCache for Redis, moved WAR packaging to an executable shaded jar with embedded Tomcat 9, added CSP meta tags, switched the order timestamp and test clock to UTC java.time, and gave the Maven wrapper downloader timeouts, a shutdown hook and no ThreadLocalRandom; all on Java 11 (release 11). Five blockers are reported failed: the constant lists (blocker-2, 3, 4) never grow and the test's sample login (blocker-1, 5) is seeded HSQLDB test data. Build: Maven 3.9.16 (downloaded from Maven Central into the work folder) on the installed JDK 21 compiled the code with release 11, because the parent pom enforces JDK 21+/Maven 3.9.16 and its formatter needs Java 17+; the 98 unit tests passed. ScreenTransitionIT (Selenide, needs Chrome and a deployed war) failed with SessionNotCreated here and was not run successfully; cargo no longer has a war to deploy since packaging is jar, so that integration test needs adapting to the jar. The executable jar was built (target removed afterwards) but the application, Redis/ElastiCache session storage and JSP rendering in the embedded server were not started or tested here. No Redis password is read (cloud-config forbids a credential in a plain environment variable); use an ElastiCache setup without AUTH or extend with Secrets Manager. Existing Dockerfile and docker-compose.yaml were not touched. Leftover secrets: none found outside the blockers.

## Changes made

- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-8, cr-java-0065 HTTP Session State Storage, line 22: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-9, cr-java-0065 HTTP Session State Storage, line 90: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-10, cr-java-0065 HTTP Session State Storage, line 98: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-11, cr-java-0065 HTTP Session State Storage, line 111: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-12, cr-java-0065 HTTP Session State Storage, line 157: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-13, cr-java-0065 HTTP Session State Storage, line 178: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-14, cr-java-0065 HTTP Session State Storage, line 182: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-23, cr-java-0065 HTTP Session State Storage, line 22: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-24, cr-java-0065 HTTP Session State Storage, line 75: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-25, cr-java-0065 HTTP Session State Storage, line 99: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-26, cr-java-0065 HTTP Session State Storage, line 112: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-27, cr-java-0065 HTTP Session State Storage, line 140: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-28, cr-java-0065 HTTP Session State Storage, line 149: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-29, cr-java-0065 HTTP Session State Storage, line 199: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-30, cr-java-0065 HTTP Session State Storage, line 203: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-31, cr-java-0065 HTTP Session State Storage, line 222: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it
- `src/main/webapp/help.html`: blocker-6, cr-html-1003 Missing CSP Meta Tag in HTML, line 23: Content-Security-Policy meta tag (default-src 'self'; script-src, style-src, img-src 'self' data:, object-src 'none', base-uri and form-action 'self') added to the head
- `src/main/webapp/index.html`: blocker-7, cr-html-1003 Missing CSP Meta Tag in HTML, line 23: Content-Security-Policy meta tag (default-src 'self'; script-src, style-src, img-src 'self' data:, object-src 'none', base-uri and form-action 'self') added to the head
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-15, cr-java-0065 HTTP Session State Storage, line 21: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it; where the cart is changed in place the cart is written back with session.setAttribute so the Redis session saves it
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-16, cr-java-0065 HTTP Session State Storage, line 57: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it; where the cart is changed in place the cart is written back with session.setAttribute so the Redis session saves it
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-17, cr-java-0065 HTTP Session State Storage, line 61: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it; where the cart is changed in place the cart is written back with session.setAttribute so the Redis session saves it
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-18, cr-java-0065 HTTP Session State Storage, line 77: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it; where the cart is changed in place the cart is written back with session.setAttribute so the Redis session saves it
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-19, cr-java-0065 HTTP Session State Storage, line 96: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it; where the cart is changed in place the cart is written back with session.setAttribute so the Redis session saves it
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-20, cr-java-0065 HTTP Session State Storage, line 127: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it; where the cart is changed in place the cart is written back with session.setAttribute so the Redis session saves it
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-21, cr-java-0065 HTTP Session State Storage, line 155: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it; where the cart is changed in place the cart is written back with session.setAttribute so the Redis session saves it
- `src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java`: blocker-22, cr-java-0065 HTTP Session State Storage, line 186: HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml; ELASTICACHE_ENDPOINT, ELASTICACHE_PORT, ELASTICACHE_SSL_ENABLED); the HttpSession API used on this line is unchanged because Spring Session replaces the container session behind it; where the cart is changed in place the cart is written back with session.setAttribute so the Redis session saves it
- `src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java`: blocker-32, cr-java-0065 HTTP Session State Storage, line 26: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java`: blocker-33, cr-java-0065 HTTP Session State Storage, line 69: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java`: blocker-34, cr-java-0065 HTTP Session State Storage, line 84: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java`: blocker-35, cr-java-0065 HTTP Session State Storage, line 114: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java`: blocker-36, cr-java-0065 HTTP Session State Storage, line 164: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java`: blocker-37, cr-java-0065 HTTP Session State Storage, line 181: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/AccountControllerTest.java`: blocker-38, cr-java-0065 HTTP Session State Storage, line 201: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-39, cr-java-0065 HTTP Session State Storage, line 23: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-40, cr-java-0065 HTTP Session State Storage, line 55: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-41, cr-java-0065 HTTP Session State Storage, line 71: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-42, cr-java-0065 HTTP Session State Storage, line 85: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-43, cr-java-0065 HTTP Session State Storage, line 110: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-44, cr-java-0065 HTTP Session State Storage, line 132: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-45, cr-java-0065 HTTP Session State Storage, line 146: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-46, cr-java-0065 HTTP Session State Storage, line 168: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-47, cr-java-0065 HTTP Session State Storage, line 185: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-48, cr-java-0065 HTTP Session State Storage, line 209: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-49, cr-java-0065 HTTP Session State Storage, line 232: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-50, cr-java-0065 HTTP Session State Storage, line 255: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/CartControllerTest.java`: blocker-51, cr-java-0065 HTTP Session State Storage, line 271: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-52, cr-java-0065 HTTP Session State Storage, line 27: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-53, cr-java-0065 HTTP Session State Storage, line 58: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-54, cr-java-0065 HTTP Session State Storage, line 73: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-55, cr-java-0065 HTTP Session State Storage, line 88: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-56, cr-java-0065 HTTP Session State Storage, line 123: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-57, cr-java-0065 HTTP Session State Storage, line 146: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-58, cr-java-0065 HTTP Session State Storage, line 188: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-59, cr-java-0065 HTTP Session State Storage, line 236: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-60, cr-java-0065 HTTP Session State Storage, line 250: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `src/test/java/org/mybatis/jpetstore/web/controllers/OrderControllerTest.java`: blocker-61, cr-java-0065 HTTP Session State Storage, line 272: test double (mock HttpSession) for a controller whose session is now externalized by Spring Session; the test keeps its framework and assertions and needs no change (HTTP session state is now stored in Amazon ElastiCache for Redis through Spring Session (RedisHttpSessionConfiguration + springSessionRepositoryFilter in applicationContext.xml/web.xml)
- `.mvn/wrapper/MavenWrapperDownloader.java`: blocker-62, cr-java-0083 Thread Local Storage, line 29: ThreadLocalRandom replaced by a SecureRandom held in a constant (no thread-local state); the temporary file name keeps its format
- `.mvn/wrapper/MavenWrapperDownloader.java`: blocker-63, cr-java-0083 Thread Local Storage, line 97: ThreadLocalRandom replaced by a SecureRandom held in a constant (no thread-local state); the temporary file name keeps its format
- `.mvn/wrapper/MavenWrapperDownloader.java`: blocker-64, cr-java-0097 Missing Connection Timeouts, line 98: wrapperUrl.openStream() replaced by a URLConnection with CONNECT_TIMEOUT_MS=10000 and READ_TIMEOUT_MS=30000 (milliseconds)
- `.mvn/wrapper/MavenWrapperDownloader.java`: blocker-67, cr-java-0117 Missing Graceful Shutdown Hooks, line 52: JVM shutdown hook added at the start of main that removes a partial download on SIGTERM/exit; the System.exit calls stay
- `.mvn/wrapper/MavenWrapperDownloader.java`: blocker-68, cr-java-0117 Missing Graceful Shutdown Hooks, line 70: JVM shutdown hook added at the start of main that removes a partial download on SIGTERM/exit; the System.exit calls stay
- `src/main/java/org/mybatis/jpetstore/domain/Order.java`: blocker-65, cr-java-0111 Clock/Time Dependencies, line 614: LocalDateTime.now(ZoneId.systemDefault()) replaced by LocalDateTime.now(ZoneOffset.UTC); OrderTest compares with LocalDateTime.now(ZoneOffset.UTC)
- `src/test/java/org/mybatis/jpetstore/ScreenTransitionIT.java`: blocker-66, cr-java-0111 Clock/Time Dependencies, line 218: System.currentTimeMillis() replaced by java.time.Instant.now().toEpochMilli() (UTC epoch milliseconds, same value)
- `pom.xml`: blocker-69, cr-java-0107 WAR Packaging, line 33: packaging set to jar
- `pom.xml`: blocker-70, cr-java-0107 WAR Packaging, line 499: maven-war-plugin removed from the resin4 profile (and from pluginManagement); the jar is built by maven-shade-plugin 3.6.2 with Main-Class org.mybatis.jpetstore.JPetStoreApplication and embedded Tomcat 9.0.125 (tomcat-embed-core, tomcat-embed-jasper), context path /jpetstore and default port 8080 (PORT) kept; web content stays in src/main/webapp and is packed under META-INF/resources; versions from Maven Central metadata lookups in this job
- `pom.xml`: serves blocker-69 and blocker-70 (cr-java-0107): maven-shade-plugin 3.6.2, tomcat-embed-core and tomcat-embed-jasper 9.0.125 (newest 9.0.x javax line in the Maven Central metadata lookup, matching the project's javax servlet 4.0 API and Java 11) and a resources entry that packs src/main/webapp under META-INF/resources
- `pom.xml`: serves the cr-java-0065 blockers (blocker-8 to blocker-61): spring-session-data-redis 2.7.4 (newest release for Spring Framework 5.3 / javax, per Maven Central metadata lookup; 3.x needs Spring 6) with spring-jcl excluded as the project already uses commons-logging, and lettuce-core 6.1.10.RELEASE (the Lettuce line Spring Data Redis 2.7 is built on; newer 6.x/7.x releases from the lookup are not the supported line for it)
- `src/main/webapp/WEB-INF/applicationContext.xml`: serves the cr-java-0065 blockers (blocker-8 to blocker-61): Lettuce connection factory read from ELASTICACHE_ENDPOINT (default localhost), ELASTICACHE_PORT (default 6379), ELASTICACHE_SSL_ENABLED (default false), ConfigureRedisAction.NO_OP (ElastiCache has no CONFIG) and RedisHttpSessionConfiguration; the connection is made lazily by Lettuce, no Redis password is read from the environment
- `src/main/webapp/WEB-INF/web.xml`: serves the cr-java-0065 blockers (blocker-8 to blocker-61): springSessionRepositoryFilter (DelegatingFilterProxy) mapped to /* for REQUEST and ERROR; existing listener, servlet, mappings and welcome file unchanged
- `src/main/java/org/mybatis/jpetstore/JPetStoreApplication.java`: serves blocker-69 and blocker-70 (cr-java-0107): new main class that starts embedded Tomcat on PORT (default 8080) at /jpetstore, serves the existing web.xml, Spring MVC servlet, JSPs and static pages, registers the existing StaxFactoryInitializationListener and stops Tomcat in a shutdown hook
- `src/test/java/org/mybatis/jpetstore/domain/OrderTest.java`: serves blocker-65 (cr-java-0111): the assertion compares with LocalDateTime.now(ZoneOffset.UTC) because Order.initOrder now stamps UTC

## Changes not made

- `src/test/java/org/mybatis/jpetstore/mapper/AccountMapperTest.java`: blocker-1, cr-java-0069 Hard-coded Database Credentials, line 86: Line 86 is the seeded sample login (ACID/ACID) of the in-memory HSQLDB data that AccountMapperTest asserts against; it is not a database credential and its value must match src/main/resources/database data, so reading it from AWS Secrets Manager would make this unit test depend on AWS (not run here) and change the test's assertions' data.
- `src/test/java/org/mybatis/jpetstore/mapper/AccountMapperTest.java`: blocker-5, cr-java-0113 Lack of Externalized Secrets, line 86: Same line 86 as blocker-1: the sample user password of the test fixture matches the seeded HSQLDB row; moving it to AWS Secrets Manager would make the test need AWS and a stored secret (not run here), so it was left as it is.
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-2, cr-java-0096 Unbounded Collections, line 52: Line 52 is a static unmodifiable list of two constants (english, japanese) that never grows; moving it to ElastiCache for Redis (Jedis) would make rendering the account forms depend on the cache and add a new failure path without bounding anything, so no change was made.
- `src/main/java/org/mybatis/jpetstore/web/controllers/AccountController.java`: blocker-3, cr-java-0096 Unbounded Collections, line 54: Line 54 is a static unmodifiable list of five constant category names that never grows; moving it to ElastiCache for Redis would add a cache dependency and failure path without bounding anything, so no change was made.
- `src/main/java/org/mybatis/jpetstore/web/controllers/OrderController.java`: blocker-4, cr-java-0096 Unbounded Collections, line 57: Line 57 is a static unmodifiable list of three constant card types that never grows; moving it to ElastiCache for Redis would add a cache dependency and failure path without bounding anything, so no change was made.

## Files changed

- .mvn/wrapper/MavenWrapperDownloader.java
- M-BASIC.md
- pom.xml
- src/main/java/org/mybatis/jpetstore/JPetStoreApplication.java (new)
- src/main/java/org/mybatis/jpetstore/domain/Order.java
- src/main/java/org/mybatis/jpetstore/web/controllers/CartController.java
- src/main/webapp/WEB-INF/applicationContext.xml
- src/main/webapp/WEB-INF/web.xml
- src/main/webapp/help.html
- src/main/webapp/index.html
- src/test/java/org/mybatis/jpetstore/ScreenTransitionIT.java
- src/test/java/org/mybatis/jpetstore/domain/OrderTest.java

## Build and tests

- Compiled with `mvn -B -U clean test-compile -Dmaven.test.skip=false` using Maven 3.9.16 (from Maven Central, in the work folder) on JDK 21 with the project's release 11; the environment's Maven 3.8.4 / JDK 11 cannot run the parent pom's enforcer, git-commit-id and formatter plugins. The code compiles.
- `mvn -B -fae verify`: 98 unit tests passed (mappers, services, controllers, domain). The shaded jar was built.
- ScreenTransitionIT (failsafe, Selenide) failed with SessionNotCreated (no browser here) and cargo has no war to deploy for jar packaging: not run successfully here; it needs adapting to the jar.
- Not run here: the application itself, Redis/ElastiCache session storage, JSP rendering in the embedded Tomcat, AWS access of any kind.
- No stand-in database was added; the project's own HSQLDB tests ran as before.

## Deployment settings

- Cloud AWS, platform linux. Start with `java -jar jpetstore.jar` (Main-Class org.mybatis.jpetstore.JPetStoreApplication), context path /jpetstore.
- PORT: listen port, default 8080.
- ELASTICACHE_ENDPOINT: ElastiCache for Redis host for HTTP sessions, default localhost.
- ELASTICACHE_PORT: default 6379.
- ELASTICACHE_SSL_ENABLED: default false; set true for in-transit encryption.
- Prerequisites: an ElastiCache for Redis replication group reachable from the application (security group), with keyspace notifications configured on the cache parameter group (notify-keyspace-events Egx) because ConfigureRedisAction.NO_OP is used. No Redis password is read by the code.
- No secret-store name was introduced (blocker-1 and blocker-5 were not changed).
- Leftover secrets: none found outside the blockers.

## After cloud readiness

- Adapt ScreenTransitionIT/cargo to start the executable jar (or a deployed environment) and provide Redis and a browser.
- Consider the CloudFront Response Headers Policy for CSP at the edge (deployment work, not done here).
- Set ElastiCache AUTH/TLS access (for example Secrets Manager) if the cache needs a password.
- Run the application against ElastiCache and check JSP rendering in the embedded Tomcat.
