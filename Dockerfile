# syntax=docker/dockerfile:1

# ---- Build stage ----
# The jar is platform independent, so build it natively on the build host even for multi-arch images
FROM --platform=$BUILDPLATFORM eclipse-temurin:17-jdk AS build
WORKDIR /workspace

# Resolve dependencies first so this layer is cached until the build configuration changes
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN ./gradlew dependencies --no-daemon > /dev/null

COPY src src
# Tests, formatting and coverage run in CI before the image is built
RUN ./gradlew bootJar --no-daemon \
    && find build/libs -name '*.jar' ! -name '*-plain.jar' -exec cp {} app.jar \;

# ---- Runtime stage ----
FROM eclipse-temurin:17-jre
WORKDIR /app

RUN groupadd --system store && useradd --system --gid store --no-create-home store
COPY --from=build /workspace/app.jar app.jar
USER store

EXPOSE 8080
# Size the heap from the container memory limit rather than the host's memory
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
