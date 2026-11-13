FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /build

COPY pom.xml .
COPY src ./src

# Tests run separately in CI with their required test environment.
RUN mvn --batch-mode --no-transfer-progress \
    -Dmaven.test.skip=true package \
    && cp target/*.jar /build/app.jar

FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build --chown=10001:10001 /build/app.jar app.jar

USER 10001:10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]