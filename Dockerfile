# ---------- Stage 1: build the WAR with Maven ----------
FROM maven:3.9.4-eclipse-temurin-11 AS builder
WORKDIR /workspace

# Cache dependencies: copy pom first
COPY pom.xml .
RUN mvn -B dependency:go-offline -DskipTests || true

# Copy the remaining project files and build
COPY . .
RUN mvn -B clean package -DskipTests

# ---------- Stage 2: Tomcat distribution (copied only, not used as runtime base) ----------
FROM tomcat:9.0-jre11-temurin AS tomcat

# ---------- Stage 3: runtime ----------
FROM eclipse-temurin:11-jre

ENV TZ=UTC \
    LANG=C.UTF-8 \
    CATALINA_HOME=/usr/local/tomcat \
    CATALINA_BASE=/usr/local/tomcat \
    REDIS_HOST=localhost \
    REDIS_PORT=6379 \
    REDIS_SSL_ENABLED=false \
    CATALINA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Xms256m -Dfile.encoding=UTF-8 -Duser.timezone=UTC -Djava.security.egd=file:/dev/./urandom"
ENV PATH="${CATALINA_HOME}/bin:${PATH}"

# Non-root user
RUN groupadd --system --gid 1001 app && useradd --system --uid 1001 --gid app --no-create-home --shell /usr/sbin/nologin app

# Tomcat runtime (JRE comes from the eclipse-temurin:11-jre base image)
COPY --from=tomcat --chown=app:app /usr/local/tomcat /usr/local/tomcat
WORKDIR /usr/local/tomcat

# Deploy the application as the root context so that /health is served at /health
RUN rm -rf /usr/local/tomcat/webapps/* /usr/local/tomcat/webapps.dist
COPY --from=builder --chown=app:app /workspace/target/jpetstore.war /usr/local/tomcat/webapps/ROOT.war

USER app
EXPOSE 8080

# Tomcat runs in the foreground (exec) so SIGTERM triggers graceful shutdown
CMD ["catalina.sh", "run"]
