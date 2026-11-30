---
name: e2e-flows-verification
description: >-
  Executes structured end-to-end verification of the 12 official DDSI Final Delivery flows
  (8 happy paths, 3 error flows, and 1 resilience/degraded-mode flow) using DonaTrack seeds,
  REST/Gateway calls, UI checks, and fault injection. Use before demos, entrega-final tagging,
  or validating cross-service regressions.
---

# Verificación End-to-End de Flujos de Entrega Final (DonaTrack)

Valida sistemáticamente los 12 flujos obligatorios definidos en `docs/[DDSI UTN] TPA 2026 - Entrega final - Flujos mínimos esperados.md`.

> **Protocolo QA por flujo:** Para ejecutar la auditoría completa de cada flujo (happy path, failure/validación front+back, seguridad 401/403, cero errores crudos, consistencia visual/UI y logs/RabbitMQ en modo solo auditoría), aplicar el protocolo de [flow-qa-auditor](../flow-qa-auditor/SKILL.md).

## Prerrequisitos y Entorno (Local vs. Nube)

1. **Detectar entorno objetivo:**
   - **Nube / Producción** *(cuando el usuario pide probar "en la nube", "cloud", "producción" o "desplegado")*:
     - Navegar en el navegador siempre a **`https://donatrack-g04.duckdns.org`** (API Gateway en `https://donatrack-g04.duckdns.org/api/...`, gRPC-Web en `/com.donatrack.logistica.grpc.*`, Grafana Cloud en `https://radiantpetrel2491.grafana.net`).
     - Consultar `docs/GUIA-ENTREGA-FINAL.md` para los comandos remotos sobre la VM de Azure (`20.80.21.245`, `docker-compose.cloud.yml` + `.env.cloud`, GitHub Actions o Azure *Run Command*) para `script-camiones` y el Bloque C de Resiliencia.
     - Pre-vuelo cloud: confirmar `200 OK` en `https://donatrack-g04.duckdns.org/home` y `https://donatrack-g04.duckdns.org/api/categorias`.
   - **Local** *(por defecto si no se menciona la nube)*:
     - Frontend `http://localhost:8085`, API Gateway `http://localhost:8086`, n8n `http://localhost:5678`.
     - Pre-vuelo local:
       ```bash
       node .agents/skills/docker-verify/scripts/check-stack-health.mjs
       ```
2. Leer la matriz completa de flujos y credenciales en [final-delivery-flows.md](../../references/final-delivery-flows.md) y `seeds/README.md`.
3. Confirmar que los seeds (`seeds/seed-mysql.sql` y `seeds/seed-mongo.js`) estén cargados.

## Plan de Verificación por Bloques

### Bloque A — Caminos Felices (Flujos 1 a 8)
- **Flujo 1 (CSV >10k + primer acceso):** Subir CSV de prueba como `admin`, validar ausencia de timeout, creación/actualización en MySQL, evento en `auth.topic` / `eventos` y login del nuevo donante.
- **Flujo 2 (Necesidades):** Loguear como `comedor.escobar` / `password123`, registrar 1 extraordinaria y 1 recurrente, validar 0% cobertura inicial y diferenciación visual.
- **Flujo 3 (Recepción y segmentación):** Como `admin`, cargar lote mixto + foto; validar segmentación automática en `EN_DEPOSITO` por subcategoría, estado (nuevo/usado) y vencimiento.
- **Flujo 4 (Matchmaking y asignación):** Disparar matchmaking manual, revisar Top 10 (semántico + sub-atendidos), confirmar destino → `ASIGNACION_REALIZADA` + notificaciones a Entidad y Donante.
- **Flujo 5 (Planificación logística e inicio):** Disparar planificación, verificar `LISTA_PARA_ENTREGAR`; iniciar ruta como chofer → `EN_TRASLADO` + notificación con link al mapa.
- **Flujo 6 (Tiempo real + confirmación + landing pública):** Correr `script-camiones`, observar camión moviéndose en vivo sin reload (`laura.gomez` y `comedor.escobar`), confirmar recepción con foto → `ENTREGADA`, y abrir `/` y `/donaciones/mapa` en modo incógnito (sin login).
- **Flujo 7 (Cobertura de necesidad):** Confirmar avance parcial (sigue abierta) vs total (extraordinaria `Satisfecha` y cerrada; recurrente mantiene demanda en nuevo período).
- **Flujo 8 (Gamificación + n8n + ranking):** Revisar impacto/misiones como `laura.gomez`, verificar insignia/ascenso, ejecución del workflow n8n (`http://localhost:5678`), y ranking mensual + histórico como `admin` en `/rankings`.

### Bloque B — Flujos de Error (E1 a E3)
- **Error 1 (Seguridad 401/403):**
  - Navegador sin sesión a `/camiones` o `/admin/**` → redirect `/login` o `/forbidden`.
  - Petición directa al Gateway (`http://localhost:8086/api/...`) sin header `Authorization` o con JWT expirado → **HTTP 401**.
  - Petición con JWT de `DONANTE` a endpoint `@SoloAdmin` → **HTTP 403**.
- **Error 2 (Validación front + back):**
  - Bien perecedero con fecha de vencimiento pasada → bloqueado en UI y API (`400`).
  - Necesidad con cantidad `-5` o campos obligatorios vacíos → bloqueado en UI y API (`400`), cero registros creados.
- **Error 3 (Entrega fallida):**
  - Registrar entrega fallida con motivo → `ENTREGA_FALLIDA`, notificaciones a Entidad, Donante y Admin, habilitada para retorno a depósito.

### Bloque C — Prueba de Resiliencia (Modo Degradado)
1. Detener un servicio accesorio:
   - Local: `docker compose stop servicio-notificaciones` (o `servicio-incentivos`).
   - Nube: en la VM Azure (`docker compose -f docker-compose.cloud.yml --env-file .env.cloud stop servicio-notificaciones`) o vía GitHub Actions (`action: stop`, `service: servicio-notificaciones`).
2. Ejecutar una operación core (registrar donación o confirmar entrega).
3. Comprobar: **sin HTTP 500**, operación principal completada, degradación informada de forma coherente.
4. Levantar nuevamente el servicio (`start servicio-notificaciones`).
5. Confirmar en logs y en RabbitMQ Management (`15672` en local) o **CloudAMQP / Grafana Cloud** (en nube) que las colas pendientes se drenaron sin pérdida de eventos ni reinicio global.

## Formato de Reporte
Presentar una tabla con columnas `Flujo | Estado (PASS/FAIL/PARCIAL) | Evidencia | Bloqueantes / Fixes necesarios`.
