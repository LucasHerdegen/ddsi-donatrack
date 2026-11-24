---
name: docker-verify
description: >-
  Validates Docker Compose syntax, image builds, container startup order, healthchecks,
  inter-service connectivity, and seed initialization for DonaTrack. Use when editing
  Dockerfile, docker-compose.yml, application.properties, seeds, or debugging container failures.
---

# Validación de Contenedores e Infraestructura (Docker Compose)

Valida que el stack completo de DonaTrack (MySQL, MongoDB, Redis, RabbitMQ, n8n, Eureka, API Gateway, 5 microservicios y Frontend) construya y arranque sano.

## Prerrequisitos
- Si se necesita probar el workflow de publicación de insignias en n8n, confirmar que el usuario tenga configurado `.env` basado en `n8n.env.example` (no crear ni editar `.env` automáticamente sin autorización).

## Instrucciones paso a paso (desde la raíz)

1. **Validar sintaxis YAML y variables:**
   ```bash
   docker compose config -q
   ```
2. **Construir y levantar servicios:**
   - Para reconstruir solo los servicios modificados (más rápido y seguro):
     ```bash
     docker compose up -d --build <servicio1> <servicio2>
     ```
   - Para levantar el stack completo:
     ```bash
     docker compose up -d --build
     ```
3. **Verificar salud y endpoints con el script de diagnóstico:**
   ```bash
   node .agents/skills/docker-verify/scripts/check-stack-health.mjs
   ```
   Y revisar el estado de contenedores Docker:
   ```bash
   docker compose ps
   ```
   Confirmar que los servicios con healthcheck figuren `healthy` y ninguno esté en `Restarting` o `Exited`.
4. **Triage de logs ante cualquier fallo:**
   ```bash
   docker compose logs --tail=120 <nombre_servicio>
   ```
   Revisar causas frecuentes en DonaTrack:
   - `PRECONDITION_FAILED` en RabbitMQ: mismatch de tipo/durabilidad de exchange (`donaciones.topic`, `auth.topic`, `eventos`, `coordenadas.exchange`).
   - Error de conexión a MySQL en `servicio-incentivos`: verificar `SPRING_DATASOURCE_URL` apuntando a `mysql-db:3306/donatrack_db` y la tabla `donante_incentivo` cargada por `seeds/seed-mysql.sql`.
   - `frontend` sin conectividad: verificar `API_BASE_URL=http://api-gateway:8086` y que Eureka (`http://localhost:8761`) registre los 5 microservicios + `servicio-logistica-grpc`.
5. **Limpieza controlada:**
   - Para frenar sin perder datos/volúmenes: `docker compose down`.
   - **Advertencia:** `docker compose down -v` **elimina todos los volúmenes** (MySQL, MongoDB, n8n). Ejecutarlo **solo** cuando se requiera una reinicialización limpia de los seeds (el hook de seguridad solicitará confirmación del usuario).
   - Para recargar seeds sin bajar contenedores, seguir `seeds/README.md`.

## Formato de Reporte
- **Estado de Infraestructura:** `[Estable / Inestable]`
- **Contenedores Activos:** `[X de Y]` en estado `Up (healthy)`.
- **Endpoints verificados:** Resultado de [check-stack-health.mjs](./scripts/check-stack-health.mjs).
- **Observaciones / Correcciones:** Detalle de logs o problemas resueltos.
