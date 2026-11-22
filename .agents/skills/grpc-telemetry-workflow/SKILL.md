---
name: grpc-telemetry-workflow
description: >-
  Guides modifying, building, and verifying the real-time truck tracking pipeline across
  camion_tracking.proto, servicio-logistica gRPC server (port 9090), Eureka discovery,
  api-gateway H2C/gRPC-Web proxy, frontend Leaflet live map, and script-camiones simulator.
  Use whenever working on gRPC, Protobuf, live truck tracking, or OSRM simulation.
---

# Pipeline gRPC y Telemetría en Tiempo Real (DonaTrack)

Documenta el recorrido completo de la geolocalización en vivo (Entrega 6 / Flujo 6):

```text
script-camiones (OSRM)
  ──[AMQP: coordenadas.exchange / coordenadas.key]──► servicio-logistica (MongoDB + CamionStreamDispatcher)
  ──[gRPC H2C :9090 (Eureka: servicio-logistica-grpc)]──► api-gateway (:8086, GrpcWebH2cRoutingFilter)
  ──[gRPC-Web stream]──► frontend (js/camiones/grpc-camiones-client.js + Leaflet)
```

## Procedimiento de Cambios en el Contrato `.proto`

1. Editar `servicio-logistica/src/main/proto/camion_tracking.proto`.
2. Regenerar stubs Java y verificar compilación + SpotBugs:
   ```bash
   mvn clean verify -pl servicio-logistica
   ```
   - Confirmar que `spotbugs-exclude.xml` conserva la exclusión de `com.donatrack.logistica.grpc.*`.
3. Actualizar implementación del servidor en `servicio-logistica/.../grpc/`:
   - `CamionTrackingServiceImpl` (RPCs `SeguirCamiones`, `ObtenerUltimaUbicacion`, `ObtenerDashboardUbicaciones`).
   - `CoordinateSanitizer` (rechazar `NaN`, `Infinity`, latitud fuera de `[-90, 90]`, longitud fuera de `[-180, 180]`).
   - `CamionStreamDispatcher` (manejo seguro de clientes desconectados y backpressure).
4. Si cambió el paquete o nombre de servicio/campos Protobuf, sincronizar:
   - `api-gateway/src/main/resources/application.properties` (`routes[5]` predicado `/com.donatrack.logistica.grpc.*/**`) y `FiltroRateLimitGlobal` (`PREFIJO_GRPC`).
   - `frontend/src/main/resources/static/js/camiones/grpc-camiones-client.js` (encoding/decoding binario gRPC-Web).

## Verificación de Extremo a Extremo

1. Levantar infraestructura y servicios (`docker compose up -d` o módulos locales).
2. Confirmar en Eureka (`http://localhost:8761`) que figuren tanto `SERVICIO-LOGISTICA` (`8083`) como `SERVICIO-LOGISTICA-GRPC` (`9090`).
3. Ejecutar el simulador de camiones con los datos de `seeds/seed-mongo.js`:
   ```bash
   mvn -pl script-camiones exec:java "-Dlogistica.url=http://localhost:8083" "-Dvelocidad.multiplicador=10"
   ```
4. Verificar en navegador (sin recargar la página):
   - Donante (`laura.gomez` / `password123`) en `/mis-donaciones` (Donación #11, Camión 1 `AB 123 CD`).
   - Entidad Beneficiaria (`comedor.escobar` / `password123`) en su vista de mapa en vivo.
   - Panel de camiones/telemetría para `admin`.
5. Revisar DevTools → Network: respuesta gRPC-Web con status `200`, streaming incremental sin buffering y trailers `grpc-status: 0` accesibles por CORS.
