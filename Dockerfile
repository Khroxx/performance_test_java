FROM maven:3.9.10-eclipse-temurin-21 AS builder
WORKDIR /app

COPY pom.xml .
COPY src ./src
RUN mvn -q -Dmaven.test.skip=true package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /app/target/performance_test_java-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8082
CMD ["java", "-jar", "app.jar"]
