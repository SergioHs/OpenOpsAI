# Multi-stage build for OpenOps AI
# Stage 1: Builder
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

# Copy pom and source
COPY pom.xml .
COPY src ./src

# Build with Maven
RUN mvn clean package -DskipTests -q

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Install curl for health checks
RUN apk add --no-cache curl

# Copy built JAR from builder
COPY --from=builder /app/target/*.jar app.jar

# Non-root user
RUN addgroup -S openops && adduser -S openops -G openops
USER openops

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# Java options for containers
ENV JAVA_OPTS="-XX:+UseG1GC -XX:MaxRAMPercentage=75.0 -XX:InitialRAMPercentage=25.0 -XX:+UseStringDeduplication -Duser.timezone=UTC"

# Graceful shutdown
ENV SERVER_SHUTDOWN=graceful
ENV SPRING_JPA_HIBERNATE_DDL_AUTO=validate

# Start application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
