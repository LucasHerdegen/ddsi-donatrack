# syntax=docker/dockerfile:1
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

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
    mvn -B clean package -pl script-camiones -am -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /app/script-camiones/target/script-camiones-*-all.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
