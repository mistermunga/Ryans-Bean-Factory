FROM amazoncorretto:25-alpine-jdk
LABEL authors="Ryan"

WORKDIR /app

# Copy the JAR file (now built by blog-app subproject)
COPY blog-app/build/libs/*-SNAPSHOT.jar app.jar

# Copy the database file (now lives in shared)
COPY shared/src/main/resources/databases/blog.db blog.db

EXPOSE 8080

ENTRYPOINT ["java", "-Dspring.profiles.active=prod", "-jar", "app.jar"]