# --- Build Stage ---
# Use a Maven image with Java 21 to compile the code
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy pom.xml first to cache dependencies (Docker layer caching trick!)
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy the source code and build the JAR
COPY src ./src
RUN mvn clean package -DskipTests

# --- Run Stage ---
# Use a lightweight JRE image to run the app (smaller footprint = faster deploy)
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copy the built JAR from the build stage
COPY --from=build /app/target/*.jar app.jar

# Expose the port Render will use
EXPOSE 8080

# Run the app. Note: We don't hardcode the port here; Render injects the PORT env var,
# but our application.yml already handles ${PORT:8080} fallback.
ENTRYPOINT ["java", "-jar", "app.jar"]