# Use official Java 17 image
FROM FROM openjdk:17-oracle


# Set working directory
WORKDIR /app

# Copy project files
COPY . .

# Give Maven wrapper execution permission
RUN chmod +x mvnw

# Build the project (skip tests for faster deploy)
RUN ./mvnw clean package -DskipTests

# Expose port (optional, default Spring Boot runs on 8080)
EXPOSE 8090

# Run the JAR
CMD ["java", "-jar", "target/management-0.0.1-SNAPSHOT.jar"]
