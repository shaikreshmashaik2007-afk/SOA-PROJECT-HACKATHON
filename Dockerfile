# Render passes these service-specific values as Docker build arguments.
FROM maven:3.9.9-eclipse-temurin-17 AS build

ARG SERVICE_PATH=api-gateway
ARG JAR_NAME=api-gateway
WORKDIR /build

COPY ${SERVICE_PATH}/pom.xml ./pom.xml
COPY ${SERVICE_PATH}/src ./src

RUN mvn --batch-mode --no-transfer-progress -DskipTests package

FROM eclipse-temurin:17-jre

ARG JAR_NAME=api-gateway
WORKDIR /app

COPY --from=build /build/target/${JAR_NAME}-0.0.1-SNAPSHOT.jar ./app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
