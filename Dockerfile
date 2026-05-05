FROM amazoncorretto:25-alpine-jdk
LABEL authors="Ryan"

# Set working directory
WORKDIR /app

# Copy the JAR file
COPY build/libs/*-SNAPSHOT.jar app.jar

# Copy the database file
COPY src/main/resources/databases/blog.db /app/blog.db

# Expose the port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]