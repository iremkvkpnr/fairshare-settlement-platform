# Multi-stage build. Context is the repo root (see docker-compose.yml).
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Cache dependencies: copy poms first.
COPY pom.xml ./
COPY common-events/pom.xml common-events/
COPY expense-service/pom.xml expense-service/
RUN mvn -q -pl expense-service -am dependency:go-offline -DskipTests || true

# Build only the modules we need.
COPY common-events/src common-events/src
COPY expense-service/src expense-service/src
RUN mvn -q -pl expense-service -am clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/expense-service/target/expense-service.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
