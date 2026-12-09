# Stage 1: Build the application
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy root parent POM and module POM/source (build context = repo root)
COPY pom.xml .
COPY listing-service/pom.xml ./listing-service/
COPY listing-service/src ./listing-service/src

RUN --mount=type=cache,target=/root/.m2 \
    mvn -f listing-service/pom.xml clean package -DskipTests

# Stage 2: Run the application
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create a non-root user for security
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy the built JAR from the build stage
COPY --from=build /app/listing-service/target/*.jar app.jar

# Run the application (random port via server.port=0, registered with Eureka)
ENTRYPOINT ["java", "-jar", "app.jar"]
