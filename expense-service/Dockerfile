FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN mvn -B -pl expense-service -am package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/expense-service/target/expense-service-1.0.0.jar app.jar
EXPOSE 8082 8092
ENTRYPOINT ["java", "-jar", "app.jar"]
