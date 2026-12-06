# ---------- Estágio 1: build ----------
FROM gradle:9.5.1-jdk21 AS build

WORKDIR /workspace

COPY gradle.properties settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle
COPY gradlew gradlew.bat ./
COPY src ./src

RUN chmod +x gradlew \
    && ./gradlew --no-daemon --console=plain bootJar -x test

# ---------- Estágio 2: runtime ----------
FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S app && adduser -S app -G app

WORKDIR /app
COPY --from=build /workspace/build/libs/task-api.jar /app/task-api.jar

ENV PORT=8080
EXPOSE 8080

USER app

HEALTHCHECK --interval=10s --timeout=3s --start-period=25s --retries=5 \
    CMD wget -qO- "http://127.0.0.1:${PORT}/health" >/dev/null 2>&1 || exit 1

ENTRYPOINT ["java", "-jar", "/app/task-api.jar"]
