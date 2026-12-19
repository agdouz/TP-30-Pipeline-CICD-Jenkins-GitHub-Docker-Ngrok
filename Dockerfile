# Stage 1: Build with Maven
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /build
COPY POV-JAVA/pom.xml .
COPY POV-JAVA/src ./src
RUN mvn clean package -DskipTests

# Stage 2: Runtime image
FROM eclipse-temurin:17-jre
WORKDIR /App
COPY --from=builder /build/target/*.jar app.jar
EXPOSE 8282
ENTRYPOINT ["java", "-jar", "app.jar"]

