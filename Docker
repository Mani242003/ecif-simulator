# ====== 1. Build stage ======
FROM maven:3.9.9-eclipse-temurin-17 AS builder

# Set working directory
WORKDIR /app

# Copy pom.xml and download dependencies (better caching)
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Copy source code
COPY src ./src

# Build the Spring Boot jar
RUN mvn -B clean package -DskipTests

# ====== 2. Runtime stage ======
FROM eclipse-temurin:17-jre

# Set working directory
WORKDIR /app

# Copy jar from builder stage
# Adjust the jar name if your artifactId/version differ
COPY --from=builder /app/target/*.jar app.jar

# Copy data folder (if you want it inside the image)
# If you prefer a volume instead, we can change this.
COPY data ./data

# Copy application.properties if you want to override defaults
# (Optional – normally it's already inside the jar from src/main/resources)
# If you have an external config directory, adjust the path below.
COPY src/main/resources/application.properties ./config/application.properties

# Expose app port (change if not 8080)
EXPOSE 8080

# Use external config if present
ENV SPRING_CONFIG_LOCATION=classpath:/,file:./config/

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
