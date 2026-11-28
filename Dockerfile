# Build the frontend. Its output goes to src/main/resources/static.
FROM node:20-alpine AS web
WORKDIR /app/frontend
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# Build the backend with the frontend included.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml ./
RUN mvn -q dependency:go-offline
COPY src ./src
COPY --from=web /app/src/main/resources/static ./src/main/resources/static
RUN mvn -q -DskipTests package && cp $(ls target/*.jar | grep -v original) /app/app.jar

# Run the app.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/app.jar app.jar
ENV UPLOAD_DIR=/data/uploads
CMD ["java", "-jar", "/app/app.jar"]