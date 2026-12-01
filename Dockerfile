# =============================================================================
# Multi-stage Dockerfile for JPetStore (Spring MVC + MyBatis WAR on Tomcat 9)
# Builder : maven:3.9.4-eclipse-temurin-11
# Runtime : mcr.microsoft.com/openjdk/jdk:11-ubuntu  (explicit base image)
# =============================================================================

# ---------------------------------------------------------------------------
# Stage 1 – Build
# ---------------------------------------------------------------------------
FROM maven:3.9.4-eclipse-temurin-11 AS builder

WORKDIR /workspace

# Copy dependency descriptor first for layer-cache optimisation
COPY pom.xml .

# Pre-download all compile/runtime dependencies (cache layer)
RUN mvn dependency:go-offline -B

# Copy the full project source (wrapper files are excluded via .dockerignore)
COPY src ./src

# Build the WAR, skip tests
RUN mvn clean package -DskipTests -B

# ---------------------------------------------------------------------------
# Stage 2 – Runtime (Tomcat 9 on Microsoft OpenJDK 11 Ubuntu)
# ---------------------------------------------------------------------------
FROM mcr.microsoft.com/openjdk/jdk:11-ubuntu

# ---- Tomcat 9 installation ------------------------------------------------
ENV TOMCAT_VERSION=9.0.120
ENV CATALINA_HOME=/opt/tomcat
ENV PATH="${CATALINA_HOME}/bin:${PATH}"

RUN apt-get update -qq && \
    apt-get install -y --no-install-recommends tar && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

RUN groupadd -r tomcat && useradd -r -g tomcat -d "${CATALINA_HOME}" -s /sbin/nologin tomcat

RUN set -eux; \
    TOMCAT_URL="https://archive.apache.org/dist/tomcat/tomcat-9/v${TOMCAT_VERSION}/bin/apache-tomcat-${TOMCAT_VERSION}.tar.gz"; \
    mkdir -p "${CATALINA_HOME}"; \
    apt-get update -qq && apt-get install -y --no-install-recommends wget && \
    wget -q "${TOMCAT_URL}" -O /tmp/tomcat.tar.gz && \
    tar -xzf /tmp/tomcat.tar.gz -C "${CATALINA_HOME}" --strip-components=1 && \
    rm /tmp/tomcat.tar.gz && \
    apt-get purge -y --auto-remove wget && \
    apt-get clean && rm -rf /var/lib/apt/lists/* && \
    rm -rf "${CATALINA_HOME}/webapps/ROOT" \
           "${CATALINA_HOME}/webapps/examples" \
           "${CATALINA_HOME}/webapps/docs" \
           "${CATALINA_HOME}/webapps/host-manager" \
           "${CATALINA_HOME}/webapps/manager" && \
    chown -R tomcat:tomcat "${CATALINA_HOME}"

# ---- Application WAR ------------------------------------------------------
COPY --from=builder /workspace/target/jpetstore.war "${CATALINA_HOME}/webapps/ROOT.war"

RUN chown tomcat:tomcat "${CATALINA_HOME}/webapps/ROOT.war"

# ---- JVM / Application environment ----------------------------------------
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"
ENV TZ=UTC
ENV REDIS_HOST=localhost
ENV REDIS_PORT=6379

# ---- Expose application port ----------------------------------------------
EXPOSE 8080

# ---- Run as non-root -------------------------------------------------------
USER tomcat

# ---- Start Tomcat ----------------------------------------------------------
CMD ["catalina.sh", "run"]
