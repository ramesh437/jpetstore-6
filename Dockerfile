# syntax=docker/dockerfile:1
# JPetStore (Spring MVC + MyBatis WAR) - multi-stage build
# Tomcat 9 is taken from the official Tomcat image because the explicit runtime base image (JRE only) does not ship a servlet container.

# ---------- Stage 1: Tomcat distribution ----------
FROM tomcat:9.0-jre11-temurin AS tomcat-dist

# ---------- Stage 2: Build the WAR ----------
FROM maven:3.9.4-eclipse-temurin-11 AS builder
WORKDIR /workspace

# Copy the POM first to cache dependencies
COPY pom.xml .
RUN mvn -B dependency:go-offline || true

# Copy sources and build
COPY . .
RUN mvn -B clean package -DskipTests

# ---------- Stage 3: Runtime ----------
FROM eclipse-temurin:11-jre

ENV TZ=UTC \
    LANG=C.UTF-8 \
    CATALINA_HOME=/opt/tomcat \
    CATALINA_BASE=/opt/tomcat \
    JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:InitialRAMPercentage=50.0 -Dfile.encoding=UTF-8 -Duser.timezone=UTC -Djava.security.egd=file:/dev/./urandom" \
    REDIS_HOST=localhost \
    REDIS_PORT=6379 \
    REDIS_SSL=false \
    SESSION_TIMEOUT_SECONDS=1800 \
    SPRING_SESSION_NAMESPACE=jpetstore:session

# Non-root user
RUN groupadd --system --gid 10001 app && \
    useradd --system --uid 10001 --gid app --no-create-home --shell /usr/sbin/nologin app

# Tomcat from the distribution stage
COPY --from=tomcat-dist --chown=app:app /usr/local/tomcat /opt/tomcat
RUN rm -rf /opt/tomcat/webapps/* /opt/tomcat/webapps.dist

# Application WAR deployed as ROOT context (health endpoint: /health)
COPY --from=builder --chown=app:app /workspace/target/jpetstore.war /opt/tomcat/webapps/ROOT.war

WORKDIR /opt/tomcat
USER app

EXPOSE 8080

# catalina.sh run keeps Tomcat in the foreground and handles SIGTERM for graceful shutdown
ENTRYPOINT ["/opt/tomcat/bin/catalina.sh", "run"]
