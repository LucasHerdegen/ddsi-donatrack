# syntax=docker/dockerfile:1
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

ARG MODULE_NAME

COPY pom.xml .
COPY checkstyle.xml .
COPY spotbugs-exclude.xml .
COPY api-gateway/ api-gateway/
COPY service-registry/ service-registry/
COPY frontend/ frontend/
COPY servicio-autenticacion/ servicio-autenticacion/
COPY servicio-donaciones/ servicio-donaciones/
COPY servicio-incentivos/ servicio-incentivos/
COPY servicio-logistica/ servicio-logistica/
COPY servicio-notificaciones/ servicio-notificaciones/
COPY script-camiones/ script-camiones/

RUN --mount=type=cache,target=/root/.m2,sharing=locked \
    mvn -B clean package -pl ${MODULE_NAME} -am -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre

WORKDIR /app

ARG MODULE_NAME

ADD --checksum=sha256:e43a270df53c6f423e0ab157be9c27ccc01d5dc3232e162fe54777573db2f149 \
    https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/download/v2.33.1/opentelemetry-javaagent.jar \
    /otel/opentelemetry-javaagent.jar

COPY --from=builder /app/${MODULE_NAME}/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
