# Stage 1: Build the application
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy root parent POM and module POM/source (build context = repo root)
COPY pom.xml .
COPY discovery-server/pom.xml ./discovery-server/
COPY discovery-server/src ./discovery-server/src

RUN --mount=type=cache,target=/root/.m2 \
    mvn -f discovery-server/pom.xml clean package -DskipTests

# Stage 2: Run the application
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create a non-root user for security
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy the built JAR from the build stage
COPY --from=build /app/discovery-server/target/*.jar app.jar

# Expose the Eureka server port
EXPOSE 8762

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
