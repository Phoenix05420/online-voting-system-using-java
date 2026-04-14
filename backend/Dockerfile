# Use Eclipse Temurin JDK 17 as the build and runtime environment
FROM eclipse-temurin:17-jdk

WORKDIR /app

# Copy the backend project files
COPY . .

# Ensure the Maven wrapper is executable and build the application
# We use -DskipTests to speed up the build process
RUN chmod +x mvnw && ./mvnw clean package -DskipTests

# Expose the application port
EXPOSE 8080

# Run the Spring Boot application (using the packaged WAR file)
CMD ["java", "-jar", "target/webvotehub-1.0.0.war"]
