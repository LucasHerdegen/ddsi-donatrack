# AGENTS.md — Módulo `api-gateway` (Spring Cloud Gateway — Puerto 8086)

Reglas específicas aplicables al módulo `api-gateway`. Complementa el `AGENTS.md` raíz y los registros en `docs/ADRs.md` (ADR-001 a ADR-004).

## 1. Stack Reactivo (WebFlux — Regla de Oro)
- `api-gateway` corre sobre **Spring Cloud Gateway + Project Reactor (Netty no bloqueante)**.
- **Prohibido bloquear el event loop:** Nunca usar `.block()`, `RestTemplate`, JDBC ni `Thread.sleep()` dentro de filtros o servicios del gateway. Componer siempre con `Mono` / `Flux`.
- En tests, usar `StepVerifier` (`reactor-test`) y `WebTestClient`.

## 2. Orden y Especificidad de Rutas (`application.properties`)
- `spring.cloud.gateway.discovery.locator.enabled=false` **debe permanecer deshabilitado** (ADR-003) para evitar bypass de filtros y exposición indirecta de `/actuator/**` de microservicios internos.
- Spring Cloud Gateway evalúa rutas en orden y por especificidad de predicados:
  - Las rutas específicas de carga (`servicio-logistica-uploads` para `POST /api/entregas/*/fotos` y `servicio-donaciones-uploads` para `POST /api/donantes/csv` y `POST /api/donaciones`, límite `50MB`) **deben declararse ANTES** que sus rutas REST generales (`2MB`).
  - Las rutas específicas de `servicio-incentivos` (`/api/donantes/*/metricas`, `/api/donantes/*/historial`, `/api/donantes/*/categoria`, `/api/donantes/*/mision`, `/api/donantes/*/insignias/**`, `/api/donantes/para-ranking/**`) **deben declararse ANTES** que la ruta genérica `/api/donantes/**` de `servicio-donaciones`.
  - Si se agrega un endpoint nuevo en cualquier microservicio, verificar que coincida con un predicado existente en `api-gateway/src/main/resources/application.properties`; si además es público, registrarlo en `PoliticaRutasPublicas.java`.

## 3. Seguridad Perimetral JWT y Hardening (`security/`, `error/`)
- **Defensa en Profundidad (ADR-001):** `FiltroAutenticacionJwt` (orden `0`, luego de `FiltroRateLimitGlobal` en `-2` y antes del enrutamiento en `10000`) valida firma HMAC (`JWT_SECRET`), expiración y rechaza `token_type=REFRESH` con HTTP `401` JSON *fail-fast* (`RespuestaErrorGateway`) + `WWW-Authenticate: Bearer`, manteniendo intacto el header `Authorization` hacia los microservicios (que preservan su validación JWT y RBAC/dominio).
- **CORS único y parametrizable (ADR-003):** centralizado exclusivamente en `GrpcGatewayConfiguration` + `PropiedadesCorsGateway` (`CORS_ALLOWED_ORIGINS`, default `http://localhost:8085,http://127.0.0.1:8085`). No duplicar `spring.cloud.gateway.globalcors` en `application.properties`.
- **Headers de seguridad y Actuator:** `FiltroHeadersSeguridad` (`WebFilter`) agrega `X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`, `Permissions-Policy`, `Cache-Control` (`putIfAbsent`) y `HSTS` (solo sobre HTTPS). Actuator expone únicamente `health,info` (`show-details=when-authorized`); no exponer `/actuator/gateway`.
- **Errores uniformes:** `ManejadorErroresGateway` (`@Order(-2)`) serializa `404`, `413`, `502`, `503`, `504` y `500` bajo `RespuestaErrorGateway` sin filtrar trazas internas.

## 4. Rate Limiting con Redis (`ratelimit/`)
- `FiltroRateLimitGlobal` (`Ordered`: `WRITE_RESPONSE_FILTER_ORDER - 1`) aplica dos políticas respaldadas por **Redis reactivo**:
  - **General (`/api/**`):** ventana deslizante/fija configurable (`100 req/min`, cooldown `600s`). `ClienteKeyResolver` usa `usr:<userId/sub>` **solo cuando el JWT pasa validación criptográfica** en `ValidadorJwtGateway` (cacheado por exchange); ante tokens ausentes o forjados hace fallback a `ip:<clientIp>`.
  - **Autenticación (`/api/auth/**`):** contador de intentos fallidos (`max 10`) con cooldown escalonado (`60s` → `600s` → `3600s`).
- **Rutas excluidas que NO deben limitarse:** `/actuator/**` (healthchecks) y `/com.donatrack.logistica.grpc/**` (streams gRPC de larga duración).
- Respuestas de bloqueo retornan HTTP `429` (`RespuestaErrorGateway`) con headers `X-Rate-Limit-Remaining: 0` y `Retry-After` (expuestos en `GrpcGatewayConfiguration`).

## 5. Resiliencia de Borde (`resilience/`)
- Todas las rutas REST incorporan `RequestSize` (`2MB` general / `50MB` uploads), `CircuitBreaker` de Resilience4j (`cb-*`, `statusCodes=502,503,504`, `TimeLimiter` `10s`, fallback `forward:/fallback/<servicio>` → HTTP `503` JSON uniforme en `FallbackController`) y `Retry` acotado (`2` reintentos, solo método `GET` ante fallos transitorios).
- Timeouts globales del cliente REST: `connect-timeout=3000ms` y `response-timeout=10s`.

## 6. Proxy gRPC H2C y gRPC-Web
- La ruta `servicio-logistica-grpc` (`lb://servicio-logistica-grpc`) enruta `/com.donatrack.logistica.grpc.*/**` hacia el puerto gRPC `9090` de `servicio-logistica` (registrado vía Eureka).
- **No agregar `CircuitBreaker`, `Retry` ni `RequestSize` a la ruta gRPC** y **no modificar sin probar streaming en vivo:**
  - `server.http2.enabled=true`
  - `spring.cloud.gateway.filter.remove-hop-by-hop.headers` debe preservar `TE` y trailers gRPC.
  - `spring.cloud.gateway.streaming-media-types` debe mantener `application/grpc*`, `application/grpc-web*` y `text/event-stream` para evitar buffering de frames.
  - `GrpcGatewayConfiguration` debe exponer `grpc-status,grpc-message,grpc-status-details-bin,x-grpc-web`.
  - Revisar `GrpcGatewayConfiguration.java` y `GrpcWebH2cRoutingFilter.java` antes de alterar filtros globales.
