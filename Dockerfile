FROM eclipse-temurin:22-jdk

WORKDIR /app
COPY . .
EXPOSE 8080
CMD ["java", "-jar", "target/management-0.0.1-SNAPSHOT.jar"]
