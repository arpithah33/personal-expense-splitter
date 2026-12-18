# Stage 1: Build and package the JAR with Maven and Java 17
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -B

# Stage 2: Lightweight runtime image
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=builder /app/target/personal-expense-splitter-1.0.0.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
