# ---- Stage 1: build ----
FROM gradle:9.1.0-jdk25-alpine AS build
WORKDIR /app

COPY settings.gradle build.gradle ./
COPY blog-app/build.gradle blog-app/build.gradle
COPY shared/build.gradle shared/build.gradle
COPY blog-writer/build.gradle blog-writer/build.gradle

COPY blog-app/src blog-app/src
COPY shared/src shared/src
COPY blog-writer/src blog-writer/src

RUN gradle :blog-app:bootJar --no-daemon -x test

# ---- Stage 2: runtime ----
FROM amazoncorretto:25-alpine-jdk

WORKDIR /app
COPY --from=build /app/blog-app/build/libs/blog-app.jar app.jar
COPY --from=build /app/shared/src/main/resources/databases/blog.db blog.db
EXPOSE 8080
ENTRYPOINT ["java", "-Dspring.profiles.active=prod", "-jar", "app.jar"]