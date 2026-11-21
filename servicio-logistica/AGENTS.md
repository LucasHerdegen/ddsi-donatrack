# AGENTS.md — Módulo `servicio-logistica` (HTTP 8083 / gRPC 9090)

Reglas específicas aplicables al módulo `servicio-logistica`. Complementa el `AGENTS.md` raíz.

## 1. Persistencia Documental (MongoDB + Morphia ODM)
- Este servicio usa **MongoDB (`ServicioLogisticaDB`)** con **Morphia ODM** (`MorphiaConfigClass.java`), no Spring Data MongoDB ni JPA.
- Colecciones principales (correlacionadas con `seeds/seed-mongo.js`): `camiones`, `entregas`, `entregas_diarias`, `coordenadas`.
- Los IDs de documentos MongoDB son `ObjectId` (hex string de 24 caracteres). Validar formato antes de convertir a `ObjectId` para responder HTTP 400 en lugar de 500.
- Si se modifican campos en entidades Morphia, revisar impacto en `seeds/seed-mongo.js` para no romper la precarga de demo.

## 2. Servidor gRPC y Protobuf (`src/main/proto/camion_tracking.proto`)
- Contrato gRPC: servicio `com.donatrack.logistica.grpc.CamionTrackingService` con RPCs:
  - `SeguirCamiones` (server-streaming)
  - `ObtenerUltimaUbicacion` (unary)
  - `ObtenerDashboardUbicaciones` (unary)
- El código Java se genera en build vía `protobuf-maven-plugin` en `target/generated-sources/protobuf/`. **Nunca editar código generado** ni quitar su exclusión en `spotbugs-exclude.xml` (`com.donatrack.logistica.grpc.*`).
- El servidor Netty gRPC corre en `${GRPC_SERVER_PORT:9090}` (`GrpcServerLifecycle.java`) y se registra en Eureka como `servicio-logistica-grpc` (`GrpcEurekaRegistration.java` + `eureka.instance.metadata-map.grpc-port`).
- Sanitizar siempre coordenadas entrantes con `CoordinateSanitizer` (latitud `[-90, 90]`, longitud `[-180, 180]`, sin `NaN`/`Infinity`) antes de despachar a `CamionStreamDispatcher`.

## 3. Planificación de Rutas y Webhook Externo
- Integración con el generador de rutas externo (`routing.api.url`, autenticación HMAC-SHA256 vía `ROUTE_GENERATOR_API_KEY` y `ROUTE_GENERATOR_CLIENT_SECRET`):
  - **Lotes obligatorios:** máximo **100 donaciones** por solicitud al proveedor externo.
  - **Callback URL:** exponer endpoint de webhook (`/api/webhook/rutas/**`) para recibir rutas planificadas y gestionar donaciones sin asignar para replanificación.
- **Nunca** commitear API keys ni secrets reales del proveedor en `application.properties`.

## 4. Mensajería RabbitMQ
- `RabbitMQConfig.java`: `coordenadas.exchange` (Direct) + `coordenadas.key` → `coordenadas.queue` (alimentada por `script-camiones` y consumida para streaming gRPC).
- `DonacionesRabbitMQConfig.java`: `donaciones.topic` (Topic) + `donacion.asignada` → `donaciones_asignada_queue`.
- Publica eventos de transición de entregas en `donaciones.topic` y notificaciones en `eventos` (`nueva.notificacion`). Verificar nombres/tipos exactos en `.agents/references/architecture-and-messaging.md`.
