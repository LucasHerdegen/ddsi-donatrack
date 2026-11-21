# AGENTS.md — Módulo `api-gateway` (Spring Cloud Gateway — Puerto 8086)

Reglas específicas aplicables al módulo `api-gateway`. Complementa el `AGENTS.md` raíz.

## 1. Stack Reactivo (WebFlux — Regla de Oro)
- `api-gateway` corre sobre **Spring Cloud Gateway + Project Reactor (Netty no bloqueante)**.
- **Prohibido bloquear el event loop:** Nunca usar `.block()`, `RestTemplate`, JDBC ni `Thread.sleep()` dentro de filtros o servicios del gateway. Componer siempre con `Mono` / `Flux`.
- En tests, usar `StepVerifier` (`reactor-test`) y `WebTestClient`.

## 2. Orden y Especificidad de Rutas (`application.properties`)
- Spring Cloud Gateway evalúa rutas en orden y por especificidad de predicados:
  - Las rutas específicas de `servicio-incentivos` (`/api/donantes/*/metricas`, `/api/donantes/*/historial`, `/api/donantes/*/categoria`, `/api/donantes/*/mision`, `/api/donantes/*/insignias/**`, `/api/donantes/para-ranking/**`) **deben declararse ANTES** que la ruta genérica `/api/donantes/**` de `servicio-donaciones`.
  - Si se agrega un endpoint nuevo en cualquier microservicio, verificar que coincida con un predicado existente en `api-gateway/src/main/resources/application.properties`; si no, agregar el path antes de probarlo desde `frontend`.

## 3. Rate Limiting con Redis (`ratelimit/`)
- `FiltroRateLimitGlobal` (`Ordered`: `WRITE_RESPONSE_FILTER_ORDER - 1`) aplica dos políticas respaldadas por **Redis reactivo**:
  - **General (`/api/**`):** ventana deslizante/fija configurable (`100 req/min`, cooldown `600s`).
  - **Autenticación (`/api/auth/**`):** contador de intentos fallidos (`max 10`) con cooldown escalonado (`60s` → `600s` → `3600s`).
- **Rutas excluidas que NO deben limitarse:** `/actuator/**` (healthchecks) y `/com.donatrack.logistica.grpc/**` (streams gRPC de larga duración).
- Respuestas de bloqueo deben retornar HTTP `429` JSON con headers `X-Rate-Limit-Remaining: 0` y `Retry-After` (expuestos además en `globalcors.exposedHeaders`).

## 4. Proxy gRPC H2C y gRPC-Web
- La ruta `servicio-logistica-grpc` (`lb://servicio-logistica-grpc`) enruta `/com.donatrack.logistica.grpc.*/**` hacia el puerto gRPC `9090` de `servicio-logistica` (registrado vía Eureka).
- **No modificar sin probar streaming en vivo:**
  - `server.http2.enabled=true`
  - `spring.cloud.gateway.filter.remove-hop-by-hop.headers` debe preservar `TE` y trailers gRPC.
  - `spring.cloud.gateway.streaming-media-types` debe mantener `application/grpc*`, `application/grpc-web*` y `text/event-stream` para evitar buffering de frames.
  - `globalcors.exposedHeaders` debe incluir `grpc-status,grpc-message,grpc-status-details-bin,x-grpc-web`.
  - Revisar `GrpcGatewayConfiguration.java` y `GrpcWebH2cRoutingFilter.java` antes de alterar filtros globales.
