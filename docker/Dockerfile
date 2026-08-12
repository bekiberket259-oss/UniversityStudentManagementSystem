# ================== BUILD STAGE ==================
FROM maven:3.9.9-eclipse-temurin-17-alpine AS builder

WORKDIR /build

# Copy only POM and source – this improves layer caching
COPY pom.xml .
COPY src ./src

# Build the WAR (skip tests for faster build; remove -DskipTests if you have tests)
RUN mvn clean package -DskipTests -q

# ================== RUN STAGE ==================
FROM tomcat:10.1.33-jdk17-temurin-noble

# Remove default webapps to have a clean Tomcat
RUN rm -rf /usr/local/tomcat/webapps/*

# Copy the built WAR from the builder stage, naming it to match the context path
COPY --from=builder /build/target/UniversityStudentManagementSystem.war \
     /usr/local/tomcat/webapps/UniversityStudentManagementSystem.war

# Create a directory for uploaded files (photos, documents) – mount as a volume in production
RUN mkdir -p /app/uploads/photos /app/uploads/documents && \
    chown -R tomcat:tomcat /app/uploads

# Optional: if your application reads DB config from environment variables,
# you can set them here or pass them via docker-compose.
ENV DB_HOST=postgres \
    DB_PORT=5432 \
    DB_NAME=university_management \
    DB_USER=uniuser \
    DB_PASSWORD=unipass

# Expose the Tomcat port
EXPOSE 8080

# Run Tomcat
CMD ["catalina.sh", "run"]