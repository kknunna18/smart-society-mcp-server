# Build the MCP server with the repository's Gradle wrapper.
FROM gradle:8.14-jdk21 AS build
WORKDIR /workspace

COPY gradle ./gradle
COPY gradlew build.gradle settings.gradle ./
RUN chmod +x ./gradlew

COPY src ./src
RUN ./gradlew --no-daemon clean bootJar
RUN set -eux; \
    JAR="$(find build/libs -maxdepth 1 -type f -name '*.jar' ! -name '*-plain.jar' | head -n 1)"; \
    test -n "$JAR"; \
    cp "$JAR" /workspace/app.jar

# Java 21 runtime image.
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN groupadd --system --gid 10001 app \
    && useradd --system --uid 10001 --gid app --home-dir /app app

COPY --from=build --chown=10001:10001 /workspace/app.jar /app/app.jar

USER 10001:10001
EXPOSE 8081

# Configure MCP_SERVER_PORT, JWT_SECRET and SMART_SOCIETY_BACKEND_URL at runtime.
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
