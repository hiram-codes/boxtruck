# Instructions for building the whole app into one package a host can run.

# 1. Build the website.
FROM node:22-alpine AS website
WORKDIR /website
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# 2. Build the Java app with the website inside it.
FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /app
COPY pom.xml ./
COPY src ./src
COPY --from=website /website/dist ./src/main/resources/static
RUN mvn -B -q package -DskipTests

# 3. Keep only what's needed to run it.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=backend /app/target/*.jar app.jar
# "Today" should mean today in San Diego.
ENV TZ=America/Los_Angeles
USER 1000
CMD ["java", "-jar", "app.jar"]
