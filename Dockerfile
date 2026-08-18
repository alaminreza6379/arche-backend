# Stage 1: Build
FROM gradle:8.10-jdk21-alpine AS build
WORKDIR /app

# Copy configuration
COPY build.gradle.kts settings.gradle.kts ./
# Copy source
COPY src ./src

# Build the application
RUN gradle bootJar --no-daemon -x test

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy the built JAR from the build stage
COPY --from=build /app/build/libs/app.jar .

# Create a non-root user and set permissions
RUN addgroup -S spring && adduser -S spring -G spring && \
    chown spring:spring app.jar

USER spring:spring

EXPOSE 8080

ENTRYPOINT ["java", "-Djava.net.preferIPv4Stack=true", "-jar", "app.jar"]
