# ── Build stage ────────────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17 AS build

WORKDIR /app

# Download dependencies first (better layer caching)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Build the fat JAR
COPY src ./src
RUN mvn package -DskipTests -B

# ── Runtime stage ──────────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY --from=build /app/target/java-openhab-test-suite-backend-1.0.0.jar app.jar

EXPOSE 8080
ENV PORT=8080

ENTRYPOINT ["java", "-Xmx256m", "-jar", "app.jar"]
