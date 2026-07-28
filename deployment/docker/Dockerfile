# Multi-stage build untuk SpringSearchKit standalone service
# Stage 1: Build dengan Gradle + JDK
FROM gradle:9.5-jdk25 AS builder
WORKDIR /build
COPY . .
RUN ./gradlew :spring-search-kit-rest-api:bootJar --no-daemon

# Stage 2: Runtime dengan JRE minimal
FROM openjdk:25-slim
WORKDIR /app
COPY --from=builder /build/spring-search-kit-rest-api/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
