# ---- Build Stage ----
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder

WORKDIR /app

# Copy pom.xml first to leverage Docker layer caching for Maven dependencies
COPY pom.xml ./
RUN mvn dependency:go-offline -B

# Copy application source and build the executable fat JAR
COPY src ./src
RUN mvn package -DskipTests -B

# ---- Runtime Stage ----
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Create a dedicated non-root user for container security
RUN addgroup -S carpoolgroup && adduser -S carpooluser -G carpoolgroup

# Copy the built JAR from the builder stage
COPY --from=builder --chown=carpooluser:carpoolgroup /app/target/carpool-backend-1.0.0.jar app.jar

USER carpooluser

EXPOSE 8080

# Container health check hitting the public /api/health endpoint
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD wget -q --spider http://localhost:8080/api/health || exit 1

ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
