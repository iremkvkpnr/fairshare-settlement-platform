# Multi-stage build. Context is the repo root (see docker-compose.yml).
# The whole reactor is copied so the Maven module list always resolves, then only
# the target module (and its upstream deps via -am) is built.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN mvn -q -pl expense-service -am clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/expense-service/target/expense-service.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
