# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Copy only pom.xml first to reuse the dependency cache
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy the source code and build the .jar
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Runtime (light final image, with the Java4Shell fix)
FROM eclipse-temurin:21.0.13.1_2-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]