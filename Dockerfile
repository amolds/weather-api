# syntax=docker/dockerfile:1

FROM gradle:9.0.0-jdk21 AS builder
WORKDIR /workspace
COPY . .
RUN gradle --no-daemon installDist

FROM eclipse-temurin:21-jre
WORKDIR /app

# Ktor server default port inside the container.
ENV APP_PORT=8080

# Copy application distribution produced by installDist.
COPY --from=builder /workspace/build/install/weather-api /app

# Documents the internal container port.
EXPOSE 8080

# Use shell form to allow APP_PORT env substitution at runtime.
ENTRYPOINT ["sh", "-c", "/app/bin/weather-api -port ${APP_PORT}"]

