FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -B
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /app/target/personal-expense-splitter-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
