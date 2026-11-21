# Multi-stage build for Spring Boot microservices
FROM maven:3.9-eclipse-temurin-17 AS builder

ARG SERVICE_NAME

WORKDIR /app

# Copy parent pom and all modules
COPY pom.xml .
COPY common/pom.xml common/
COPY user-service/pom.xml user-service/
COPY event-service/pom.xml event-service/
COPY gift-service/pom.xml gift-service/
COPY payment-service/pom.xml payment-service/
COPY notification-service/pom.xml notification-service/
COPY api-gateway/pom.xml api-gateway/

# Download dependencies (cached layer)
RUN mvn dependency:go-offline -B

# Copy source code
COPY common/src common/src
COPY user-service/src user-service/src
COPY event-service/src event-service/src
COPY gift-service/src gift-service/src
COPY payment-service/src payment-service/src
COPY notification-service/src notification-service/src
COPY api-gateway/src api-gateway/src

# Build the specific service
RUN mvn clean package -pl common,${SERVICE_NAME} -am -DskipTests -B

# Runtime stage
FROM eclipse-temurin:17-jre-alpine

ARG SERVICE_NAME

WORKDIR /app

# Create non-root user
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

# Copy the built jar
COPY --from=builder /app/${SERVICE_NAME}/target/*.jar app.jar

# Set ownership
RUN chown -R appuser:appgroup /app

USER appuser

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
