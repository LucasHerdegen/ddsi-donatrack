# Registro de Decisiones de Arquitectura (ADRs) — DonaTrack

Este documento registra de forma cronológica e inmutable las decisiones arquitectónicas relevantes del proyecto **DonaTrack** (UTN FRBA DDSI TPA 2026 — Grupo 04).

## Política de Registro

Cada vez que se tome, modifique o reemplace una decisión con impacto arquitectónico (límites de microservicios, seguridad/autenticación/autorización, API Gateway, mensajería asincrónica, persistencia políglota, resiliencia, protocolos o despliegue), debe agregarse un nuevo ADR numerado secuencialmente (`ADR-NNN`) siguiendo esta estructura:

- **Estado:** `Propuesto` | `Aceptado` | `Reemplazado por ADR-XXX` | `Deprecado`
- **Fecha:** `YYYY-MM-DD`
- **Contexto:** Problema técnico o de dominio, restricciones del stack y hallazgos concretos.
- **Decisión:** Qué se decidió implementar exactamente.
- **Alternativas Consideradas:** Opciones descartadas y por qué.
- **Consecuencias:** Beneficios, trade-offs/riesgos y mitigaciones.
- **Referencias:** Rutas a los componentes/archivos involucrados.

---

## Índice

| ID                                                                                                                                                                     | Título | Estado | Fecha |
|:-----------------------------------------------------------------------------------------------------------------------------------------------------------------------| :--- | :--- | :--- |
| [ADR-001](#adr-001-estrategia-híbrida-de-autenticación-y-autorización-defensa-en-profundidad)                                                                          | Estrategia Híbrida de Autenticación y Autorización (Defensa en Profundidad) | Aceptado | 2026-11-21 |
| [ADR-002](#adr-002-resiliencia-de-borde-en-api-gateway-circuit-breaker-timeouts-retries-y-fallbacks)                                                                   | Resiliencia de Borde en `api-gateway` (Circuit Breaker, Timeouts, Retries y Fallbacks) | Aceptado | 2026-11-21 |
| [ADR-003](#adr-003-hardening-perimetral-cors-unificado-y-contrato-uniforme-de-errores-en-api-gateway)                                                                  | Hardening Perimetral, CORS Unificado y Contrato Uniforme de Errores en `api-gateway` | Aceptado | 2026-11-21 |
| [ADR-004](#adr-004-exposición-de-puertos-internos-en-desarrollodemo-vs-aislamiento-de-red-en-producción)                                                               | Exposición de Puertos Internos en Desarrollo/Demo vs. Aislamiento de Red en Producción | Aceptado | 2026-11-21 |
| [ADR-005](#adr-005-publicación-social-de-insignias-real-en-mastodon-vía-n8n)                                                                                           | Publicación social de insignias real en Mastodon vía n8n | Aceptado | 2026-11-21 |
| [ADR-006](#adr-006-identidad-de-entidades-beneficiarias-matchmaking-dual-y-propagación-asincrónica-de-asignaciones)                                                    | Identidad de Entidades Beneficiarias (`id_usuario`), Matchmaking Dual y Propagación Asincrónica de Asignaciones | Aceptado | 2026-11-21 |
| [ADR-007](#adr-007-alineación-de-contratos-e-integración-asincrónica-con-el-optimizador-de-rutas-externo)                                                              | Alineación de Contratos e Integración Asincrónica con el Optimizador de Rutas Externo | Aceptado | 2026-11-22 |
| [ADR-008](#adr-008-observabilidad-con-opentelemetry-y-stack-grafana-prometheus-loki-tempo)                                                                             | Observabilidad con OpenTelemetry y stack Grafana (Prometheus, Loki, Tempo) | Aceptado | 2026-11-21 |
| [ADR-009](#adr-009-monitoreo-proactivo-y-políticas-de-autorestart)                                                                                                     | Monitoreo proactivo y políticas de autorestart | Aceptado | 2026-11-21 |
| [ADR-010](#adr-010-optimización-validación-síncrona-e-idempotencia-de-la-migración-masiva-csv-de-donantes)                                                             | Optimización, Validación Síncrona e Idempotencia de la Migración Masiva CSV de Donantes | Aceptado | 2026-11-22 |
| [ADR-011](#adr-011-contrato-enriquecido-y-compatible-de-asignación-de-donaciones-para-logística-y-notificaciones)                                                      | Contrato Enriquecido y Compatible de Asignación de Donaciones para Logística y Notificaciones | Aceptado | 2026-11-22 |
| [ADR-012](#adr-012-disparador-a-demanda-de-planificación-de-rutas-asincrónico-y-exposición-en-gestión-de-logística)                                                    | Disparador a Demanda de Planificación de Rutas Asincrónico y Exposición en Gestión de Logística | Aceptado | 2026-11-22 |
| [ADR-013](#adr-013-unificación-de-propiedades-y-credenciales-del-generador-de-rutas-externo)                                                                           | Unificación de Propiedades y Credenciales del Generador de Rutas Externo | Aceptado | 2026-11-23 |
| [ADR-014](#adr-014-patrón-transactional-outbox-para-despacho-resiliente-y-asíncrono-en-servicio-notificaciones)                                                        | Patrón Transactional Outbox para Despacho Resiliente y Asíncrono en `servicio-notificaciones` | Aceptado | 2026-11-23 |
| [ADR-015](#adr-015-idempotencia-en-máquina-de-estados-y-resiliencia-en-listeners-de-eventos-de-logística)                                                              | Idempotencia en Máquina de Estados y Resiliencia en Listeners de Eventos de Logística | Aceptado | 2026-11-23 |
| [ADR-016](#adr-016-patrón-transactional-inbox-para-ingesta-resiliente-y-desacoplada-de-rutas-en-servicio-logistica)                                                    | Patrón Transactional Inbox para Ingesta Resiliente y Desacoplada de Rutas en `servicio-logistica` | Aceptado | 2026-11-23 |
| [ADR-017](#adr-017-preservación-de-sesión-administrativa-en-registro-asistido-y-selección-visual-en-directorio-de-donantes)                                            | Preservación de Sesión Administrativa en Registro Asistido y Selección Visual en Directorio de Donantes | Aceptado | 2026-11-23 |
| [ADR-018](#adr-018-distribución-de-fotos-de-comprobante-vía-url-relativa-en-logística-y-enriquecimiento-idempotente-del-evento-donacionentregada)                      | Distribución de Fotos de Comprobante vía URL Relativa en Logística y Enriquecimiento Idempotente del Evento `donacion.entregada` | Aceptado | 2026-11-23 |
| [ADR-019](#adr-019-autorización-de-pertenencia-anti-idor-validación-geoespacial-estricta-y-unificación-horaria-art-en-logística-y-persistencia)                        | Autorización de Pertenencia (Anti-IDOR), Validación Geoespacial Estricta y Unificación Horaria ART en Logística y Persistencia | Aceptado | 2026-11-23 |
| [ADR-020](#adr-020-operación-resiliente-y-contenerizada-del-simulador-de-flota-script-camiones-con-perfil-docker-simulador)                                            | Operación Resiliente y Contenerizada del Simulador de Flota (`script-camiones`) con Perfil Docker `simulador` | Aceptado | 2026-11-23 |
| [ADR-021](#adr-021-almacenamiento-de-imágenes-en-object-storage-y-entrega-por-cdn-supabase-storage-con-fallback-base64)                                                | Almacenamiento de Imágenes en Object Storage y Entrega por CDN (Supabase Storage con Fallback Base64) | Aceptado | 2026-11-23 |
| [ADR-022](#adr-022-transparencia-inmediata-en-landing-pública-integridad-de-telemetría-rest-y-endurecimiento-del-flujo-de-entrega)                                     | Transparencia Inmediata en Landing Pública, Integridad de Telemetría REST y Endurecimiento del Flujo de Entrega | Aceptado | 2026-11-23 |
| [ADR-023](#adr-023-cobertura-efectiva-por-entrega-confirmada-cupo-comprometido-en-tránsito-y-endurecimiento-rbac-en-graphql-y-entidades-flujo-7)                       | Cobertura Efectiva por Entrega Confirmada, Cupo Comprometido en Tránsito y Endurecimiento RBAC en GraphQL y Entidades (Flujo 7) | Aceptada | 2026-11-23 |
| [ADR-024](#adr-024-aislamiento-de-despacho-masivo-en-outboxsendgrid-validación-estricta-csv-y-sincronización-de-perfiles-de-donantes)                                  | Aislamiento de Despacho Masivo en Outbox/SendGrid, Validación Estricta CSV y Sincronización de Perfiles de Donantes | Aceptado | 2026-11-23 |
| [ADR-025](#adr-025-propiedad-del-ranking-mensual-en-servicio-incentivos-control-anti-idor-reglas-de-entrega-efectiva-y-difusión-social-completa-flujo-8)               | Propiedad del Ranking Mensual en `servicio-incentivos`, Control Anti-IDOR, Reglas de Entrega Efectiva y Difusión Social Completa (Flujo 8) | Aceptada | 2026-11-23 |
| [ADR-026](#adr-026-acotamiento-de-acceso-público-sanitización-de-pii-en-donaciones-segmentadas-y-validación-doble-de-fotografías-flujo-3)                              | Acotamiento de Acceso Público, Sanitización de PII en Donaciones Segmentadas y Validación Doble de Fotografías (Flujo 3) | Aceptada | 2026-11-24 |
| [ADR-027](#adr-027-endurecimiento-integral-de-seguridad-defensa-en-profundidad-en-notificacionesgraphqlrefresh-tokens-y-manejo-de-sesión-en-frontend-flujo-de-error-1) | Endurecimiento Integral de Seguridad, Defensa en Profundidad en Notificaciones/GraphQL/Refresh Tokens y Manejo de Sesión en Frontend (Flujo de Error 1) | Aceptada | 2026-11-24 |
| [ADR-028](#adr-028-suscripción-de-servicio-notificaciones-a-usuario-registrado-en-rabbitmq-para-persistencia-de-contacto-y-despacho-en-outbox)                         | Suscripción de `servicio-notificaciones` a `usuario.registrado` en RabbitMQ para Persistencia de Contacto y Despacho en Outbox | Aceptada | 2026-11-24 |
| [ADR-029](#adr-029-notificación-broadcast-a-administradores-sincronización-donaciondevuelta-y-ciclo-de-replanificación-logística-flujo-de-error-3)                     | Notificación Broadcast a Administradores, Sincronización `donacion.devuelta` y Ciclo de Replanificación Logística (Flujo de Error 3) | Aceptada | 2026-11-24 |
| [ADR-030](#adr-030-unificación-de-persistencia-relacional-en-donatrack_db-y-aislamiento-de-tabla-donante_incentivo)                                                    | Unificación de Persistencia Relacional en `donatrack_db` y Aislamiento de Tabla `donante_incentivo` | Aceptada | 2026-11-24 |
| [ADR-031](#adr-031-degradación-explícita-en-frontend-preservación-de-ruta-original-en-fallbacks-y-convergencia-ágil-en-gatewayeureka-flujo-de-resiliencia)             | Degradación Explícita en Frontend, Preservación de Ruta Original en Fallbacks y Convergencia Ágil en Gateway/Eureka (Flujo de Resiliencia) | Aceptada | 2026-11-24 |
| [ADR-032](#adr-032-arquitectura-de-despliegue-multi-cloud-gratuita-docker-compose--caddy-y-servicios-gestionados-always-free)                                          | Arquitectura de Despliegue Multi-Cloud Gratuita (Docker Compose + Caddy y Servicios Gestionados Always Free) | Aceptada | 2026-11-24 |
| [ADR-033](#adr-032-ejecución-asincrónica-del-batch-de-asignación-de-donaciones-202-accepted)                                                                           | Ejecución Asincrónica del Batch de Asignación de Donaciones (202 Accepted) | Aceptado | 2026-11-25 |
| [ADR-036](#adr-036-optimización-multi-imagen-subida-paralela-y-aislamiento-de-timeouts-en-recepción-de-donaciones)                                                      | Optimización Multi-Imagen, Subida Paralela y Aislamiento de Timeouts en Recepción de Donaciones | Aceptado | 2026-11-25 |

---

## ADR-001: Estrategia Híbrida de Autenticación y Autorización (Defensa en Profundidad)

- **Estado:** Aceptado
- **Fecha:** 2026-11-21

### Contexto
En DonaTrack la emisión de identidad (registro, login, OAuth2, refresh token, cambio de contraseña) reside en `servicio-autenticacion`, mientras que los microservicios de negocio (`servicio-donaciones`, `servicio-incentivos`, `servicio-logistica`, `servicio-notificaciones`) validan el JWT mediante filtros locales y aplican reglas de autorización fina (`@SoloAdmin`, `@RolesPermitidos`, `@JwtUser`).

Antes de esta decisión, `api-gateway` no validaba JWT en el perímetro:
1. Cualquier petición sin token o con token expirado/inválido cruzaba el Gateway y consumía red/hilos de los microservicios antes de recibir HTTP `401`.
2. `ClienteKeyResolver` en el Rate Limiter hasheaba el string crudo del header `Authorization: Bearer ...` sin verificar su firma, permitiendo evadir el límite por IP rotando tokens falsos.
3. Existían asimetrías de cobertura en los microservicios (ej. `servicio-notificaciones` filtraba únicamente `GET /api/notificaciones/{id}`).

Se evaluó si convenía migrar **toda** la autenticación y autorización al API Gateway.

### Decisión
Adoptar un modelo híbrido de **Defensa en Profundidad** dividido en tres capas explícitas:
1. **Emisión y ciclo de vida de identidad (`servicio-autenticacion`):** permanece desacoplada del Gateway para no mezclar WebFlux/Netty no bloqueante con JPA/MySQL, BCrypt ni lógica de usuarios.
2. **Validación perimetral JWT en `api-gateway` (`ValidadorJwtGateway` + `FiltroAutenticacionJwt` + `PoliticaRutasPublicas`):**
   - Valida firma HMAC (`JWT_SECRET`), expiración y rechaza tokens con `token_type=REFRESH` antes de enrutar (`401 Unauthorized` JSON *fail-fast* con `WWW-Authenticate: Bearer`).
   - Mantiene explícitamente exentas las rutas públicas y webhooks del dominio (`OPTIONS`, `/actuator/**`, `/fallback/**`, streams gRPC `/com.donatrack.logistica.grpc.**`, `POST /api/auth/{login,register,social-login,refresh}`, `GET` públicos de catálogos, donaciones segmentadas, entidades beneficiarias y `/api/entregas/diarias/hoy`, y webhooks `/api/webhook/rutas/**` y `/api/notificaciones/estados/**`).
   - Cachea el resultado de validación en el `ServerWebExchange` para evitar doble verificación HMAC y alimenta a `ClienteKeyResolver`, que usa el `userId`/`sub` verificado (`usr:<id>`) para Rate Limiting y hace fallback a IP (`ip:<ip>`) cuando el token es ausente o inválido.
   - Reenvía intacto el header `Authorization: Bearer <token>` a los microservicios destino.
3. **Autorización de grano fino (RBAC y ownership) en cada microservicio:** los microservicios conservan sus filtros JWT y reglas de dominio (`@SoloAdmin`, `@RolesPermitidos`, `@JwtUser`, validación del body en `POST /api/auth/register`), evitando acoplar reglas de negocio al Gateway.

### Alternativas Consideradas
1. **Migrar 100% de AuthN y AuthZ al Gateway eliminando seguridad de microservicios (patrón *trusted headers* `X-User-Id`/`X-User-Role`):** descartada porque (a) acoplaría reglas dependientes de verbo, recurso, ownership y payload al Gateway, (b) requeriría bloquear todo acceso directo a los puertos internos o introducir mTLS para evitar *header spoofing*, y (c) dificultaría pruebas directas por microservicio y la ejecución de `script-camiones`.
2. **No validar JWT en el Gateway:** descartada porque mantiene la vulnerabilidad de evasión del Rate Limiter por tokens falsos, permite que tráfico no autenticado sature microservicios internos y no cierra brechas perimetrales como la de `servicio-notificaciones`.
3. **Extraer un módulo Maven compartido `common-security`:** pospuesta como refactorización futura opcional para reducir duplicación interna sin alterar el alcance de esta iteración.

### Consecuencias
- **Positivas:** rechazo *fail-fast* `401` en el borde, Rate Limiting resistente a tokens forjados usando `userId` real, cierre inmediato de endpoints de notificaciones expuestos al entrar por el Gateway, y narrativa sólida de Defensa en Profundidad para la defensa oral.
- **Negativas / Trade-offs:** todo endpoint público nuevo en un microservicio debe declararse también en `PoliticaRutasPublicas`; `JWT_SECRET` debe compartirse también con `api-gateway` vía entorno (`.env`).
- **Mitigaciones:** cobertura con tests parametrizados en `FiltroAutenticacionJwtTest` y paridad explícita documentada en `api-gateway/AGENTS.md`.

### Referencias
- `api-gateway/src/main/java/com/donatrack/apigateway/security/ValidadorJwtGateway.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/security/PoliticaRutasPublicas.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/security/FiltroAutenticacionJwt.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/ratelimit/ClienteKeyResolver.java`

---

## ADR-002: Resiliencia de Borde en `api-gateway` (Circuit Breaker, Timeouts, Retries y Fallbacks)

- **Estado:** Aceptado
- **Fecha:** 2026-11-21

### Contexto
El Flujo de Resiliencia de la Entrega Final exige que la caída deliberada de un servicio dependiente (ej. `servicio-notificaciones` o `servicio-incentivos`) no provoque errores `500` crudos ni bloquee el resto de la plataforma. Anteriormente `api-gateway` no definía timeouts explícitos para su cliente HTTP REST ni contaba con Circuit Breakers, retries controlados ni respuestas fallback uniformes.

### Decisión
Centralizar la resiliencia de borde en `api-gateway` sobre el stack reactivo sin bloquear el event loop:
1. **Resilience4j Reactive (`ResilienceGatewayConfiguration` + `PropiedadesResilienciaGateway`):** Circuit Breaker dedicado por microservicio (`cb-autenticacion`, `cb-notificaciones`, `cb-logistica`, `cb-incentivos`, `cb-donaciones`) con ventana basada en conteo (`slidingWindowSize=10`, `minimumNumberOfCalls=5`, `failureRateThreshold=50%`, `waitDurationInOpenState=15s`, `permittedNumberOfCallsInHalfOpenState=3`) y `TimeLimiter` de `10s` (sobrescribiendo el default de `1s` de Resilience4j para no cortar operaciones válidas como matchmaking o cargas).
2. **Solo fallos de infraestructura/5xx abren el circuito:** el filtro `CircuitBreaker` evalúa `statusCodes=502,503,504` y excepciones de red/timeout/Eureka (`NotFoundException`, `IOException`, `TimeoutException`), evitando que errores de cliente (`400`, `401`, `403`, `404`) abran el circuito.
3. **Fallbacks controlados (`FallbackController`):** cada ruta REST redirige a `forward:/fallback/<servicio>`, respondiendo HTTP `503 Service Unavailable` con JSON uniforme (`status`, `error`, `message`, `service`, `path`, `degraded: true`, `timestamp`), integrable directamente con el manejo degradado de `frontend`.
4. **Timeouts globales REST:** `connect-timeout=3000ms` y `response-timeout=10s`.
5. **Retries exclusivamente idempotentes:** filtro `Retry` con máximo `2` reintentos y *backoff* exponencial (`100ms`–`500ms`) limitado estrictamente a método `GET` ante `502`/`503`/`504`, `IOException` o `TimeoutException` (nunca en `POST`/`PUT`/`PATCH`/`DELETE` para evitar duplicación de mutaciones).
6. **Exclusión explícita de gRPC streaming:** la ruta `servicio-logistica-grpc` queda exenta de `CircuitBreaker` y `Retry` para no interrumpir streams server-side de larga duración (`SeguirCamiones`).

### Alternativas Consideradas
1. **Manejar resiliencia únicamente en `frontend` (`RestClientConfig`):** insuficiente porque clientes API directos (Postman, integraciones externas) recibirían errores crudos y el Gateway seguiría acumulando conexiones contra instancias caídas.
2. **Aplicar `Retry` a todos los métodos HTTP:** descartada por riesgo de duplicar creación de donaciones, altas de usuarios o cambios de estado no idempotentes.

### Consecuencias
- **Positivas:** aislamiento de fallos por servicio, respuesta inmediata (*fail-fast*) cuando el circuito está abierto y degradación controlada compatible con el Flujo de Resiliencia.
- **Negativas / Trade-offs:** endpoints síncronos que tarden más de `10s` dispararán timeout (mitigado haciendo `@Async` la importación CSV de >10k filas y parametrizando `GATEWAY_CB_TIMEOUT_SECONDS`).

### Referencias
- `api-gateway/src/main/java/com/donatrack/apigateway/resilience/ResilienceGatewayConfiguration.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/resilience/PropiedadesResilienciaGateway.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/resilience/FallbackController.java`
- `api-gateway/src/main/resources/application.properties`

---

## ADR-003: Hardening Perimetral, CORS Unificado y Contrato Uniforme de Errores en `api-gateway`

- **Estado:** Aceptado
- **Fecha:** 2026-11-21

### Contexto
Una auditoría de configuración en `api-gateway` detectó cinco debilidades perimetrales:
1. `spring.cloud.gateway.discovery.locator.enabled=true` creaba rutas automáticas por nombre de servicio Eureka (ej. `/servicio-donaciones/actuator/**`), permitiendo esquivar filtros declarados en las rutas explícitas.
2. `management.endpoints.web.exposure.include=health,info,gateway` con `management.endpoint.gateway.access=unrestricted` exponía `/actuator/gateway` sin autenticación.
3. La configuración de CORS estaba duplicada entre `spring.cloud.gateway.globalcors` y `GrpcGatewayConfiguration` (`CorsWebFilter`), ambos abiertos con `*`.
4. `spring.codec.max-in-memory-size=50MB` permitía payloads de 50 MB en cualquier endpoint REST sin distinción de ruta, y faltaban cabeceras HTTP de seguridad estándar.
5. Los errores generados por el propio Gateway (`404`, `413`, `502`, `503`, `504`) devolvían formatos heterogéneos respecto a los `429` del Rate Limiter y los microservicios.

### Decisión
1. **Deshabilitar `discovery.locator`:** fijar `spring.cloud.gateway.discovery.locator.enabled=false` para que solo exista el enrutamiento explícito auditado.
2. **Restringir Actuator:** exponer únicamente `health,info` con `show-details=when-authorized`, cerrando `/actuator/gateway`.
3. **Unificar CORS en un único `CorsWebFilter` parametrizable:** eliminar `globalcors` de `application.properties` y centralizar la política en `GrpcGatewayConfiguration` + `PropiedadesCorsGateway` controlada por `CORS_ALLOWED_ORIGINS` (default seguro `http://localhost:8085,http://127.0.0.1:8085`), preservando cabeceras expuestas de gRPC-Web y Rate Limiting.
4. **Cabeceras HTTP de seguridad globales (`FiltroHeadersSeguridad`):** `WebFilter` reactivo que agrega vía `beforeCommit` `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: strict-origin-when-cross-origin`, `Permissions-Policy`, `Cache-Control: no-store` (`putIfAbsent`, respetando `no-cache, no-transform` de gRPC) y `Strict-Transport-Security` solo sobre tráfico HTTPS/`X-Forwarded-Proto: https`.
5. **Límite de tamaño de payload por ruta (`RequestSize`):** acotar a `2MB` todas las rutas REST generales y declarar rutas específicas previas con `50MB` únicamente para cargas legítimas (`POST /api/donantes/csv`, `POST /api/donaciones`, `POST /api/entregas/*/fotos`), manteniendo exento el streaming gRPC.
6. **Contrato JSON uniforme de errores (`RespuestaErrorGateway` + `ManejadorErroresGateway`):** serializar `401`, `404`, `413`, `429`, `502`, `503`, `504` y `500` bajo un único esquema JSON sin filtrar stack traces ni hostnames internos.

### Alternativas Consideradas
1. **Mantener `allowedOriginPatterns=*` por defecto:** descartada por vulnerar el principio de mínimo privilegio en navegadores; en caso de necesitar otro origen durante demos, se habilita explícitamente vía variable de entorno `CORS_ALLOWED_ORIGINS`.
2. **Mantener un límite único global de `50MB`:** descartada porque expone a agotamiento de memoria a endpoints pequeños como login o consultas JSON.

### Consecuencias
- **Positivas:** superficie de ataque sustancialmente menor, CORS sin duplicidad ni wildcard abierto, protección contra abuso de payload y respuestas de error predecibles.
- **Negativas / Trade-offs:** cualquier cliente web ejecutándose en un puerto distinto a `8085` deberá declararse en `CORS_ALLOWED_ORIGINS`; si se agrega un nuevo endpoint de carga pesada (>2 MB), deberá incluirse en una ruta `-uploads`.

### Referencias
- `api-gateway/src/main/java/com/donatrack/apigateway/config/GrpcGatewayConfiguration.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/security/PropiedadesCorsGateway.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/security/FiltroHeadersSeguridad.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/error/RespuestaErrorGateway.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/error/ManejadorErroresGateway.java`
- `api-gateway/src/main/resources/application.properties`

---

## ADR-004: Exposición de Puertos Internos en Desarrollo/Demo vs. Aislamiento de Red en Producción

- **Estado:** Aceptado
- **Fecha:** 2026-11-21

### Contexto
En `docker-compose.yml` los microservicios backend (`servicio-autenticacion:8080`, `servicio-donaciones:8081`, `servicio-incentivos:8082`, `servicio-logistica:8083`, `servicio-notificaciones:8084`) exponen sus puertos hacia el host. En un entorno productivo ideal, solo `api-gateway` (`8086`) y `frontend` (`8085`) deberían ser accesibles externamente.

### Decisión
Mantener los puertos `8080`–`8084` publicados en `docker-compose.yml` para el entorno de desarrollo y defensa académica, mitigando el riesgo mediante la **Defensa en Profundidad** definida en [ADR-001](#adr-001-estrategia-híbrida-de-autenticación-y-autorización-defensa-en-profundidad) (cada microservicio continúa validando firma JWT y RBAC de forma independiente), y establecer como lineamiento obligatorio para un despliegue productivo el cierre de dichos puertos en red interna Docker (`expose` en lugar de `ports`) junto con terminación TLS en el borde.

### Alternativas Consideradas
1. **Eliminar inmediatamente `ports:` de los microservicios en `docker-compose.yml`:** descartada para esta etapa porque rompería el acceso directo a las UIs individuales de Swagger (`/swagger-ui.html` en cada servicio), pruebas aisladas con Postman durante la defensa y el valor por defecto `http://localhost:8083` de `script-camiones`.

### Consecuencias
- **Positivas:** conserva ergonomía de desarrollo, depuración por servicio y compatibilidad con `script-camiones` sin sacrificar autenticación/autorización en los microservicios.
- **Negativas / Trade-offs:** el Rate Limiting y los Circuit Breakers del Gateway solo aplican al tráfico que ingresa por `:8086`; en producción es indispensable crear un override (`docker-compose.prod.yml`) que remueva los `ports:` internos y fuerce todo tráfico por el Gateway sobre HTTPS.

### Referencias
- `docker-compose.yml`
- `.env.example`

---

## ADR-005: Publicación social de insignias real en Mastodon vía n8n

- **Estado:** Aceptado
- **Fecha:** 2026-11-21 (actualizado 2026-11-22: la publicación pasa a `servicio-incentivos`)

### Contexto
El Flujo 8 pide que, al obtener una insignia, se publique automáticamente en una red social con una imagen generada. Hasta ahora `servicio-notificaciones` llamaba a un workflow de n8n que **simulaba** la publicación (devolvía un `postId` inventado). En paralelo existía `n8n/workflows/insignia-publicacion.json`, que sí publicaba en Mastodon, pero escuchaba en una ruta UUID que ningún servicio llamaba y tenía el token de Browserless escrito en la URL.

### Decisión
Unificar ambos en `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/workflows/PublicacionInsigniaDonaTrack.json` (ID `iGgo2suX9plBPznh`), que `docker-compose.yml` importa y publica al arrancar n8n:
- **Quién llama:** `servicio-incentivos` (`N8nWebhookClient`), después del commit de la transacción que otorga la insignia, con timeouts de 2 s (conexión) y 5 s (lectura). `servicio-notificaciones` se encarga sólo de notificar al usuario (email, SMS, WhatsApp) a partir del evento `insignia.cumplida` y ya no llama a n8n.
- Contrato: `POST /webhook/insignia-obtenida` con `{idUsuario, nombreDonante, nombreInsignia, descripcion, fotoInsignia}`; responde 400 si faltan campos.
- Responde **202 apenas valida** y recién después genera la tarjeta HTML, la captura con Browserless y la publica en `mastodon.social` (`/api/v1/media` + `/api/v1/statuses`).
- Los secretos salen de `BROWSERLESS_TOKEN` y `MASTODON_ACCESS_TOKEN` (ver `n8n.env.example`); ninguno queda en el JSON.
- El texto no incluye menciones `@usuario`: el usuario de DonaTrack no es una cuenta de Mastodon y se podría mencionar a una persona ajena.

### Alternativas Consideradas
1. **Responder recién al terminar de publicar:** descartada; Browserless más dos llamadas a Mastodon pueden superar el timeout de lectura de 5 s de `N8nWebhookClient`.
2. **Publicar desde Java con un cliente de Mastodon:** descartada; el enunciado pide un flujo automatizado y cambiar de red social no debe exigir recompilar.
3. **Conservar el mock:** descartada al contar con una cuenta y un token reales.
4. **Que publique `servicio-notificaciones` al consumir `insignia.cumplida`:** descartada; mezcla la difusión pública con las notificaciones al usuario. Además, mientras las dos llamadas convivieron, cada insignia se intentaba publicar dos veces.

### Consecuencias
- **Positivas:** la publicación es real y automática; la caída de n8n, Browserless o Mastodon no afecta la insignia ni la notificación al donante (modo degradado).
- **Negativas / Trade-offs:** el resultado de la publicación no vuelve a ningún servicio; la evidencia está en las ejecuciones de n8n y en la cuenta de Mastodon. Cada prueba publica un post público.

### Referencias
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/workflows/PublicacionInsigniaDonaTrack.json`
- `servicio-incentivos/.../clients/N8nWebhookClient.java`, `.../services/NotificacionInsigniaN8nService.java`
- `docker-compose.yml` (servicio `n8n`), `n8n.env.example`

---

## ADR-006: Identidad de Entidades Beneficiarias (1:1 + `id_usuario`), Matchmaking Dual, GraphQL y Propagación Asincrónica de Asignaciones

- **Estado:** Aceptado (Actualizado tras integración GraphQL e IDs 1:1)
- **Fecha:** 2026-11-22

### Contexto
Al auditar extremo a extremo los Flujos 2 (Declaración de necesidades por Entidad Beneficiaria) y 4 (Matchmaking y asignación de destino), e integrar la capa GraphQL (`servicio-donaciones` + `frontend`) junto con la convención de IDs 1:1 de entidades semilla (`17..29`), se identificaron cuatro acoplamientos críticos entre microservicios:
1. `entidad_beneficiaria` carecía de vínculo explícito hacia `usuario.id` para entidades no-1:1 (`21..29`, cuyos usuarios son `23..31` para evitar colisión con choferes `21..22`). Asimismo, el `frontend` consultaba notificaciones usando el ID de entidad en lugar de `sesion.id()` (ID de usuario autenticado), provocando riesgo de lecturas cruzadas entre roles.
2. El algoritmo de matchmaking (`AsignadorDonaciones`) intersectaba con `retainAll` los resultados de ambos algoritmos en vez de preservar los dos rankings ordenados por puntaje y resaltar sus coincidencias; el batch scheduler operaba sin `@Transactional` causando `LazyInitializationException`, y las necesidades recurrentes carecían de ventana temporal (`SEMANAL`, `QUINCENAL`, `MENSUAL`), motivo extraordinario, cierre permanente y unidad de medida en `Subcategoria`.
3. Al incorporar GraphQL en `servicio-donaciones` y `frontend` para consultar `necesidadesPorEntidad` y `rankingsPorDonacion`, el schema inicial omitía campos ricos de Flujo 2/4 (`unidadMedida`, `motivo`, `cantidadRestante`, `porcentajeCobertura`, fechas de período/límite, `periodosRenovados`, `estaSatisfecha`, `estaCerrada`, `puntaje`, `detallePuntaje`, `enConsenso`, `tipoAlgoritmo`, `nombreAlgoritmo`, `descripcionAlgoritmo`, `fechaCalculo`) y el fallback REST apuntaba a una ruta incorrecta.
4. Al confirmar una asignación, `servicio-donaciones` emitía únicamente `donacion.asignada` hacia `donaciones.topic` (para logística/incentivos), omitiendo `donacion.asignacion` en el exchange `eventos` para `servicio-notificaciones`, mientras que `servicio-logistica` declaraba la cola `donaciones_asignada_queue` sin ningún `@RabbitListener` conectado para crear la `Entrega` inicial en MongoDB.

### Decisión
1. **Identidad unificada 1:1 + `id_usuario` (`getUsuarioIdEfectivo()`):** Mantener `id` sin `AUTO_INCREMENT` en `entidad_beneficiaria` (`17..20` comparten ID 1:1 con `usuario.id`; `21..29` referencian explícitamente `id_usuario = 23..31`), conservar la columna única y nullable `id_usuario` con `getUsuarioIdEfectivo()` (`id_usuario != null ? id_usuario : id`), exponer `GET /api/entidades-beneficiarias/usuario/{usuarioId}` y validar ownership (`X-User-Id` + rol) en endpoints de escritura y notificaciones (`/api/entidades-beneficiarias/{idEntidad}/necesidades/**` y `GET/PATCH /api/notificaciones/{userId}`). En el `frontend`, `EntidadBeneficiariaIdResolver` consulta dinámicamente ese endpoint (con fallback) y separa estrictamente `idEntidad` (dominio donaciones/necesidades) de `sesion.id()` (notificaciones).
2. **Modelo rico de Necesidades y Matchmaking Dual:** Incorporar `unidad_medida` en `Subcategoria`, distinguir necesidades extraordinarias (`motivo`, `fechaLimite`, cierre permanente al llegar al 100%) de recurrentes (`PeriodicidadNecesidad`: `SEMANAL`/`QUINCENAL`/`MENSUAL`, reinicio de `cantidadRecibida` por período mediante `RenovarNecesidadesRecurrentesJob` y renovación lazy en consulta/matchmaking). Persistir en `RankingNecesidades` + `RankingNecesidadItem` ambos algoritmos por separado (`COMPATIBILIDAD_SEMANTICA` y `PRIORIDAD_SUBATENDIDOS`) más un ranking destacado `COINCIDENCIAS` cuando comparten candidatas en el Top 10, recalculando de forma idempotente y transaccional.
3. **Contrato GraphQL extendido con fallback REST:** Extender `donaciones.graphqls` y `GraphQLDonacionesServiceImplem` (`NecesidadesPorEntidad` y `RankingsPorDonacion`) con los campos completos de Flujos 2 y 4, manteniendo fallback REST sobre `/api/rankings/{id}` (vía API Gateway `:8086`, con validación JWT perimetral en `/graphql`, `/api/entidades-beneficiarias/usuario/**` y `/api/entidades-beneficiarias/*/donaciones`).
4. **RBAC previo a Bean Validation en alta de necesidades:** En `NecesidadesMaterialesController.registrarNecesidad`, verificar rol autorizado y propiedad de entidad antes de invocar programáticamente `Validator.validate(dto)`, garantizando respuesta `403 Forbidden` incluso ante payloads inválidos o vacíos.
5. **Doble publicación RabbitMQ y desacople de fallos externos:** Al ejecutar `AsignarStrategy`, `servicio-donaciones` publica simultáneamente `DonacionAsignadaEvent` (incluyendo `entidadUsuarioId = entidad.getUsuarioIdEfectivo()`) en `donaciones.topic` (`donacion.asignada`) y `DonacionAsignacionNotificacion` en `eventos` (`donacion.asignacion`). `DonacionAsignadaListener` en `servicio-logistica` consume `donaciones_asignada_queue` de manera idempotente para crear la `Entrega` en `PENDIENTE`. En `servicio-notificaciones`, `Notificador` persiste la notificación interna antes de invocar canales externos (SendGrid/Twilio) encapsulados en `try/catch` sin mutar colecciones lazy inversas para evitar rollbacks en la base ante credenciales sandbox o fallos de red.

### Alternativas Consideradas
1. **Usar IDs secuenciales `1..13` para `entidad_beneficiaria` o forzar solo 1:1 sin `id_usuario`:** descartada; rompería los seeds compartidos de Logística (`17..21` en MongoDB) o impediría asociar usuarios `23..31` a las entidades `21..29` por colisión con choferes `21..22`.
2. **Llamada HTTP sincrónica desde `servicio-donaciones` hacia `servicio-notificaciones` y `servicio-logistica` durante la asignación:** descartada; acoplaría la disponibilidad de servicios accesorios al flujo crítico de depósito, incumpliendo el patrón de resiliencia y mensajería asincrónica del sistema.
3. **Guardar un único ranking pre-intersectado o duplicar un endpoint GraphQL mínimo sin datos de cobertura:** descartada por ocultar información de scoring individual y progreso de cobertura en Flujos 2 y 4.

### Consecuencias
- **Positivas:** multi-tenancy estricto para entidades y notificaciones (403 ante acceso cruzado), experiencia completa de matchmaking y necesidades vía GraphQL con fallback REST resiliente, trazabilidad continua hasta Logística (MongoDB `ServicioLogisticaDB`) y dualidad real de notificaciones en BD tanto para Donante como para Entidad Beneficiaria sin riesgo de loop infinito en RabbitMQ ni rollback por proveedores externos.
- **Negativas / Trade-offs:** `servicio-donaciones` duplica el payload de asignación en dos exchanges (`donaciones.topic` y `eventos`) para respetar las colas heterogéneas existentes sin romper los consumidores previos de Entrega 5/6.

### Referencias
- `servicio-donaciones/.../domain/entidadbeneficiaria/EntidadBeneficiaria.java`
- `servicio-donaciones/.../domain/necesidadmaterial/{NecesidadMaterial,PeriodicidadNecesidad}.java`
- `servicio-donaciones/.../domain/asignaciondonaciones/{AsignadorDonaciones,CompatibilidadSemantica,PrioridadSubatendidos,RankingNecesidades,RankingNecesidadItem}.java`
- `servicio-donaciones/src/main/resources/graphql/schema/donaciones.graphqls`
- `servicio-donaciones/.../events/RabbitMQEventPublisher.java`
- `servicio-logistica/.../events/DonacionAsignadaListener.java`
- `servicio-notificaciones/.../events/listeners/DonacionListener.java` y `.../Notificador.java`
- `frontend/.../services/EntidadBeneficiariaIdResolver.java` y `.../services/implems/{GraphQLDonacionesServiceImplem,DonacionServiceImplem,DonacionesServiceImplem}.java`
- `seeds/seed-mysql.sql`, `seeds/seed-mongo.js`, `docker-compose.yml`

---

## ADR-007: Alineación de Contratos e Integración Asincrónica con el Optimizador de Rutas Externo

- **Estado:** Aceptado
- **Fecha:** 2026-11-22

### Contexto
El microservicio `servicio-logistica` se integra con la API externa de optimización matemática de rutas (`Route Generator API` v1.0, OpenAPI 3.0.0). Se detectaron discrepancias entre las clases DTO/servicios de `servicio-logistica` y el contrato OpenAPI provisto:
1. `RoutingApiClient` enviaba `x-api-key: ...` cuando la especificación exige autenticación HTTP Bearer (`Authorization: Bearer <apiKey>`).
2. En `DeliveryDto`, la API requiere `WeightKg` y `VolumeM3` (PascalCase), mientras que Jackson generaba minúsculas, resultando en HTTP `400 Bad Request`.
3. `PlanRouteRequest` tenía el campo `warehouseDto` en lugar de `warehouse`, provocando HTTP `400 Bad Request`.
4. `HMACServiceImpl` inyectaba `"route-generator.api-key"` y `"route-generator.algorithm"` como strings literales por falta de `${...}`, haciendo fallar la verificación de firma `X-Signature` con HTTP `401 Unauthorized`.
5. En `RutaDto`, `totalDistanceKm` estaba definido como `int` cuando la API entrega valores en coma flotante (`Double`/`Float`, ej: `8.27`, `26.4`).
6. En `RoutingRequestMapper` y `RutasServiceImpl` existía un desfase de identificadores: se enviaban códigos comerciales (`ENT-004-ESCOBAR`) y patentes (`AB 123 CD`), pero `RutasServiceImpl` intentaba convertirlos rígidamente a `Long` (`NumberFormatException`) y `ObjectId` (`ObjectId.isValid() == false`), omitiendo el guardado en MongoDB.

### Decisión
1. **Autenticación Bearer:** Configurar `RoutingApiClient` para utilizar `headers.setBearerAuth(apiKey)` (`Authorization: Bearer ...`).
2. **Alineación de DTOs con Jackson:**
   - En `DeliveryDto`, anotar `@JsonProperty("WeightKg") @JsonAlias("weightKg")` y `@JsonProperty("VolumeM3") @JsonAlias("volumeM3")`.
   - En `PlanRouteRequest`, renombrar a `warehouse` y anotar `@JsonProperty("warehouse") @JsonAlias("warehouseDto")`.
   - En `RutaDto`, cambiar `totalDistanceKm` a `Double` y adaptar el almacenamiento en `EntregaDiaria` a `double`.
3. **Inyección Criptográfica HMAC:**
   - Corregir `HMACServiceImpl` para inyectar `@Value("${route-generator.client-secret:${route-generator.api-key:dummy_secret}}")` y `@Value("${route-generator.algorithm:HmacSHA256}")`.
   - Mantener la comparación en tiempo constante con `MessageDigest.isEqual` y agregar logging SLF4J defensivo ante formato hexadecimal inválido.
4. **Resolución Polimórfica de Identificadores en Logística:**
   - Extender `CamionRepository` con `getCamionPorPatente(String patente)` para resolver tanto por `ObjectId` hex como por patente automotor.
   - Extender `EntregasRepository` con `getEntregaPorCodigo(String codigo)` para resolver entregas tanto por `_id` numérico como por código comercial (`ENT-...`).
   - En `RoutingRequestMapper`, mantener el envío de código comercial y patente con fallback a ID si no estuvieran definidos.

### Alternativas Consideradas
1. **Forzar que la API externa reciba únicamente ObjectIds y IDs numéricos:** descartada porque en un entorno real la flota se identifica por patente y las entregas por código de remito/seguimiento legible.
2. **Rechazar webhooks con firma no hex mediante excepción no controlada:** descartada; se optó por registrar una advertencia defensiva y responder HTTP `401` sin generar `500` interno.

### Consecuencias
- **Positivas:** Conformidad estricta al 100% con la especificación OpenAPI de la cátedra; eliminación de `400` y `401` en llamadas y webhooks; interoperabilidad robusta con identificadores tanto de negocio como de base de datos.
- **Negativas / Trade-offs:** `CamionRepository` y `EntregasRepository` agregan métodos de consulta por índice secundario (`patente`, `codigo`).

### Referencias
- `.agents/references/route-generator-openapi.json`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/HMACServiceImpl.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/clients/RoutingApiClient.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/dtos/delivery/DeliveryDto.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/dtos/rutas/PlanRouteRequest.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/dtos/rutas/RutaDto.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/RutasServiceImpl.java`

---

## ADR-008: Observabilidad con OpenTelemetry y stack Grafana (Prometheus, Loki, Tempo)

- **Estado:** Aceptado
- **Fecha:** 2026-11-21

### Contexto
La Entrega 6 (requerimiento 2) pide recolectar, visualizar y analizar **métricas, trazas y logs** para tener una visión integral y en tiempo real. Ningún servicio exportaba telemetría: no había Micrometer, OpenTelemetry ni agregación de logs, y una operación del Flujo 8 cruza gateway → incentivos → RabbitMQ → notificaciones → n8n sin forma de seguirla de punta a punta.

### Decisión
Seguir el pipeline de la cátedra (generar → recolectar → almacenar → consumir) con estándares abiertos:
- **Generar:** el **agente Java de OpenTelemetry** (v2.33.1, descargado con checksum en el `Dockerfile` raíz) se activa por `JAVA_TOOL_OPTIONS` desde `observabilidad/otel.env`. Cada servicio sólo declara su `OTEL_SERVICE_NAME`. Sin cambios en código Java.
  - Instrumenta HTTP (WebFlux, MVC, RestClient), JDBC, RabbitMQ (con el contexto propagado en los headers), Mongo, Redis y gRPC.
  - Exporta métricas JVM y HTTP cada 15 s, y los logs de Logback con `trace_id` y `span_id`.
- **Recolectar:** `otel-collector` (contrib 0.164.0) recibe OTLP y además hace *scrape* de RabbitMQ (`/metrics/per-object`) y de n8n.
- **Almacenar:**
  - **Prometheus** 3.15.1: métricas por OTLP; retención de 7 días.
  - **Loki** 3.6.20: logs por OTLP; `trace_id` como metadata estructurada; retención de 7 días.
  - **Tempo** 2.10.10: trazas; retención de 48 h. Genera además el *service graph* y las métricas de spans.
- **Consumir:** **Grafana** 12.4.15 con todo provisionado como código en `observabilidad/grafana/`:
  - datasources enlazados (de log a traza, de traza a logs, service map);
  - el dashboard "DonaTrack — Servicios" con las 4 señales de oro por servicio, JVM y colas de RabbitMQ.

### Alternativas Consideradas
1. **Micrometer Tracing + registry Prometheus en cada servicio:** descartada. Exigía tocar los 8 `pom.xml` y sus `application.properties`, y propagar el contexto por RabbitMQ a mano. El agente lo da sin código y no afecta checkstyle ni SpotBugs.
2. **Imagen todo en uno `grafana/otel-lgtm`:** descartada. Es menos configurable (por ejemplo, para el *scrape* de RabbitMQ) y en la defensa se ve como una caja negra.
3. **Grafana Cloud:** descartada para esta etapa. Depende de una cuenta externa y de internet en la demo. Al ser OTLP estándar, migrar es cambiar el endpoint del collector.

### Consecuencias
- **Positivas:**
  - Una operación se sigue de punta a punta por su `trace_id` en trazas, logs y exemplars.
  - Cambiar de backend no toca los servicios.
  - Las métricas salen por push, así que no hace falta abrir `/actuator/prometheus` en el gateway (ADR-003 se mantiene).
- **Negativas / Trade-offs:**
  - Son 5 contenedores más, y cada JVM tarda unos segundos más en arrancar por el agente.
  - Loki, Tempo y el collector son imágenes *distroless*, sin shell para un healthcheck; se apoyan en `restart: unless-stopped`.
  - No se capturan bodies ni headers, y las sentencias SQL van sanitizadas, para mantener datos sensibles fuera de la telemetría.

### Referencias
- `Dockerfile`, `docker-compose.yml`, `observabilidad/`
- Cátedra DDSI — *Observabilidad* (pipeline, pág. 64; checklist, pág. 72)

---

## ADR-009: Monitoreo proactivo y políticas de autorestart

- **Estado:** Aceptado
- **Fecha:** 2026-11-21

### Contexto
La Entrega 6 (requerimiento 3) pide supervisar la salud de los servicios de forma proactiva y configurar **autorestart ante fallos**. Ya había `restart: unless-stopped` y healthchecks (salvo en `frontend`), pero Docker Compose **no reinicia un contenedor `unhealthy`**: sólo reinicia si el proceso termina. Un servicio colgado (vivo pero sin responder) quedaba así indefinidamente.

### Decisión
Tres capas:
1. **Detectar:** un healthcheck en cada servicio de la aplicación, ahora también en `frontend`. Cada uno tiene `interval`, `timeout`, `retries` y `start_period` explícitos.
2. **Reaccionar:**
   - `restart: unless-stopped` cuando el proceso muere;
   - el contenedor **`autoheal`** (`willfarrell/autoheal:1.2.0`) reinicia los que tienen el label `autoheal=true` y quedan `unhealthy`. Se revisa cada 10 s.
3. **Avisar:** reglas de alerta en Grafana (`observabilidad/grafana/provisioning/alerting/reglas.json`), cada una con descripción y runbook:
   - `ServicioSinReportar`;
   - `Errores5xxAltos` (> 5 %);
   - `LatenciaP95Alta` (> 1 s);
   - `HeapJvmAlto` (> 90 %);
   - `ColaRabbitAcumulada` (> 100 mensajes).

### Alternativas Consideradas
1. **Orquestador (Docker Swarm / Kubernetes con liveness probes):** descartada para el entorno local de la defensa. Es la solución natural en un despliegue productivo; los healthchecks ya definidos se trasladan como probes.
2. **Script propio que consulte `docker inspect`:** descartada; `autoheal` resuelve exactamente eso y está probado.
3. **Canales de alerta externos (Discord, email):** pospuestos. Las alertas se ven en Grafana → Alerting y se puede sumar un *contact point* sin cambiar las reglas.

### Consecuencias
- **Positivas:**
  - Un servicio caído o colgado vuelve solo, y queda registrado en `docker events` y en la alerta.
  - Sostiene el Flujo de Resiliencia, porque los servicios accesorios se recuperan sin intervención.
- **Negativas / Trade-offs:**
  - `autoheal` monta `/var/run/docker.sock`, lo que equivale a acceso de root sobre Docker. Se acepta sólo en desarrollo y demo; en producción lo reemplazan las probes del orquestador.
  - Las alertas dependen de las métricas, así que si se cae el stack de observabilidad no hay aviso. Los reinicios de `restart` y `autoheal` siguen funcionando.

### Referencias
- `docker-compose.yml` (healthchecks, `restart`, labels `autoheal`, servicio `autoheal`)
- `observabilidad/grafana/provisioning/alerting/reglas.json`

---

## ADR-010: Optimización, Validación Síncrona e Idempotencia de la Migración Masiva CSV de Donantes

- **Estado:** Aceptado
- **Fecha:** 2026-11-22

### Contexto
Al auditar el Flujo Principal 1 (carga de un archivo CSV UTF-8 con BOM de 20.000 donantes y primer acceso), se detectaron cuatro problemas estructurales:
1. El endpoint `POST /api/donantes/csv` aceptaba (`202 Accepted`) archivos con contenido/esquema inválido y fallaba silenciosamente en `@Async`.
2. La importación no actualizaba donantes existentes y, ante emails duplicados dentro del mismo CSV, insertaba múltiples filas en `donante_pendiente` provocando `NonUniqueResultException` al consumir `usuario.registrado` y dejando usuarios huérfanos sin perfil ni credenciales.
3. Un único consumidor secuencial en `auth.crear.usuario.queue` (ejecutando BCrypt costo 10 + generación de JWT descartados) y un único consumidor en `notificaciones.nueva-notificacion.queue` (haciendo llamadas HTTP síncronas a SendGrid con API key dummy) demoraban ~27 min en autenticación y ~79 min en notificaciones para 20.000 filas, saturando colas compartidas.
4. Las contraseñas temporales generadas se imprimían en texto plano en logs exportados a Loki, y `spring.jpa.show-sql=true` saturaba stdout durante el proceso masivo.

### Decisión
1. **Validación síncrona previa (`servicio-donaciones`):** `DonantesController.importarCsv` valida síncronamente UTF-8 BOM, encabezado de 6 columnas, filas no vacías y reglas de dominio (`TipoPersona`, documento, email) devolviendo HTTP `400` antes de disparar el procesamiento asíncrono (`202 Accepted`).
2. **Deduplicación, actualización de existentes y lotes transaccionales (`servicio-donaciones`):** `importarDonantesCsv` deduplica en memoria por email normalizado y documento, y procesa en lotes de 500 registros dentro de transacciones independientes (`TransactionTemplate`):
   - Los donantes existentes por `documento` se actualizan in-place vía `saveAll` sin recrear usuario ni encolar contraseñas falsas.
   - Los nuevos hacen upsert en `donante_pendiente` (con índice en `email`) y publican `usuario.crear` al commitear cada lote.
   - `finalizarCreacionDonante` usa búsqueda segura (`findFirstByEmailOrderByIdDesc`), es idempotente (actualiza si el donante ya existía por `id`) y limpia todos los pendientes de ese email.
3. **Procesamiento concurrente e idempotente (`servicio-autenticacion`, `servicio-donaciones`, `servicio-incentivos`, `servicio-notificaciones`):**
   - `AuthService.registrarDesdeImportacion` evita generar JWTs descartados, maneja emails ya existentes emitiendo `usuario.registrado` sin sobreescribir contraseñas y utiliza un `BCryptPasswordEncoder` con costo configurable para contraseñas temporales de importación (`security.bcrypt.bulk-strength`, default `6`), manteniendo costo estándar `10` para registro y cambio de contraseña; `BCryptPasswordEncoder.matches` verifica ambos formatos de forma transparente.
   - Consumidores RabbitMQ de alta carga (`auth.crear.usuario.queue`, `sd.usuario.registrado.queue`, `incentivos.usuario.registrado.queue`, `notificaciones.nueva-notificacion.queue`) escalan con `concurrency=4-8` y `prefetch=50`.
   - `EmailSendGridSender` detecta API keys dummy/no configuradas para operar en modo simulado sin llamadas HTTP externas bloqueantes; `MediosContactoServiceImpl` evita duplicar medios de contacto existentes.
   - `TipoMisionConverter` en `servicio-incentivos` retorna instancias singleton inmutables evitando `UPDATE mision` redundantes por dirty-checking en cada alta de donante.
4. **Higiene de logs y seguridad:** se redactan contraseñas/mensajes sensibles en `toString()` y logs de `CrearUsuarioEvent`, `CrearUsuarioCommand` y `NotificacionBienvenidaEvent`, y `spring.jpa.show-sql` queda deshabilitado por defecto (`${JPA_SHOW_SQL:false}`).

### Alternativas Consideradas
1. **Reemplazar RabbitMQ por inserción directa cross-database desde `servicio-donaciones`:** descartada porque viola el límite de microservicios (propiedad de tablas de `servicio-autenticacion`, `servicio-incentivos` y `servicio-notificaciones`).
2. **Mantener BCrypt costo 10 en un solo consumidor para 20.000 filas:** descartada porque requiere ~25–30 minutos de CPU secuencial para completar el Flujo 1 en una demo en vivo.
3. **Omitir validación síncrona del contenido CSV:** descartada porque producía falsos positivos (`202 Accepted` y banner verde) ante archivos corruptos.

### Consecuencias
- **Positivas:**
  - Rechazo inmediato (`400`) con mensajes limpios en UI y API ante archivos inválidos o malformados.
  - Cumplimiento completo del Flujo 1: actualización real de donantes existentes, cero usuarios huérfanos ante duplicados y drenaje de 20.000 registros en decenas de segundos en lugar de más de una hora.
  - Eliminación de fuga de contraseñas en logs/Loki y reducción drástica de volumen de logs SQL.
- **Negativas / Trade-offs:**
  - Las contraseñas temporales de importación masiva usan un factor de costo BCrypt menor (`6`, configurable vía `BCRYPT_BULK_STRENGTH`) hasta que el donante cambie su contraseña en `/cambiar-password` (donde se vuelve a hashear con costo `10`).

### Referencias
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/implem/DonanteServiceImplem.java`
- `servicio-autenticacion/src/main/java/com/donatrack/servicioautenticacion/services/implem/AuthServiceImplem.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/service/senders/Email/EmailSendGridSender.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/converters/TipoMisionConverter.java`

---

## ADR-011: Contrato Enriquecido y Compatible de Asignación de Donaciones para Logística y Notificaciones

- **Estado:** Aceptado
- **Fecha:** 2026-11-22

### Contexto
Al completarse la asignación de una donación en `servicio-donaciones`, el ciclo de vida del sistema requiere la participación simultánea de múltiples microservicios a través de mensajería asincrónica en RabbitMQ (`donaciones.topic` con `donacion.asignada` y `eventos` con `donacion.asignacion`):
1. `servicio-logistica` debe registrar de forma automática e idempotente la entidad `Entrega` en MongoDB (`ServicioLogisticaDB`), incluyendo destino, georreferenciación (lat/lng), peso en kg, volumen en m³, desglose de bienes (`bienes`) y un código comercial unívoco de entrega (`codigo`, ej. `ENT-004`).
2. Originalmente, el evento `DonacionAsignadaEvent` únicamente transmitía `donacionId`, `donanteId` y `entidadBeneficiariaId`, omitiendo las propiedades operativas requeridas por logística y forzando valores nulos o incompletos al planificar rutas.
3. Al enriquecer el payload emitido en `donaciones.topic`, debe garantizarse la compatibilidad regresiva con los consumidores existentes, en particular `servicio-notificaciones` (que escucha o puede vincularse a la asignación esperando campos como `idUsuario`, `entidad`, `entidadUsuarioId`, `donacionId` y `descripcionDonacion`) y `servicio-incentivos` (que actualiza misiones y métricas).
4. En `servicio-logistica`, `BienDto` carecía de constructor deserializable por Jackson (`@JsonCreator`), provocando fallos `InvalidDefinitionException` al procesar listas de bienes serializadas desde RabbitMQ.

### Decisión
1. **Enriquecimiento del Contrato de Dominio en `servicio-donaciones`:**
   - Extender `DonacionAsignadaEvent` con `destino`, `latitud`, `longitud`, `pesoKg`, `volumenM3`, `codigo` y `bienes` (`BienAsignadoPayload`).
   - Exponer getters de compatibilidad `getIdUsuario()` (delegando en `donanteId`) y `getEntidad()` (delegando en `entidadNombre`) para que la serialización JSON provea tanto la nomenclatura operativa de logística (`donanteId`, `entidadNombre`) como la histórica esperada por notificaciones (`idUsuario`, `entidad`).
   - En `AsignarStrategy`, generar automáticamente un código de seguimiento unívoco `ENT-<id>` (`String.format("ENT-%03d", donacion.getId())`) y calcular peso/volumen a partir de los bienes de la donación.
   - En `RabbitMQEventPublisher`, mantener la emisión enriquecida en `donaciones.topic` (`donacion.asignada`) y en `eventos` (`donacion.asignacion`) asegurando que ambos exchanges transporten la totalidad de atributos.
2. **Compatibilidad Polimórfica en `servicio-notificaciones`:**
   - Anotar `NotificacionAsignacionRequest` con `@JsonAlias({"donanteId", "idDonante"})` en `idUsuario` y `@JsonAlias({"entidadNombre", "nombreEntidad"})` en `entidad`.
   - Mantener `@JsonIgnoreProperties(ignoreUnknown = true)` para absorber sin fricción cualquier atributo logístico adicional.
3. **Consumidor Robusto e Idempotente en `servicio-logistica`:**
   - Dotar a `BienDto` de constructor `@JsonCreator` con `@JsonProperty` en sus atributos para deserialización limpia desde RabbitMQ.
   - Enriquecer `DonacionAsignadaRequest` con `codigo`, `descripcionDonacion`, `entidadNombre` y aliases correspondientes (`@JsonAlias({"idUsuario", "idDonante"})`, `@JsonAlias({"deliveryCode", "codigoEntrega"})`, etc.).
   - En `EntregasServiceImplem.crearEntregaConDonacion`:
     - Respetar idempotencia: si la entrega ya existe en el repositorio MongoDB, registrar aviso y omitir re-inserción.
     - Asignar `codigo` recibido o generar `ENT-<id>` como fallback.
     - Si la lista de bienes viene vacía, construir un `Bien` por defecto a partir de la descripción de la donación.
     - Garantizar valores mínimos de peso (`1.0 kg`) y volumen (`0.1 m³`) para el cálculo de rutas.
   - En `DonacionesRabbitMQConfig`, declarar `ASIGNACION_QUEUE` como durable (`QueueBuilder.durable(...)`) y parametrizar exchange con default `donaciones.topic`.

### Alternativas Consideradas
1. **Llamadas sincrónicas HTTP desde Logística a Donaciones para pedir los datos faltantes:** descartada por violar la resiliencia y aumentar la latencia/acoplamiento temporal.
2. **Crear un exchange exclusivo nuevo solo para logística:** descartada para respetar la topología oficial de `donaciones.topic` y evitar colisiones de exchanges en RabbitMQ.
3. **Cambiar los nombres de campos en `servicio-notificaciones` rompiendo APIs existentes:** descartada; el uso de `@JsonAlias` y getters duales preserva 100% la compatibilidad sin alterar el código de clientes externos.

### Consecuencias
- **Positivas:** Creación automática y completa de `Entrega` en MongoDB al momento de la asignación; cero llamadas HTTP adicionales entre microservicios; compatibilidad total y transparente con `servicio-notificaciones` y `servicio-incentivos`; eliminación de errores de deserialización Jackson en `BienDto`.
- **Negativas / Trade-offs:** El payload JSON de `donacion.asignada` incluye campos redundantes (`donanteId` e `idUsuario`, `entidadNombre` y `entidad`) para garantizar compatibilidad retroactiva.

### Referencias
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/events/DonacionAsignadaEvent.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/strategies/AsignarStrategy.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/events/publishers/RabbitMQEventPublisher.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/dto/notificaciones/NotificacionAsignacionRequest.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/config/DonacionesRabbitMQConfig.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/dtos/donaciones/DonacionAsignadaRequest.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/dtos/bienes/BienDto.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/EntregasServiceImplem.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/listeners/DonacionAsignadaListener.java`

---

## ADR-012: Disparador a Demanda de Planificación de Rutas Asincrónico y Exposición en Gestión de Logística

- **Estado:** Aceptado
- **Fecha:** 2026-11-22

### Contexto
La optimización y asignación de rutas mediante el motor matemático externo (`POST /api/v1/plan-route`) únicamente se ejecutaba a través del cron programado nocturno (`@Scheduled(cron = "0 0 3 * * *")` en `BatchScheduler`), impidiendo a los administradores calcular rutas durante el día ante nuevas donaciones asignadas en depósito o para pruebas operativas (Bug 4). Asimismo:
1. `AsignacionRutasJob` retornaba `null` si no había entregas pendientes o camiones disponibles, lo cual provocaba potenciales `NullPointerException` en el logger de finalización de job.
2. La variable `procesados` se mantenía fija en 0, no reflejando la cantidad de entregas sometidas a planificación.
3. No se disponía de un endpoint REST ni de controles en el Frontend para invocar la planificación a demanda.

### Decisión
1. **Endpoint Asincrónico en Backend (`servicio-logistica`):**
   - Exponer `POST /api/entregas/planificaciones` en `EntregasController`, protegido con `@SoloAdmin`.
   - Responder inmediatamente con **HTTP 202 Accepted** y payload `PlanificacionAceptadaDto("Solicitud de planificación de rutas aceptada para procesamiento asíncrono", "ACEPTADA")`.
   - Desacoplar la ejecución del job en un hilo asíncrono en segundo plano (`CompletableFuture.runAsync(...)`) en `EntregasServiceImplem.planificarRutasAsync()`, evitando bloquear el hilo HTTP de la solicitud y previniendo timeouts en clientes y gateways.
   - En `AsignacionRutasJob`: registrar correctamente `procesados = entregasPendientes.size()`, proteger `BatchScheduler` ante retornos nulos (`if (resultado != null)`), y preservar el control atómico de concurrencia (`ejecutando.compareAndSet(false, true)`).
2. **Enrutamiento Perimetral en `api-gateway`:**
   - La ruta `/api/entregas/**` ya se encuentra enrutada hacia `lb://servicio-logistica` con filtro de validación JWT perimetral.
   - Petición sin JWT o token inválido $\rightarrow$ **HTTP 401 Unauthorized**.
   - Petición con usuario autenticado pero rol distinto de `ADMIN` (ej. `CHOFER`, `DONANTE`) $\rightarrow$ **HTTP 403 Forbidden** (aplicado por `AdminAuthorizationInterceptor`).
3. **Integración en `frontend`:**
   - Incorporar `planificarRutas()` en `CamionesService` y `CamionesServiceImplem` ejecutando `restClientLogistica.post().uri("/api/entregas/planificaciones").retrieve().toBodilessEntity()`. Al esperar 202 Accepted, no se asume un DTO sincrónico de resultado final.
   - En `CamionController`: exponer `POST /camiones/planificaciones` (y alias `/admin/camiones/planificaciones`) restringido con `SeguridadUtil.esAdmin(session)` (redirect a `/forbidden` si no es admin). Ante 202 Accepted, redirigir a `/camiones` con flash attribute `mensajeExito` informando que la solicitud fue aceptada y se procesa en segundo plano.
   - En `camiones/camiones.html`: agregar el botón `"Ejecutar Asignación de Rutas"` con componente de formulario y clases Tailwind idénticas al botón de asignación de donaciones en depósito (`/disponibles`), junto a los bloques de alerta para `${mensajeExito}` y `${mensajeError}`.

### Alternativas Consideradas
1. **Ejecución sincrónica bloqueante en el endpoint:** descartada porque el motor matemático externo procesa de forma asíncrona y responde vía webhook (`POST /api/webhook/rutas`), lo que provocaría timeouts HTTP en el Gateway o en el navegador.
2. **Ubicar el botón en `/chofer/rutas`:** descartada para no mezclar la operativa de transporte del chofer con las facultades administrativas de planificación.

### Consecuencias
- **Positivas:** Disparo de planificación de rutas a demanda con respuesta inmediata (202 Accepted); experiencia de usuario fluida con mensajes de feedback consistentes en la UI; protección contra ejecuciones concurrentes y control RBAC estricto (401/403).
- **Negativas / Trade-offs:** Al ser una operación asíncrona, el usuario en la pantalla de camiones no ve inmediatamente las paradas calculadas, sino que debe esperar a que el webhook externo complete la generación de rutas.

### Referencias
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/controllers/EntregasController.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/EntregasService.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/EntregasServiceImplem.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/batch/AsignacionRutasJob.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/batch/BatchScheduler.java`
- `frontend/src/main/java/com/donatrack/frontend/controllers/CamionController.java`
- `frontend/src/main/java/com/donatrack/frontend/services/CamionesService.java`
- `frontend/src/main/java/com/donatrack/frontend/services/implems/CamionesServiceImplem.java`
- `frontend/src/main/resources/templates/camiones/camiones.html`

---

## ADR-013: Unificación de Propiedades y Credenciales del Generador de Rutas Externo

- **Estado:** Aceptado
- **Fecha:** 2026-11-23

### Contexto
En `servicio-logistica` convivían dos propiedades de configuración distintas para referenciar la clave de API (Bearer token) requerida por el generador de rutas externo (`Route Generator API`):
1. `routing.api.key=no-tengo-ahora` en `application.properties`, inyectada en `RoutingApiClient.java` vía `@Value("${routing.api.key}")`.
2. `route-generator.api-key=${ROUTE_GENERATOR_API_KEY:dummy_key}` en `application.properties`, utilizada en `HMACServiceImpl.java` como fallback ante la ausencia de `route-generator.client-secret`.

Esta duplicidad generaba inconsistencia en el nombramiento de propiedades, impedía la parametrización homogénea mediante variables de entorno en despliegues e inducía a confusión sobre qué credencial gobernaba la autenticación saliente frente al motor matemático.

### Decisión
1. **Unificación en `route-generator.api-key` para llamadas salientes:**
   - Estandarizar la propiedad de API key bajo el prefijo común `route-generator.*`, vinculada a la variable de entorno `ROUTE_GENERATOR_API_KEY` con valor por defecto para desarrollo (`${ROUTE_GENERATOR_API_KEY:dummy_key}`).
   - Eliminar la propiedad redundante `routing.api.key=no-tengo-ahora` de `application.properties`.
   - Actualizar el constructor de `RoutingApiClient` para inyectar `@Value("${route-generator.api-key}") String apiKey`.
2. **Separación Estricta de Responsabilidades en `HMACServiceImpl`:**
   - Eliminar el fallback hacia `route-generator.api-key` en `HMACServiceImpl`.
   - Inyectar estrictamente `@Value("${route-generator.client-secret:dummy_secret}") String secret`, de modo que la validación de la firma HMAC de los webhooks entrantes dependa exclusivamente del secreto simétrico `route-generator.client-secret` (`ROUTE_GENERATOR_CLIENT_SECRET`).

### Alternativas Consideradas
1. **Estandarizar sobre `routing.api.key`:** descartada porque no seguía la convención de prefijo del resto de las propiedades del integrador (`route-generator.client-secret`, `route-generator.algorithm`) y carecía de variable de entorno configurada.
2. **Mantener un fallback de `api-key` para la firma HMAC:** descartada porque `apiKey` (Bearer token) y `clientSecret` (secreto criptográfico HMAC) son credenciales con propósitos y ciclos de vida completamente disjuntos en la especificación OpenAPI de la cátedra; mezclar ambas genera acoplamiento espurio y oculta errores de configuración.

### Consecuencias
- **Positivas:** Cero propiedades redundantes; estricta separación de responsabilidades criptográficas y de autenticación; configuración limpia y uniforme alineada a las variables de entorno `ROUTE_GENERATOR_API_KEY` y `ROUTE_GENERATOR_CLIENT_SECRET`.
- **Negativas / Trade-offs:** Cualquier entorno o script externo que dependiera del nombre de propiedad obsoleto `routing.api.key` debe migrar a `route-generator.api-key`.

### Referencias
- `servicio-logistica/src/main/resources/application.properties`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/clients/RoutingApiClient.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/HMACServiceImpl.java`

---

## ADR-014: Patrón Transactional Outbox para Despacho Resiliente y Asíncrono en `servicio-notificaciones`

- **Estado:** Aceptado
- **Fecha:** 2026-11-23

### Contexto
En `servicio-notificaciones`, el componente `Notificador` guardaba la entidad `Notificacion` en MySQL y, dentro de la misma transacción síncrona `@Transactional`, invocaba las llamadas HTTP salientes a las APIs de terceros (SendGrid para correo y Twilio para SMS/WhatsApp). Esta práctica presentaba serios problemas arquitectónicos:
1. **Problema de Dual-Write e Inconsistencia:** Si la llamada al proveedor externo triunfaba pero la transacción de base de datos hacía rollback, el usuario recibía un mensaje no registrado. A la inversa, si el proveedor externo fallaba por cortes transitorios de red o timeouts, la notificación encolada en base de datos no contaba con mecanismo de reintento sistemático.
2. **Retención de Conexiones de Base de Datos:** Las llamadas HTTP externas bloqueantes (con latencias de cientos de milisegundos a varios segundos) retenían conexiones del pool HikariCP de MySQL, degradando el rendimiento y la concurrencia del servicio.
3. **Acoplamiento de Disponibilidad:** La degradación o indisponibilidad de proveedores externos podía propagar latencias excesivas hacia los consumidores de RabbitMQ (`DonacionListener`, `IncentivoListener`).

### Decisión
1. **Persistencia Atómica Local y Modelo Outbox (`outbox_notificacion`):**
   - Convertir `Notificador` a interfaz e implementar `NotificadorImpl`.
   - Al registrar una notificación dirigida a un usuario con medio de contacto externo, en una única transacción atómica local (< 5 ms) se persiste la entidad `Notificacion` (para consulta in-app/panel web) y un registro en la tabla `outbox_notificacion` con estado `PENDIENTE`.
2. **Dispatcher Worker con Polling Concurrente (`OutboxNotificacionDispatcher`):**
   - Implementar un proceso periódico `@Scheduled(fixedDelay = 3000)` que consume lotes de mensajes pendientes mediante la consulta nativa `SELECT * FROM outbox_notificacion WHERE estado = 'PENDIENTE' AND proximo_intento <= :ahora ORDER BY fecha_creacion ASC LIMIT :limite FOR UPDATE SKIP LOCKED`.
   - La directiva `SKIP LOCKED` de MySQL 8 garantiza que múltiples instancias réplica de `servicio-notificaciones` puedan competir por la tabla sin interbloqueos ni colisiones de procesamiento.
3. **Resiliencia y Reintentos con Backoff Exponencial:**
   - Si el despacho al proveedor externo es exitoso, el registro pasa a estado `ENVIADO` registrando `fechaActualizacion`.
   - Ante errores de red o excepciones del proveedor, se incrementa el contador de `intentos` y se calcula un retroceso exponencial ($30s \times 2^{\text{intentos}-1}$ segundos, hasta un tope de espera).
   - Al alcanzar el umbral de `maxIntentos = 5`, el registro pasa a estado `FALLIDO` (Dead Letter Queue de base de datos) para inspección técnica sin bloquear el despacho de mensajes subsiguientes.
4. **Política de Purga:**
   - Un cron programado (`@Scheduled(cron = "0 0 3 * * *")`) depura periódicamente registros en estado `ENVIADO` con más de 7 días de antigüedad para mantener la tabla en volumen óptimo.

### Alternativas Consideradas
1. **Mantener llamadas HTTP síncronas dentro de `@Transactional`:** descartada por el riesgo de agotamiento del pool HikariCP y falta de política de reintento ante caídas temporales de SendGrid o Twilio.
2. **Híbrido Push/Pull (Spring ApplicationEvents + Fallback Poller):** descartada para evitar complejidad innecesaria de concurrencia y posibles condiciones de carrera entre hilos de ingestión y de despacho.
3. **Change Data Capture (CDC con Debezium):** descartada por ser desproporcionada en infraestructura respecto a los requerimientos actuales del TP (requiere Kafka/Debezium Connect).

### Consecuencias
- **Positivas:**
  - Desacoplamiento total entre la transacción de base de datos y la disponibilidad de proveedores externos.
  - Latencia de ingestión sub-5ms en los listeners de RabbitMQ.
  - Garantía de entrega confiable (*At-Least-Once Delivery*) y auto-recuperación ante caídas transitorias de red o cuotas de terceros.
  - Escalabilidad horizontal limpia mediante `FOR UPDATE SKIP LOCKED`.
- **Negativas / Trade-offs:**
  - Se introduce una latencia mínima de despacho equivalente al intervalo de sondeo (1 a 3 segundos) antes de emitir la petición a SendGrid/Twilio.

### Referencias
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/domain/OutboxNotificacion.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/repositories/OutboxNotificacionRepository.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/service/notificadores/Notificador.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/service/notificadores/NotificadorImpl.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/service/outbox/OutboxNotificacionDispatcher.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/ServicioNotificacionesApplication.java`

---

## ADR-015: Idempotencia en Máquina de Estados y Resiliencia en Listeners de Eventos de Logística

- **Estado:** Aceptado
- **Fecha:** 2026-11-23

### Contexto
En arquitecturas guiadas por eventos con RabbitMQ (`donaciones.topic`), rige la semántica de entrega *At-Least-Once*, lo que implica que eventos idénticos pueden entregarse en más de una oportunidad por redelivery, reconexiones o reintentos de los emisores (como la replanificación de rutas en `servicio-logistica`).

Al procesar `donacion.planificada` en `servicio-donaciones`, el listener invocaba `ComandoTransicion.PREPARAR`. Si la donación ya se encontraba en el estado destino `LISTA_PARA_ENTREGAR` (como ocurre en donaciones pre-cargadas en seeds o ante eventos duplicados), `EstadoDonacion.pasarEstado(...)` arrojaba `InvalidTransitionException: Cannot transit from LISTA_PARA_ENTREGAR to LISTA_PARA_ENTREGAR`. Al no estar controlada la excepción en `RabbitMQEventListener`, Spring AMQP consideraba el fallo como irrecuperable y colapsaba el listener.

Asimismo, al recibir `donacion.asignada` en `servicio-logistica`, la coexistencia de claves canónicas y redundantes en el JSON provocaba colisiones con `@JsonAlias` en el record inmutable `DonacionAsignadaRequest`, fallando con `InvalidDefinitionException: No fallback setter/field defined for creator property`.

### Decisión
1. **Idempotencia en Estrategias de Transición (`servicio-donaciones`):**
   - Modificar `PrepararStrategy`, `DespacharStrategy` y `EntregarStrategy` para verificar si la donación ya se encuentra en el estado deseado (`LISTA_PARA_ENTREGAR`, `EN_TRASLADO` o `ENTREGADA`). Si es así, retornar de inmediato (no-op) sin disparar excepciones ni re-emitir eventos secundarios.
2. **Defensa en Profundidad en `RabbitMQEventListener` (`servicio-donaciones`):**
   - Envolver el consumo de eventos en `onDonacionPlanificada`, `onDonacionEnTraslado`, `onDonacionEntregada`, `onDonacionFallida` y `onDonacionDevuelta` en bloques `try / catch (InvalidTransitionException e)` registrando una advertencia en log (`log.warn(...)`) en lugar de rechazar el mensaje o colapsar el contenedor de Spring AMQP.
3. **Limpieza de Alias Conflictivos en Records (`servicio-logistica`):**
   - Remover los alias `"idUsuario"` y `"entidad"` en `DonacionAsignadaRequest`, confiando en los campos canónicos `donanteId` y `entidadNombre` e ignorando atributos redundantes con `@JsonIgnoreProperties(ignoreUnknown = true)`.

### Alternativas Consideradas
1. **Permitir transiciones autorreferenciales en `EstadosDonacion`:** descartada para no debilitar las invariantes formales de la máquina de estados frente a operaciones REST explícitas.
2. **Filtrar duplicados exclusivamente en el emisor de Logística:** descartada porque no protege contra reentregas de RabbitMQ, fallos transitorios de red o donaciones preexistentes en la base de datos.

### Consecuencias
- **Positivas:** Consumo de eventos completamente tolerante a fallos, duplicados y reentregas; eliminación de excepciones no controladas en los contenedores RabbitMQ; cumplimiento de los estándares de resiliencia del monorepo.
- **Negativas / Trade-offs:** Ninguna relevante; las operaciones idempotentes preservan el estado consistente de las entidades.

### Referencias
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/strategies/PrepararStrategy.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/strategies/DespacharStrategy.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/strategies/EntregarStrategy.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/events/listeners/RabbitMQEventListener.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/dtos/donaciones/DonacionAsignadaRequest.java`

---

## ADR-016: Patrón Transactional Inbox para Ingesta Resiliente y Desacoplada de Rutas en `servicio-logistica`

- **Estado:** Aceptado
- **Fecha:** 2026-11-23

### Contexto
En `servicio-logistica`, la recepción de rutas planificadas vía webhook (`POST /api/webhook/rutas`) invocaba de forma inmediata métodos asíncronos en memoria (`@Async` en `RutasServiceImpl`). Esta práctica presentaba serios problemas arquitectónicos:
1. **Riesgo de Pérdida de Datos Irrecuperable:** Si el servicio se reiniciaba, colapsaba el pool de hilos o sufría un microcorte con MongoDB o RabbitMQ inmediatamente después de responder HTTP 200 OK, el payload del generador externo se perdía de manera permanente (el proveedor externo no reenvía al haber recibido éxito HTTP).
2. **Falta de Idempotencia y Deduplicación:** Ante reintentos de red del proveedor (*at-least-once delivery*), los mismos lotes de rutas eran reprocesados pudiendo generar duplicaciones de entidades o eventos repetidos en RabbitMQ.
3. **Ausencia de Reintentos Sistemáticos y Dead Letter:** Ante excepciones temporales en la resolución de camiones o guardado de `EntregaDiaria`, el hilo `@Async` moría sin política de reintento con backoff exponencial ni clasificación de fallos.

### Decisión
1. **Ingesta Inmediata y Persistencia Atómica en Inbox (`inbox_rutas`):**
   - Al recibir el webhook, se valida la firma criptográfica HMAC-SHA256 (`X-Signature` vs `ROUTE_GENERATOR_CLIENT_SECRET`) y la estructura básica del payload (rechazando con 401 y 400 respectivamente).
   - Se persiste el payload JSON crudo intacto en la colección MongoDB `inbox_rutas` (entidad Morphia `RutaInbox`) con estado `PENDIENTE`, `intentos = 0`, `maxIntentos = 5`, `requestId`, `eventType`, `payload` y timestamps.
   - Si ya existe un registro con el mismo `requestId`, se detecta la idempotencia y se responde de inmediato HTTP 200 OK sin duplicar datos ni arrojar error.
   - El endpoint responde HTTP 200 OK al proveedor externo en menos de 15 ms.
2. **Worker Desacoplado con Polling y Bloqueo Atómico (`RutaInboxWorker`):**
   - Implementar un proceso periódico programado (`@Scheduled(fixedDelayString = "${inbox.rutas.fixed-delay:3000}")`) que sondea lotes de mensajes pendientes (`estado == PENDIENTE && proximoIntento <= ahora`) ordenados por fecha de recepción.
   - Bloqueo atómico multinstancia garantizado mediante la operación `findOneAndUpdate` (`modify` con `ReturnDocument.AFTER`) en MongoDB cambiando el estado a `PROCESANDO`.
   - Deserialización sincrónica del payload e invocación de `rutasService.gestionarRutasExitosas` o `gestionarRutasErroneas`.
   - Al finalizar exitosamente, el registro pasa a estado `PROCESADO` registrando `fechaProcesamiento`.
3. **Resiliencia, Reintentos con Backoff Exponencial y Dead Letter Inbox:**
   - Fallos de JSON corrupto (`JsonProcessingException`) marcan el registro de inmediato como `FALLIDO` (Dead Letter Inbox) ya que no son recuperables.
   - Excepciones operacionales (`RuntimeException`, fallos temporales de conexión o base de datos) incrementan el contador de `intentos` y calculan un retroceso exponencial ($30s \times 2^{\text{intentos}-1}$ segundos, hasta un tope de 15 minutos), programando `proximoIntento` y devolviendo el estado a `PENDIENTE`.
   - Al alcanzar `maxIntentos = 5`, el registro pasa a estado `FALLIDO` para inspección técnica sin bloquear el despacho de mensajes subsiguientes.
4. **Política de Purga:**
   - Un cron programado (`@Scheduled(cron = "${inbox.rutas.purge-cron:0 0 3 * * *}")`) depura periódicamente registros en estado `PROCESADO` con más de 7 días de antigüedad.

### Alternativas Consideradas
1. **Mantener procesamiento en memoria `@Async`:** descartada por el riesgo crítico de pérdida de datos y falta de resiliencia ante caídas del pod.
2. **Transactional Inbox Relacional (MySQL / JPA):** descartada porque `servicio-logistica` persiste exclusivamente en MongoDB con Morphia ODM; forzar un datasource MySQL viola la persistencia políglota y los estándares del monorepo.
3. **Disparo Reactivo Híbrido por Evento RabbitMQ Interno:** descartada para evitar complejidad innecesaria de sincronización y posibles condiciones de carrera entre hilos de ingestión y de despacho, manteniendo consistencia con el patrón adoptado en ADR-014.

### Consecuencias
- **Positivas:**
  - Garantía de tolerancia a fallos (*At-Least-Once Delivery* y procesamiento durable).
  - Tiempo de respuesta HTTP del webhook ultra-bajo (< 15 ms).
  - Idempotencia nativa frente a llamadas duplicadas.
  - Concurrencia segura entre réplicas mediante operaciones atómicas de MongoDB (`modify` / `findOneAndUpdate`).
- **Negativas / Trade-offs:**
  - Introduce una latencia de desacoplamiento de 1 a 3 segundos (el intervalo de sondeo del worker).

### Referencias
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/domain/inbox/RutaInbox.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/domain/inbox/EstadoInbox.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/repositories/RutaInboxRepository.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/repositories/implem/RutaInboxRepositoryImplem.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/RutaInboxService.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/RutaInboxServiceImpl.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/workers/RutaInboxWorker.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/controllers/RutasController.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/RutasServiceImpl.java`
- `seeds/seed-mongo.js`

---

## ADR-017: Preservación de Sesión Administrativa en Registro Asistido y Selección Visual en Directorio de Donantes

- **Estado:** Aceptado
- **Fecha:** 2026-11-23

### Contexto
En `frontend`, el flujo de creación de cuentas (`/registro` -> `/registro/perfil/*`) guardaba la instancia de `SesionUsuario` del nuevo usuario directamente en el atributo de sesión `AuthController.ATRIBUTO_SESION` (`"sesion"`).
Cuando un usuario con rol `ADMIN` ingresaba a "Registrar Usuario" para registrar a un donante (`PERSONA_DONANTE` o `DONANTE_JURIDICO`), su sesión administrativa original era sobrescrita en memoria HTTP. Esto provocaba que:
1. El administrador fuera degradado y deslogueado silenciosamente, quedando autenticado como el nuevo donante creado.
2. Al intentar acceder o ser redirigido a rutas restringidas a administradores (como el directorio de donantes `/donantes`), el interceptor `AdminAuthorizationInterceptor` o los chequeos de rol arrojaban `403 Forbidden` (`redirect:/forbidden`).
3. El administrador perdía visibilidad del donante recién registrado, debiendo desloguearse y volver a iniciar sesión como admin para buscar manualmente al nuevo usuario.

### Decisión
1. **Preservación de Sesión Administrativa en Dos Capas (`AuthController`):**
   - En `POST /registro`, si `SeguridadUtil.esAdmin(session)` es verdadero, la sesión activa del administrador (`ATRIBUTO_SESION`) se conserva intacta y se respalda en `ATRIBUTO_SESION_ADMIN` (`"sesionAdminOriginal"`), mientras que las credenciales temporales del nuevo usuario se almacenan en `ATRIBUTO_SESION_NUEVO_USUARIO` (`"sesionNuevoUsuario"`).
   - En `POST /registro/perfil/*`, las llamadas a microservicios para completar perfiles (`donacionesService.registrarPersonaDonante`, `registrarDonanteJuridico`, `registrarEntidadBeneficiaria`) utilizan el token JWT del nuevo usuario resuelto vía `sesionParaCompletarPerfil(session)`.
   - Al finalizar el registro (`finalizarRegistro`), si `sesionAdmin` está presente, se restaura atómicamente en `ATRIBUTO_SESION`, se limpian los atributos temporales y se redirige al administrador a la pantalla correspondiente.
2. **Redirección Contextual y Detección de Donante Seleccionado (`DonanteController`):**
   - Para donantes (`PERSONA_DONANTE` y `DONANTE_JURIDICO`), se redirige a `/donantes?seleccionadoId={id}` acompañando un flash attribute `mensajeExito`.
   - En `DonanteController.obtenerVistaDonantes`, se resuelve `idSeleccionado` (desde `@RequestParam` o flash attribute en el modelo).
   - Si `idSeleccionado` está presente en la página actual de donantes, se reordena al inicio de la lista (índice 0). Si no está en la página actual (por paginación), se consulta `donanteService.obtenerDonantePorId(idSeleccionado)` y se antepone al inicio de la grilla en memoria de la respuesta HTTP, garantizando su visualización inmediata sin alterar la persistencia subyacente.
3. **Indicador Visual y Foco Accesible (`tarjeta-donante.html` y `donantes.html`):**
   - La tarjeta que coincide con `seleccionadoId` se renderiza con un anillo destacado de alta visibilidad (`ring-4 ring-primary ring-offset-2 border-primary shadow-lg`), badge superior distintivo (*"Seleccionado / Recién registrado"* con icono SVG) y atributo semántico `id="donante-card-{id}"`.
   - Se inyecta un script progresivo en `donantes.html` que ejecuta `scrollIntoView({ behavior: 'smooth', block: 'center' })` para enfocar suavemente al donante en el viewport del navegador.

### Alternativas Consideradas
1. **Reemplazar la sesión del admin y forzar reautenticación:** descartada por degradar severamente la experiencia de usuario del operador administrativo.
2. **Redirigir a `/donantes` aplicando filtro de búsqueda por nombre (`q=...`):** descartada porque oculta al resto de los donantes del directorio e impide ver la grilla completa con el nuevo elemento seleccionado.
3. **Modificar el ordenamiento predeterminado en `servicio-donaciones` a `ID DESC`:** descartada porque alteraría el ordenamiento histórico del directorio para todas las consultas del sistema.

### Consecuencias
- **Positivas:**
  - El administrador permanece autenticado con su rol y privilegios intactos durante y después del registro.
  - El donante recién creado es visible y reconocible de forma inmediata en la pantalla `/donantes`.
  - Experiencia accesible con foco suave y cero inconsistencias de seguridad (evita 403 Forbidden).
- **Negativas / Trade-offs:**
  - Cuando el donante seleccionado no pertenecía a la página 1, la primera página renderiza temporalmente 7 tarjetas en lugar de 6 para esa petición puntual.

### Referencias
- `frontend/src/main/java/com/donatrack/frontend/controllers/AuthController.java`
- `frontend/src/main/java/com/donatrack/frontend/controllers/DonanteController.java`
- `frontend/src/main/resources/templates/donantes/donantes.html`
- `frontend/src/main/resources/templates/donantes/fragments/tarjeta-donante.html`
- `frontend/src/test/java/com/donatrack/frontend/controllers/AuthControllerTest.java`
- `frontend/src/test/java/com/donatrack/frontend/controllers/DonanteControllerTest.java`



---

## ADR-018: Distribución de Fotos de Comprobante vía URL Relativa en Logística y Enriquecimiento Idempotente del Evento `donacion.entregada`

- **Estado:** Aceptado
- **Fecha:** 2026-11-23

### Contexto
Durante la auditoría end-to-end del Flujo Principal 6 se detectaron tres rupturas en el cierre de entrega:
1. `frontend` codificaba las fotos de confirmación como Base64 crudo sin prefijo `data:<mime>;base64,` y `servicio-logistica` (`PublicadorService.publicarDonacionEntregada`) publicaba `donacion.entregada` únicamente con `donacionId`, omitiendo `fotos`, `donanteId`, `entidadBeneficiariaId`, `cantidadItems` y `fecha`.
2. Como consecuencia, `servicio-donaciones` no recibía las fotos (`donacion_segmentada_fotos` tenía columna `VARCHAR(255)` sin soporte para data URIs extensos) y `servicio-incentivos` registraba errores (`Donacion no encontrada`) ante donaciones precargadas o eventos sin `donanteId`.
3. Además, `/donaciones/mapa` reutilizaba el filtro del mes calendario anterior (`entregadas()`), ocultando las donaciones confirmadas en el mes en curso.

### Decisión
1. **Almacenamiento único de imágenes en `servicio-logistica` y exposición por URL relativa:**
   - `frontend` envía cada imagen con prefijo Data URI (`data:image/...;base64,...`) al confirmar la recepción.
   - `servicio-logistica` persiste la imagen en MongoDB (`entregas.fotos`) y expone `GET /api/entregas/{id}/fotos/{index}` devolviendo el binario decodificado con `Content-Type` real y `Cache-Control: public, max-age=86400`.
   - `PoliticaRutasPublicas` en `api-gateway` y `JwtAuthenticationFilter` en `servicio-logistica` eximen estrictamente `GET /api/entregas/{id}/fotos/{index}`, manteniendo `POST /api/entregas/{id}/fotos` y `GET /api/entregas/{id}/fotos` protegidos por JWT.
   - `frontend` expone un proxy passthrough homónimo (`EntregasFotosProxyController`) en `GET /api/entregas/{id}/fotos/{index}` (exento de `RegistroPendienteInterceptor` y de envío de JWT en `RestClientConfig`) para que el navegador resuelva rutas relativas `/api/entregas/{id}/fotos/{idx}` tanto desde `:8085` como vía Gateway `:8086`.
2. **Enriquecimiento del evento `donacion.entregada` e idempotencia en `servicio-incentivos`:**
   - `PublicadorService.publicarDonacionEntregada` emite `donacionId`, `donanteId`, `entidadBeneficiariaId`, `cantidadItems`, `fecha` (ISO-8601 string) y `fotos` como lista de URLs relativas (`/api/entregas/{id}/fotos/{index}`), compatibles con `VARCHAR(255)` en `donacion_segmentada_fotos`.
   - `DonacionEntregadaRequest` en `servicio-incentivos` ignora propiedades desconocidas (`@JsonIgnoreProperties(ignoreUnknown = true)`), `RabbitMQConfig` registra módulos Jackson (`findAndAddModules()`) y `DonacionServiceImplem.procesarDonacionEntregada` realiza *upsert* idempotente de la donación cuando `donanteId` existe pero la donación aún no estaba registrada localmente.
3. **Mapa público de entregas sin filtro mensual:**
   - `DonacionesServiceImplem.marcadores()` consulta `estado=ENTREGADA` sin restringir `anio`/`mes` para reflejar inmediatamente las entregas del día, preservando intacta la lógica de la landing pública (`/` y `/home`).

### Alternativas Consideradas
1. **Propagar Data URIs Base64 completos por RabbitMQ y cambiar `foto_url` a `LONGTEXT` en MySQL:** descartada por sobrecargar mensajes AMQP y filas SQL en `servicio-donaciones`.
2. **Persistir URLs absolutas del API Gateway (`http://localhost:8086/...`) en MySQL:** descartada porque acopla los registros persistidos a un host/puerto concreto del entorno local.

### Consecuencias
- **Positivas:** Payloads RabbitMQ y tabla `donacion_segmentada_fotos` livianos (`VARCHAR(255)` preservado); portabilidad de URLs entre navegador (`:8085`) y Gateway (`:8086`); cero errores en `servicio-incentivos` al confirmar entregas de seeds o en vuelo.
- **Negativas / Trade-offs:** La visualización de fotos de comprobante depende de la disponibilidad de `servicio-logistica` (mitigado con `503` controlado en proxy y `onerror` en `<img>`).

### Referencias
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/controllers/EntregasController.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/EntregasServiceImplem.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/PublicadorService.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/security/JwtAuthenticationFilter.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/security/PoliticaRutasPublicas.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/services/implem/DonacionServiceImplem.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/dto/DonacionEntregadaRequest.java`
- `frontend/src/main/java/com/donatrack/frontend/controllers/EntregasFotosProxyController.java`
- `frontend/src/main/java/com/donatrack/frontend/services/implems/DonacionesServiceImplem.java`
- `frontend/src/main/java/com/donatrack/frontend/services/implems/EntidadesBeneficiariasServiceImplem.java`

---

## ADR-019: Autorización de Pertenencia (Anti-IDOR), Validación Geoespacial Estricta y Unificación Horaria ART en Logística y Persistencia

- **Estado:** Aceptado
- **Fecha:** 2026-11-23

### Contexto
En la auditoría de seguridad y consistencia del Flujo Principal 6 se identificaron tres brechas:
1. `servicio-logistica` verificaba el rol (`@RolesPermitidos`, `@SoloAdmin`), pero no validaba la pertenencia (*ownership*) del recurso: una entidad beneficiaria o donante autenticado podía consultar `GET /api/telemetria/seguimiento/{id}` o confirmar/reportar entregas ajenas (`POST /api/entregas/{id}/fotos`, `POST /api/entregas/{id}/falla`).
2. `POST /api/telemetria/camiones/{camionId}/coordenadas` aceptaba coordenadas fuera de rango WGS84 (`latitud=999`) con HTTP `202 Accepted` antes de descartarlas asincrónicamente en el listener RabbitMQ.
3. Existía un desfasaje horario de 3 horas entre servicios y vistas: `mysql-db` en Docker Compose tenía `serverTimezone=UTC` en `servicio-autenticacion`, `servicio-donaciones` y `servicio-incentivos`, y `CamionStreamDispatcher.formatUtcTimestamp` interpretaba un `LocalDateTime` en hora Argentina como `ZoneOffset.UTC` al convertirlo a ISO-8601 `Z`.

### Decisión
1. **Control de pertenencia (Anti-IDOR) basado en claims JWT en `servicio-logistica`:**
   - Introducir `UsuarioAutenticadoJwt` extrayendo el ID numérico del claim `"id"` (con fallback a `sub` numérico) y el rol normalizado.
   - `TelemetriaService.getSeguimiento`: permite acceso a `ADMIN` y `CHOFER`, a `DONANTE` únicamente cuando coincide con `entrega.getDonanteId()`, y a `ENTIDAD_BENEFICIARIA` únicamente cuando coincide con `entrega.getEntidadUsuarioIdEfectivo()` (resolviendo entidades `1:1` y `id_usuario` conforme `ADR-006`).
   - `EntregasServiceImplem.cargarFotos`: exige `ADMIN` o `ENTIDAD_BENEFICIARIA` asignada (`entidadUsuarioIdEfectivo`); `registrarFalla` exige `ADMIN`, `CHOFER` o `ENTIDAD_BENEFICIARIA` asignada. Ante violación responde HTTP `403 Forbidden` mediante `AccesoDenegadoException` y `GlobalExceptionHandler`.
2. **Validación síncrona de coordenadas WGS84:**
   - Anotar `CoordenadaRequestDto` con `@NotNull`, `@DecimalMin`/`@DecimalMax` (`[-90, 90]` / `[-180, 180]`) y validar con `@Valid` + `CoordinateSanitizer.isValid` en `TelemetriaController.recibirCoordenada` devolviendo HTTP `400 Bad Request` antes de publicar en RabbitMQ.
3. **Unificación horaria ART (`America/Argentina/Buenos_Aires`):**
   - Configurar `serverTimezone=America/Argentina/Buenos_Aires` en todas las URLs JDBC de `docker-compose.yml`.
   - Utilizar `ZoneId.systemDefault()` en `CamionStreamDispatcher.formatUtcTimestamp` para emitir instantes UTC exactos desde timestamps locales del contenedor.
   - Estandarizar en `mapa-donaciones.html` y `mapa-donaciones.js` el formato `dd/MM/yyyy HH:mm:ss` (24h ART) y 5 decimales en coordenadas, invocando además `mapa.invalidateSize()` tras el renderizado.

### Alternativas Consideradas
1. **Validar ownership consultando sincrónicamente por HTTP a `servicio-donaciones`:** descartada para evitar latencia y acoplamiento síncrono en rutas críticas; los documentos `Entrega` en MongoDB ya replican `donanteId`, `entidadBeneficiariaId` y `entidadUsuarioId`.
2. **Mantener `serverTimezone=UTC` en JDBC y compensar en el frontend:** descartada por generar inconsistencias entre historiales de estado, notificaciones y timestamps gRPC-Web.

### Consecuencias
- **Positivas:** Cierre completo de vectores IDOR entre donantes/entidades en logística; rechazo inmediato `400` de coordenadas inválidas; coherencia horaria y visual entre SSR, notificaciones y streaming gRPC-Web.
- **Negativas / Trade-offs:** Todo JWT emitido para consumir `servicio-logistica` debe incluir el claim `"id"` numérico (ya garantizado por `servicio-autenticacion`) o un `sub` numérico.

### Referencias
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/security/UsuarioAutenticadoJwt.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/TelemetriaService.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/EntregasServiceImplem.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/controllers/TelemetriaController.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/controllers/EntregasController.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/dtos/coordenadas/CoordenadaRequestDto.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/grpc/CamionStreamDispatcher.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/clients/NotificacionesClient.java`
- `frontend/src/main/resources/templates/entidadBeneficiaria/fragments/mapa-donaciones.html`
- `frontend/src/main/resources/static/js/entidadesBeneficiarias/mapa-donaciones.js`
- `docker-compose.yml`

---

## ADR-020: Operación Resiliente y Contenerizada del Simulador de Flota (`script-camiones`) con Perfil Docker `simulador`

- **Estado:** Aceptado
- **Fecha:** 2026-11-23

### Contexto
El simulador `script-camiones` presentaba tres limitaciones operativas para demos y defensa del sistema:
1. Solo podía ejecutarse manualmente vía Maven en el host (`mvn -pl script-camiones exec:java`), requiriendo JDK/Maven instalados localmente y exponiendo dependencias de puertos locales.
2. Ejecutaba una única vuelta y terminaba el proceso (`exit 0`), deteniendo la telemetría en vivo durante demostraciones prolongadas.
3. Ante indisponibilidad o rate limit del servidor público `router.project-osrm.org`, omitía al camión sin alternativa, dejando el mapa sin movimiento.

### Decisión
1. **Servicio Docker bajo perfil opcional `simulador`:**
   - Empaquetar `script-camiones` como shaded executable JAR (`maven-shade-plugin` con clasificador `all`) y definir `script-camiones/Dockerfile`.
   - Declarar el servicio `script-camiones` en `docker-compose.yml` bajo `profiles: ["simulador"]`, conectado internamente a `servicio-logistica:8083` y `rabbitmq:5672`, sin afectar el arranque estándar (`docker compose up -d`).
2. **Modo `loop` continuo (`loop` / `LOOP`) y fallback interpolado (`osrm.fallback` / `OSRM_FALLBACK`):**
   - `Configuracion` incorpora `loop` y `osrmFallback` con default `false` para preservar el contrato estricto de ejecución única por calles reales en el CLI.
   - El perfil Docker `simulador` activa por defecto `LOOP=true` (reinicio limpio desde depósito al completar todas las paradas) y `OSRM_FALLBACK=true` (generación de trayecto interpolado suave por tramos cada ~200 m cuando OSRM falle).

### Alternativas Consideradas
1. **Botón de simulación controlado desde el backend/UI:** descartada por mezclar lógica de simulación de flota en el microservicio de producción `servicio-logistica`.
2. **Habilitar `osrm.fallback=true` también por defecto en CLI:** descartada para no enmascarar fallos de integración con OSRM en ejecuciones locales explícitas.

### Consecuencias
- **Positivas:** Encendido y apagado en un comando (`docker compose --profile simulador up -d script-camiones`); telemetría continua durante la defensa; resiliencia ante caídas de OSRM público.
- **Negativas / Trade-offs:** Cuando se activa el fallback interpolado, los marcadores avanzan en segmentos rectos subdivididos en lugar de seguir la traza exacta de calles.

### Referencias
- `script-camiones/src/main/java/com/donatrack/scriptcamiones/config/Configuracion.java`
- `script-camiones/src/main/java/com/donatrack/scriptcamiones/simulacion/CamionSimulado.java`
- `script-camiones/src/main/java/com/donatrack/scriptcamiones/simulacion/SimuladorFlota.java`
- `script-camiones/pom.xml`
- `script-camiones/Dockerfile`
- `script-camiones/Explicacion de uso.md`
- `docker-compose.yml`

---

## ADR-021: Almacenamiento de Imágenes en Object Storage y Entrega por CDN (Supabase Storage con Fallback Base64)

- **Estado:** Aceptado
- **Fecha:** 2026-11-23

### Contexto
Originalmente las fotografías subidas por los usuarios (fotos de bienes donados en el Flujo 3 y fotos de comprobación de entrega recibida por la Entidad Beneficiaria en el Flujo 6) eran almacenadas directamente como Data URI Base64 (`data:image/...;base64,...`) dentro de MySQL (`servicio-donaciones`, tabla `bien`) y MongoDB (`servicio-logistica`, colección `entregas`). En operación real, guardar binarios Base64 dentro de bases de datos transaccionales incrementa el tamaño de almacenamiento (~33 % de overhead), sobrecarga los backups y obliga a servir cada imagen desde los microservicios de negocio.

Asimismo, el módulo `frontend` debe mantenerse como un **cliente liviano desacoplado (SSR Spring MVC + Thymeleaf + `HttpSession`)** que se comunica exclusivamente con el `api-gateway`, sin conocer dónde ni cómo se persisten los datos ni portar credenciales de almacenamiento; además, su HTML dinámico dependiente de sesión no debe cachearse en una CDN pública.

### Decisión
1. **Propiedad del Object Storage en los microservicios de dominio (`servicio-donaciones` y `servicio-logistica`):**
   - Incorporar `ObjectStorageService` / `ObjectStorageServiceImplem` en **`servicio-donaciones`** y **`servicio-logistica`** apuntando a **Supabase Storage** (Object Storage compatible con S3 respaldado por la **CDN de Cloudflare**) sobre un bucket público (`assets`, configurable vía `SUPABASE_BUCKET`).
   - El `frontend` permanece 100 % transparente respecto al almacenamiento de imágenes y continúa enviando únicamente los payloads estándar hacia `api-gateway` (`POST /api/donaciones` y `POST /api/entregas/{id}/fotos`), garantizando también que cualquier cliente API externo (Postman, Swagger, mobile) obtenga persistencia en Object Storage + CDN.
   - **Validación antes de subida (cero objetos huérfanos):**
     - En `servicio-donaciones` (`DonacionServiceImplem.createDonacion`), las fotos de los bienes se suben a `assets/donaciones/{uuid}.{ext}` **después** de validar donante, reglas de vencimiento y subcategorías, guardando únicamente la URL pública de la CDN en MySQL (`bien.foto`).
     - En `servicio-logistica` (`EntregasServiceImplem.procesarCargaFotos`), las fotos de recepción se suben a `assets/entregas/{entregaId}/{uuid}.{ext}` **después** de validar autorización anti-IDOR (`ADR-019`) y transición de estado a `ENTREGADA`, persistiendo las URLs de la CDN en MongoDB y propagándolas directamente en el evento RabbitMQ `donacion.entregada` hacia `servicio-donaciones` (compatible con `VARCHAR(255)` en `donacion_segmentada_fotos`).
   - Cada subida utiliza `POST {SUPABASE_URL}/storage/v1/object/{bucket}/{path}` con `cache-control: max-age=3600` autenticado vía `SUPABASE_SECRET_KEY` (o `SUPABASE_SERVICE_ROLE_KEY`), retornando `{SUPABASE_URL}/storage/v1/object/public/{bucket}/{path}`.
   - **Validación estricta de binarios (magic bytes):** antes de subir cualquier archivo al bucket público, tanto el `frontend` (MIME, límite de 5 MB y firma binaria) como `ObjectStorageServiceImplem` (detección obligatoria de firma PNG/JPEG/GIF/WEBP rechazando SVG y payloads no imagen) verifican el contenido real del binario.
   - **Compatibilidad con `ADR-018` (`GET /api/entregas/{id}/fotos/{index}`):** si la foto persistida en MongoDB corresponde a una URL pública `http(s)://...` de la CDN, tanto `servicio-logistica` como `EntregasFotosProxyController` responden `302 Found` con `Location` hacia la URL de la CDN (manteniendo la decodificación binaria para fotos legacy Base64).
2. **Exclusión del HTML SSR de la CDN:**
   - Mantener el renderizado HTML de Thymeleaf servido directamente desde `frontend` sin caché pública de CDN, reservando la CDN exclusivamente para las imágenes inmutables del Object Storage para evitar cruces de `HttpSession` entre usuarios.
3. **Resiliencia y Modo Degradado (Fallback automático a Base64):**
   - Si las variables `SUPABASE_URL` y `SUPABASE_SECRET_KEY` (`SUPABASE_SERVICE_ROLE_KEY` / `SUPABASE_KEY`) no están configuradas (ej. en CI de GitHub Actions o entornos locales offline) o si Supabase experimenta caída o timeout (`connectTimeout=3s`, `readTimeout=10s`), ambos servicios degradan automáticamente conservando el Data URI Base64 (y en logística exponiéndolo vía `/api/entregas/{id}/fotos/{index}` conforme a `ADR-018`) sin provocar HTTP `500`.

### Alternativas Consideradas
1. **Conectar el `frontend` directamente contra Supabase Object Storage:** descartada porque viola el principio de cliente liviano (obliga al `frontend` a gestionar credenciales de persistencia), excluye a clientes directos del `api-gateway` (Postman/Swagger) y genera imágenes huérfanas si el backend rechaza la operación por reglas de dominio.
2. **Cachear todo el `frontend` (incluyendo vistas HTML de Thymeleaf) detrás de una CDN:** descartada porque las vistas dependen de `HttpSession` (`SesionUsuario`, rol, notificaciones), y cachear HTML en el edge expondría estado privado entre usuarios.
3. **Levantar un cluster local de Object Storage en `docker-compose.yml`:** descartada para no sumar contenedores ni consumo de RAM al stack local; Supabase Storage provee bucket + CDN real de Cloudflare sin contenedores adicionales.

### Consecuencias
- **Positivas:**
  - `frontend` permanece desacoplado y transparente respecto a la infraestructura de almacenamiento.
  - Descarga del almacenamiento de imágenes hacia Object Storage y entrega directa a los navegadores vía CDN (verificable con cabeceras `cf-cache-status` de Cloudflare).
  - Cero imágenes huérfanas ante rechazos `400`/`403` y compatibilidad total con tests, CI y `ADR-018` gracias al fallback transparente a Base64.
- **Negativas / Trade-offs:**
  - Los payloads de subida continúan atravesando `api-gateway` (mitigado por rutas `-uploads` de `50MB` en `ADR-003`; en una iteración futura a gran escala podría evolucionarse a *Presigned URLs* emitidas por los microservicios).

### Referencias
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/ObjectStorageService.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/implem/ObjectStorageServiceImplem.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/implem/DonacionServiceImplem.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/domain/donaciones/Bien.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/ObjectStorageService.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/ObjectStorageServiceImplem.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/EntregasServiceImplem.java`
- `servicio-donaciones/src/main/resources/application.properties`
- `servicio-logistica/src/main/resources/application.properties`
- `docker-compose.yml`, `.env.example`

---

## ADR-022: Transparencia Inmediata en Landing Pública, Integridad de Telemetría REST y Endurecimiento del Flujo de Entrega

- **Estado:** Aceptado
- **Fecha:** 2026-11-23

### Contexto
Durante la auditoría end-to-end del **Flujo Principal 6 (Monitoreo en tiempo real y confirmación de entrega)** se detectaron inconsistencias entre servicios y contratos públicos:
1. En `frontend`, `DonacionesServiceImplem.landing()` seguía filtrando por el mes calendario anterior (`LocalDate.now().minusMonths(1)`), mientras que `/donaciones/mapa` consultaba todas las entregas (`todasLasEntregadas()`, ADR-018). Como resultado, una entrega confirmada en el día aparecía en `/donaciones/mapa` pero quedaba excluida de la landing pública (`/home`).
2. En `servicio-logistica`, `CoordenadaMensajeDto` serializaba `ObjectId camionId` con el serializer genérico de Jackson en lugar de hexadecimal (`ToStringSerializer`), corrompiendo el identificador en RabbitMQ al utilizar `POST /api/telemetria/camiones/{camionId}/coordenadas` y provocando `HTTP 404` global en `GET /api/telemetria/dashboard` ante coordenadas huérfanas.
3. Ni el frontend ni `POST /api/entregas/{id}/fotos` validaban formato real (MIME y magic bytes) ni tamaño antes de transicionar una entrega a `ENTREGADA`; además, `NotificacionesListener` carecía de aislamiento de excepciones, `NotificacionesClient` omitía el agradecimiento y comprobante al donante, y `DonacionesListener` permanecía como código muerto riesgoso.
4. En `api-gateway`, `GET /api/entregas/diarias/hoy` permanecía abierto sin JWT aunque el simulador `script-camiones` consume la red interna directo sobre `servicio-logistica:8083` (ADR-020).

### Decisión
1. **Landing pública alineada con entregas recientes (extiende ADR-018):**
   - `DonacionesServiceImplem.landing()` pasa a consumir `todasLasEntregadas()` (mismo endpoint `GET /api/donaciones/segmentadas?estado=ENTREGADA&page=1&size=200` sin exclusión del mes actual), ordenando por fecha de entrega descendente (`MAX_DESTACADAS = 5`, `FOTOS_EN_LA_GRILLA = 3`) para reflejar en tiempo real las entregas confirmadas hoy.
2. **Integridad de ingesta REST de telemetría y dashboard resiliente:**
   - Anotar `CoordenadaMensajeDto.camionId` con `@JsonSerialize(using = ToStringSerializer.class)` para preservar el `ObjectId` hexadecimal exacto al publicar hacia `coordenadas.exchange`.
   - Validar existencia del camión en `CoordenadaServiceImpl.publicar` (`404 CamionNullException` si no existe) y omitir coordenadas huérfanas con `WARN` en `TelemetriaService.getDashboard()`.
3. **Validación estricta de comprobantes, resiliencia de notificaciones y limpieza:**
   - Validar MIME permitido (`image/png`, `image/jpeg`, `image/webp`), magic bytes y límite de `5 MB` en ambas capas (`EntidadesBeneficiariasServiceImplem` y `EntregasServiceImplem.procesarCargaFotos`) antes de cambiar el estado a `ENTREGADA` y antes de invocar `ObjectStorageService` (cero objetos huérfanos en CDN).
   - Bloquear reapertura del formulario de confirmación si la donación no está en `EN_TRASLADO` (`EntidadesBeneficiariasController`), proyectar optimistamente el estado recién confirmado tras el `302` por carrera asíncrona con RabbitMQ, y conectar el formulario de inconvenientes (`enviarReclamo`) con `POST /api/entregas/{id}/falla`.
   - Aislar fallos en `NotificacionesListener` (`try/catch`), enriquecer la notificación de entrega con agradecimiento y referencia al comprobante en `/mis-donaciones`, publicar `donacion.entregada` antes de los eventos internos, y eliminar `DonacionesListener`.
4. **Endurecimiento perimetral de `GET /api/entregas/diarias/hoy` en `api-gateway`:**
   - Quitar `GET /api/entregas/diarias/hoy` de `PoliticaRutasPublicas` (exige JWT válido en el borde público :8086), manteniendo el acceso directo en red interna Docker (`http://servicio-logistica:8083`) para `script-camiones`.

### Alternativas Consideradas
1. **Filtrar `landing()` por ventana deslizante `[hoy - 30 días, hoy]` en el frontend:** descartada porque ante períodos sin actividad dejaría la landing vacía mientras `/donaciones/mapa` ya resuelve `todasLasEntregadas()` con orden descendente por fecha.
2. **Dejar `GET /api/entregas/diarias/hoy` público en `api-gateway`:** descartada para no exponer recorridos y patentes en el borde externo cuando `script-camiones` opera en red interna (ADR-020).

### Consecuencias
- **Positivas:** Flujo Principal 6 consistente punta a punta desde telemetría REST/gRPC hasta landing anónima en tiempo real; eliminación de corrupción silenciosa de `ObjectId` y de comprobantes inválidos o subidas huérfanas a CDN.
- **Negativas / Trade-offs:** Clientes externos que consulten `GET /api/entregas/diarias/hoy` a través del Gateway (:8086) ahora deben presentar un JWT válido.

### Referencias
- `frontend/src/main/java/com/donatrack/frontend/services/implems/DonacionesServiceImplem.java`
- `frontend/src/main/java/com/donatrack/frontend/controllers/EntidadesBeneficiariasController.java`
- `frontend/src/main/java/com/donatrack/frontend/services/implems/EntidadesBeneficiariasServiceImplem.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/dtos/coordenadas/CoordenadaMensajeDto.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/EntregasServiceImplem.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/clients/NotificacionesClient.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/security/PoliticaRutasPublicas.java`

---

## ADR-023: Cobertura Efectiva por Entrega Confirmada, Cupo Comprometido en Tránsito y Endurecimiento RBAC en GraphQL y Entidades (Flujo 7)

- **Estado:** Aceptada
- **Fecha:** 2026-11-23
- **Módulos afectados:** `servicio-donaciones`, `frontend`, `seeds`

### Contexto
Durante la auditoría end-to-end del **Flujo Principal 7 (Verificación del grado de cobertura de una necesidad)** se identificaron las siguientes brechas:
1. El contador `necesidad_material.cantidad_recibida` se incrementaba prematuramente al momento de asignar la donación en depósito (`RankingNecesidadesServiceImplem.asignarDonacionANecesidad`), sin actualizarse al confirmarse la recepción real (`EntregarStrategy`), ni descontarse si la entrega fallaba (`RegistrarFallaStrategy`), pudiendo además descontar del ciclo equivocado si una devolución ocurría después de la renovación periódica de una necesidad recurrente. Adicionalmente, `asignarDonacionANecesidad` no bloqueaba la sobre-asignación sobre necesidades recurrentes ya satisfechas en el período vigente.
2. En `servicio-donaciones`, `/graphql` estaba incluido en `jwt.excluded-paths` (dejando `jwtClaims` ausente) y los resolvers `RankingQueryResolver` y `DonanteQueryResolver` carecían de verificación de rol/propiedad (permitiendo a un `DONANTE` leer rankings internos de administración y PII de otros donantes); asimismo, `GET /api/entidades-beneficiarias/{id}/donaciones` tampoco validaba rol ni pertenencia en `servicio-donaciones`.
3. `PeriodicidadNecesidad.QUINCENAL` calculaba un fin de período de 15 días (`plusDays(14)`) pero `calcularSiguienteFecha` y `NecesidadDto.proximoPeriodoEfectivo()` sumaban `14` días (`plusWeeks(2)`), las consultas de directorio en `EntidadBeneficiariaService` no renovaban recurrentes vencidas ni exponían envíos en curso, y el frontend conservaba rutas heredadas no-op (`/editar`, `/eliminar`) y permitía abrir el formulario `aumentar-cantidad` sobre necesidades extraordinarias ya cerradas.

### Decisión
1. **Separación entre envío comprometido y entrega confirmada en cobertura de necesidades:**
   - Eliminar `necesidad.asignarDonacion(donacion)` en `RankingNecesidadesServiceImplem.asignarDonacionANecesidad` y `DevolverStrategy`. El vínculo se establece al asignar (`donacion.setNecesidadMaterial(necesidad)`), mientras que `cantidadRecibida` se acredita únicamente en `EntregarStrategy` al transicionar por primera vez a `ENTREGADA` (invocando previamente `necesidad.renovarSiCorresponde(LocalDate.now())` y guardando la necesidad en transacción `@Transactional`).
   - Incorporar consultas agregadas en `DonacionSegmentadaRepository` para donaciones activas en curso (`ASIGNACION_REALIZADA`, `LISTA_PARA_ENTREGAR`, `EN_TRASLADO`) y reflejarlo como `cantidadEnCamino` en `NecesidadMaterialDto`, schema GraphQL y tarjetas de `/entidad/necesidades`.
   - Excluir de `CompatibilidadSemantica`, `PrioridadSubatendidos` y `RankingNecesidadesServiceImplem.asignarDonacionANecesidad` toda necesidad cerrada, recurrente ya satisfecha en el período vigente o cuyo cupo restante disponible (`cantidadSolicitada - cantidadRecibida - cantidadEnCamino`) sea `<= 0`.
2. **Endurecimiento RBAC en GraphQL y `GET /api/entidades-beneficiarias/{id}/donaciones`:**
   - Quitar `/graphql` de `jwt.excluded-paths` en `servicio-donaciones` y limitar el bypass de `GET /api/entidades-beneficiarias` para excluir `.../donaciones` y `.../usuario/...`, en paridad con `PoliticaRutasPublicas` del Gateway.
   - Incorporar `GraphQlJwtContextInterceptor`, `GraphQlAuthorizationService` y `GraphQlExceptionResolver` (mapeando `UnauthorizedAccessException` a `ErrorType.FORBIDDEN`): `rankingsPorDonacion` y `donantes` requieren `ADMIN`/`ADMINISTRADOR`; `donante(id)` requiere `ADMIN` o titular (`user.id == id`).
   - Proteger `EntidadBeneficiariaController.getDonacionesAsignadas` con `@JwtUser` y `necesidadMaterialService.validarAccesoEntidad(idEntidad, user)`.
3. **Consistencia temporal, seed y guardas en frontend:**
   - Alinear `PeriodicidadNecesidad.QUINCENAL.calcularSiguienteFecha` y `NecesidadDto.proximoPeriodoEfectivo()` a `15` días, asignar `SEMANAL` como fallback si una recurrente carece de periodicidad en `renovarSiCorresponde`, y renovar al vuelo en `EntidadBeneficiariaService.getById`/`getByUsuarioId`/`getAll`.
   - Reconciliar `seeds/seed-mysql.sql` y `seeds/seed-mongo.js` manteniendo correlación exacta entre `cantidad_recibida`, donaciones `ENTREGADA` y envíos activos en curso.
   - Bloquear acceso a `aumentar-cantidad` cuando `estaCerrada()` y reemplazar los handlers heredados no-op `/editar` y `/eliminar` por redirecciones informativas; ocultar badge redundante `"Activa"` en recurrentes ya satisfechas en el período vigente y ampliar ancho máximo de usuario en el header desktop (`layout/base.html`).

### Alternativas Consideradas
1. **Seguir acreditando `cantidadRecibida` al asignar y revertir en `RegistrarFallaStrategy`:** descartada porque tergiversa la vista de la entidad beneficiaria (muestra como recibido e incluso "Satisfecha y cerrada" mercadería que sigue en depósito o tránsito) y corrompe contadores tras cambios de ciclo de necesidades recurrentes.
2. **Bloquear todo `/graphql` solo para `ADMIN`:** descartada porque `DONANTE` (`mis-donaciones`) y `ENTIDAD_BENEFICIARIA` (`necesidades`) consumen legítimamente `donacionesSegmentadas` y `necesidadesPorEntidad` vía GraphQL; se optó por exigir JWT en `/graphql` y aplicar autorización granular por query.

### Consecuencias
- **Positivas:** Balance real sincronizado con confirmaciones de entrega, cero sobre-asignaciones sobre recurrentes satisfechas o cupos comprometidos en tránsito, cierre total de fugas PII/RBAC en GraphQL y endpoint de donaciones por entidad, y UX consistente en `/entidad/necesidades`.
- **Negativas / Trade-offs:** Cada lectura de necesidades o cálculo de ranking realiza una consulta agrupada `SUM` adicional por IDs candidatos para computar `cantidadEnCamino` (acotada a una única consulta batch por invocación).

### Referencias
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/domain/necesidadmaterial/NecesidadMaterial.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/domain/necesidadmaterial/PeriodicidadNecesidad.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/domain/asignaciondonaciones/FiltroCandidatasMatchmaking.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/repositories/DonacionSegmentadaRepository.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/strategies/EntregarStrategy.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/strategies/DevolverStrategy.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/implem/RankingNecesidadesServiceImplem.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/implem/NecesidadMaterialServiceImplem.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/implem/EntidadBeneficiariaService.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/security/JwtAuthenticationFilter.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/controllers/EntidadBeneficiariaController.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/graphql/GraphQlAuthorizationService.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/graphql/GraphQlJwtContextInterceptor.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/graphql/GraphQlExceptionResolver.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/graphql/RankingQueryResolver.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/graphql/DonanteQueryResolver.java`
- `frontend/src/main/java/com/donatrack/frontend/controllers/EntidadesBeneficiariasController.java`
- `frontend/src/main/java/com/donatrack/frontend/dto/vistas/NecesidadDto.java`
- `frontend/src/main/resources/templates/entidadBeneficiaria/fragments/necesidades.html`
- `seeds/seed-mysql.sql`
- `seeds/seed-mongo.js`

---

## ADR-024: Aislamiento de Despacho Masivo en Outbox/SendGrid, Validación Estricta CSV y Sincronización de Perfiles de Donantes

- **Estado:** Aceptado
- **Fecha:** 2026-11-23

### Contexto
La auditoría QA del **Flujo Principal 1 (Migración masiva CSV >10.000 filas y primer acceso)** evidenció cinco brechas operativas y de consistencia entre microservicios:
1. Con una API key real de SendGrid activa, una migración de 20.000 donantes ficticios encolaba ~20.000 filas en `outbox_notificacion` que `OutboxNotificacionDispatcher` despachaba secuencialmente (~190 ms/correo, >60 min totales), agotando la cuota de SendGrid y bloqueando por orden FIFO (`ORDER BY fecha_creacion ASC`) las notificaciones reales de otros flujos. Además, `EmailSendGridSender` capturaba `IOException` y respuestas HTTP `!= 202` sin propagar error, marcando como `ENVIADO` despachos fallidos.
2. `ImportadorCsv.validarYParsear` no validaba la longitud máxima de `nombre`, `apellido` ni `razonSocial` (`VARCHAR(50)` en `donante`), aceptando con `202 Accepted` filas que fallaban en `@Async` con `SQL Error 1406 (Data truncation)` y dejaban usuarios huérfanos sin perfil ni bienvenida.
3. Al actualizar un donante existente por DNI mediante CSV, los cambios de teléfono/email no se sincronizaban hacia `servicio-notificaciones` y `servicio-incentivos` conservaba el prefijo del email como nombre en vez del nombre/razón social real.
4. En `frontend`, `donantes/perfil.html` invocaba `datos_usuario.tipoDonante().name()` sin protección null-safe, provocando `TemplateProcessingException` ante perfiles incompletos (`tipoDonante == null`), y `DonanteMapper` asignaba `documento = 0L` en lugar de `null`.
5. En móvil (`375px`), el header de `layout/base.html` dejaba el botón `"Cerrar sesión"` muy ajustado contra el borde derecho y `/mi-impacto` saludaba con el email crudo en altas CSV.

### Decisión
1. **Aislamiento de lotes masivos y semántica real de errores en `servicio-notificaciones` (extiende ADR-010 y ADR-014):**
   - Incorporar la bandera `origenMasivo` (`UMBRAL_IMPORTACION_MASIVA = 100` en `servicio-donaciones` → `DonantePendiente` → `NotificacionBienvenidaEvent` → `NotificationRequest`).
   - Cuando `origenMasivo == true` y `sendgrid.simular-masivos=true` (por defecto), `NotificadorImpl` persiste siempre la notificación in-app en `notificacion` (visible en `/notificaciones` con las credenciales temporales) pero omite encolar en `outbox_notificacion` salvo que el destinatario figure explícitamente en `sendgrid.destinatarios-reales` (`SENDGRID_ALLOWED_RECIPIENTS`).
   - Incorporar `sendgrid.modo-simulado` (`SENDGRID_SIMULATED`) y `sendgrid.destinatarios-reales` (`SENDGRID_ALLOWED_RECIPIENTS`) en `EmailSendGridSender`, validar formato ASCII antes de llamar a SendGrid, lanzar `EnvioTransitorioException` ante `IOException` o HTTP `429`/`5xx` (disparando el backoff exponencial del Outbox) y lanzar `EnvioPermanenteException` ante HTTP `4xx` o emails no ASCII (marcando `FALLIDO` de inmediato en `OutboxNotificacionDispatcher`).
2. **Validación síncrona alineada con esquema en `servicio-donaciones`:**
   - Validar en `ImportadorCsv.validarFila()` longitud máxima de `nombre` (`50`), `apellido` (`50`), `razonSocial` (`50`), `email` (`255`, formato con dominio válido y sin espacios) y `telefono` (`255`) antes de responder `202 Accepted`.
   - Preservar `null` en `DonanteMapper.donantePostDtoToDonante` cuando `documento` sea nulo en vez de escribir `0L`.
3. **Sincronización asincrónica de nombre y medios de contacto por RabbitMQ:**
   - Publicar `donante.actualizado` en `donaciones.topic` (`{donanteId, nombre}`) consumido por `servicio-incentivos` (`incentivos.donante.actualizado.queue`, durable, `concurrency=4-8`) con *striped lock* por `donanteId` en `IncentivosListener` y manejo idempotente de PK concurrente entre `usuario.registrado` y `donante.actualizado`.
   - Publicar `donante.contacto.actualizado` en `eventos` (`{idUsuario, email, telefono}`) consumido por `servicio-notificaciones` (`notificaciones.donante.contacto.actualizado.queue`, durable, `concurrency=4-8`), actualizando `EMAIL` y `WHATSAPP` en `MediosContactoServiceImpl.sincronizarContactos` sin duplicar filas ni múltiples medios predeterminados.
4. **Resiliencia SSR y UX en `frontend`:**
   - Centralizar helpers null-safe en `DonanteDto` (`esPersona()`, `tieneTipo()`, `etiquetaTipo()`, `documentoValido()`, `nombreMostrable()`, `nombreParaSaludo()`) usados por `perfil.html`, `tarjeta-donante.html` y `/mi-impacto` (consumiendo `GET /api/donantes/me` con fallback a `sesion.username()`).
   - Compactar logo/paddings en `layout/base.html` para viewport `< 640px` manteniendo targets táctiles `>= 44–48px` sin recorte de `"Cerrar sesión"`.

### Alternativas Consideradas
1. **Desactivar globalmente `OutboxNotificacionDispatcher` durante la demo:** descartada porque impediría el despacho real de notificaciones en el resto de los flujos (Flujos 4, 5, 6 y 8).
2. **Enviar todos los correos masivos por SendGrid con pool de hilos concurrentes:** descartada porque agotaría igualmente la cuota de SendGrid y enviaría miles de correos a casillas ficticias o no ASCII.
3. **Actualizar `medio_contacto` y `incentivos.donante` mediante llamadas HTTP síncronas desde `servicio-donaciones`:** descartada porque acoplaría la migración masiva a la disponibilidad síncrona de servicios accesorios (violando resiliencia y límites de microservicios).

### Consecuencias
- **Positivas:**
  - Permite ejecutar migraciones reales de >10.000/20.000 donantes en segundos/minutos sin consumir cuota de SendGrid ni bloquear el Outbox FIFO, conservando además envío real selectivo vía `SENDGRID_ALLOWED_RECIPIENTS`.
  - Cero usuarios huérfanos por truncamiento SQL, perfiles/contactos sincronizados al actualizar por CSV sin errores de concurrencia en `servicio-incentivos`, y cero crashes Thymeleaf ante perfiles incompletos.
- **Negativas / Trade-offs:**
  - En lotes masivos (>100 registros) con `SENDGRID_SIMULATE_BULK=true`, los correos de bienvenida quedan disponibles en el panel `/notificaciones` y en logs, requiriendo configurar `SENDGRID_ALLOWED_RECIPIENTS` (o `SENDGRID_SIMULATE_BULK=false`) si se desea despacho SMTP/SendGrid real para una casilla de prueba incluida en el lote masivo.

### Referencias
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/service/senders/Email/EmailSendGridSender.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/service/notificadores/NotificadorImpl.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/service/outbox/OutboxNotificacionDispatcher.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/service/impl/MediosContactoServiceImpl.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/domain/importadorcsv/ImportadorCsv.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/implem/DonanteServiceImplem.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/mappers/DonanteMapper.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/listeners/IncentivosListener.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/services/implem/DonanteServiceImplem.java`
- `frontend/src/main/java/com/donatrack/frontend/dto/vistas/DonanteDto.java`
- `frontend/src/main/resources/templates/donantes/perfil.html`
- `frontend/src/main/resources/templates/donantes/fragments/tarjeta-donante.html`
- `frontend/src/main/resources/templates/layout/base.html`
- `docker-compose.yml`, `.env.example`, `.agents/references/architecture-and-messaging.md`

---

## ADR-025: Propiedad del Ranking Mensual en `servicio-incentivos`, Control Anti-IDOR, Reglas de Entrega Efectiva y Difusión Social Completa (Flujo 8)

- **Estado:** Aceptada
- **Fecha:** 2026-11-23
- **Módulos afectados:** `servicio-incentivos`, `frontend`, `seeds`, `docker-compose.yml`

### Contexto
Durante la auditoría end-to-end del **Flujo Principal 8 (Panel de gamificación, difusión social y métricas de la Persona Donante)** se identificaron brechas arquitectónicas, de seguridad y de dominio:
1. El cálculo del ranking mensual a demanda desde `/rankings` fallaba sistemáticamente (`HTTP 404` en n8n) porque `frontend` (`CalculoRankingServiceImplem`) invocaba directamente a `N8N_BASE_URL/webhook/ranking-mensual` (rompiendo el desacoplamiento exclusivo vía `api-gateway`), `docker-compose.yml` nunca importaba ni publicaba `RankingMensualDonaTrack.json`, y dicho workflow apuntaba a `127.0.0.1:8082`/`localhost:8082` sin token JWT hacia endpoints `@SoloAdmin`.
2. `EstadoDonacion` en `servicio-incentivos` carecía de `FALLIDA`, provocando `HTTP 500 IllegalArgumentException` en `/api/donantes/6/metricas` y degradación en `/mi-impacto` y `/donantes/6` ante donaciones fallidas del seed o de logística.
3. Los 6 endpoints `/api/donantes/{id}/*` en `servicio-incentivos` (`DonanteController`) carecían de validación de pertenencia anti-IDOR, permitiendo a cualquier usuario autenticado leer métricas/misiones/insignias/historial y mutar `PATCH /api/donantes/{id}/insignias/visibilidad` de otro donante.
4. `HabilDonador` y `Completitud` evaluaban donaciones en `EN_DEPOSITO` en lugar de `ENTREGADA`; `Donante.completarMision` destruía `inicioRacha`/`ultimoMesDonacion` al finalizar misiones ajenas a `Racha`, y `Racha` calculaba `ChronoUnit.MONTHS.between(LocalDate, LocalDate.now())` produciendo errores *off-by-one*.
5. `PublicacionInsigniaDonaTrack.json` generaba la tarjeta HTML sin renderizar `fotoInsignia`, y `urlPublicacion` no se persistía en `insignia` ni se mostraba como enlace clickeable en `/mis-incentivos` o `/notificaciones`. Además faltaban `@Valid`/validaciones de período y DTO paginado estable (`PageImpl` warning).

### Decisión
1. **Cálculo de ranking mensual en `servicio-incentivos` vía `api-gateway`:**
   - Exponer `POST /api/ranking/{anio}/{mes}/calcular` (`@SoloAdmin`) en `RankingController` delegando en `RankingServiceImplem.calcularYGuardarRanking`, que ordena determinísticamente por `misionesCompletadas DESC`, entregas del mes `DESC`, entregas totales `DESC` y `donanteId ASC`, marcando automáticamente el Top 3 y persistiendo en transacción.
   - Incorporar `RankingScheduler` (`@Scheduled` mensual con `@EnableScheduling`) para el cierre automático de cada período anterior.
   - Hacer que `frontend` (`CalculoRankingServiceImplem`) consuma `POST /api/ranking/{anio}/{mes}/calcular` mediante el `RestClient` hacia `api-gateway:8086` (propagando el JWT de sesión), eliminando `N8N_BASE_URL` y `extra_hosts` de `frontend` en `docker-compose.yml`. Se conserva `RankingMensualDonaTrack.json` actualizado con host interno `servicio-incentivos:8082` y cabecera Bearer como artefacto de referencia.
2. **Autorización Anti-IDOR y validación estricta en `servicio-incentivos`:**
   - Incorporar `AutorizacionDonanteUtil` y `AccesoDenegadoException` (`403 Forbidden`) validando en todos los endpoints `/api/donantes/{id}/*` que el solicitante sea `ADMIN`/`ADMINISTRADOR` o el `DONANTE` propietario según el JWT validado.
   - Incorporar `spring-boot-starter-validation` (`@Valid`, `@NotBlank`, `@NotNull`), validación de `1..12` en `getDonantesParaRanking`, handlers dedicados en `GlobalExceptionHandler`, y el DTO `PaginaRankingResponse` estable en `GET /api/ranking/{anio}/{mes}`.
3. **Reglas de dominio efectivas y tolerancia a entregas fallidas:**
   - Incorporar `EstadoDonacion.FALLIDA` y consumir `donacion.fallida` desde `donaciones.topic` (`IncentivosListener` -> `DonacionServiceImplem.procesarDonacionFallida`).
   - Filtrar `EstadoDonacion.ENTREGADA` en `HabilDonador`, `Completitud` y `DonanteServiceImplem.getMetricas` (acotando el gráfico a los últimos 12 meses y leyendo la posición desde el ranking mensual guardado con fallback al cálculo en vivo).
   - Preservar `inicioRacha`/`ultimoMesDonacion` al completar misiones distintas de `Racha` y evaluar rachas por `YearMonth` inclusivo (`+1` con reinicio ante meses salteados).
4. **Difusión social trazable y UX completa en Frontend:**
   - Renderizar `fotoInsignia` (validada `https://`) en `PublicacionInsigniaDonaTrack.json`, persistir `url_publicacion` en `Insignia`, y exponerla en `InsigniaResponse`, `/mis-incentivos` (junto con descripción, fecha, control de visibilidad `POST /mis-incentivos/insignias/visibilidad` y estado `"Alcanzada"` en categorías superadas) y como enlace clickeable con `whitespace-pre-line` en `/notificaciones`.

### Alternativas Consideradas
1. **Activar `RankingMensualDonaTrack.json` en `docker-compose.yml` inyectando un JWT admin estático en variables de entorno:** descartada porque requiere mantener credenciales administrativas de larga duración en un contenedor de automatización externo y mantiene acoplamiento directo `frontend -> n8n` saltando `api-gateway`.
2. **Validar pertenencia en `servicio-incentivos` consultando sincrónicamente por HTTP a `servicio-autenticacion`:** descartada por latencia y fragilidad; los claims `id` y `rol` del JWT firmado ya garantizan identidad verificada en cada servicio.

### Consecuencias
- **Positivas:** Cálculo de ranking 100% operativo tanto a demanda como programado y alineado con `api-gateway`; cierre completo de brechas IDOR y HTTP 500 por `EstadoDonacion.FALLIDA`; trazabilidad directa hacia publicaciones en Mastodon desde `/mis-incentivos` y `/notificaciones`; métricas de impacto consistentes con entregas efectivas.
- **Negativas / Trade-offs:** La persistencia de `url_publicacion` en `insignia` ocurre asincrónicamente tras la confirmación del webhook n8n en `afterCommit`, por lo que existe una breve ventana durante el renderizado en Browserless hasta que el enlace aparece disponible en la base de datos.

### Referencias
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/security/AutorizacionDonanteUtil.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/controllers/DonanteController.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/controllers/RankingController.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/handlers/GlobalExceptionHandler.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/domain/donante/Donante.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/domain/donacion/EstadoDonacion.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/domain/mision/HabilDonador.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/domain/mision/Completitud.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/domain/mision/Racha.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/domain/mision/Insignia.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/services/implem/DonacionServiceImplem.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/services/implem/DonanteServiceImplem.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/services/implem/RankingServiceImplem.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/schedulers/RankingScheduler.java`
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/workflows/PublicacionInsigniaDonaTrack.json`
- `frontend/src/main/java/com/donatrack/frontend/services/implems/CalculoRankingServiceImplem.java`
- `frontend/src/main/java/com/donatrack/frontend/services/implems/IncentivosServiceImplem.java`
- `frontend/src/main/java/com/donatrack/frontend/controllers/IncentivosController.java`
- `frontend/src/main/java/com/donatrack/frontend/controllers/DonanteController.java`
- `frontend/src/main/java/com/donatrack/frontend/dto/vistas/NotificacionDto.java`
- `frontend/src/main/resources/templates/incentivos/mis-incentivos.html`
- `frontend/src/main/resources/templates/notificaciones/fragments/lista.html`
- `frontend/src/main/resources/templates/donantes/perfil.html`
- `docker-compose.yml`
- `seeds/seed-mysql.sql`

---

## ADR-026: Acotamiento de Acceso Público, Sanitización de PII en Donaciones Segmentadas y Validación Doble de Fotografías (Flujo 3)

- **Estado:** Aceptada
- **Fecha:** 2026-11-24

### Contexto
Durante la auditoría QA end-to-end del **Flujo Principal 3** (recepción y segmentación automática de donaciones en depósito) se detectaron dos brechas de seguridad/privacidad en los contratos de `api-gateway` y `servicio-donaciones`:
1. `PoliticaRutasPublicas` (`api-gateway`) y `JwtAuthenticationFilter` (`servicio-donaciones`) eximían por prefijo completo todo `GET /api/donaciones/segmentadas/**` para habilitar la landing pública y `/donaciones/mapa`. Como consecuencia, peticiones anónimas a `GET /api/donaciones/segmentadas?estado=EN_DEPOSITO` y `GET /api/donaciones/segmentadas/{id}` devolvían `HTTP 200` exponiendo donaciones internas aún en depósito y datos personales (PII) completos del donante (`documento`, `fechaNacimiento`, `genero`, coordenadas domiciliarias).
2. La validación de fotografías adjuntas de bienes (MIME permitido, firma mágica PNG/JPEG/WEBP/GIF y tamaño máximo de 5 MB) se aplicaba únicamente en `frontend`, mientras que `BienPostDto.foto` no validaba formato y `ObjectStorageServiceImplem` degradaba silenciosamente contenido inválido (como SVG o `data:text/plain`) devolviendo el payload crudo sin rechazarlo.

### Decisión
1. **Acceso público estrictamente acotado y sanitización de PII en `GET /api/donaciones/segmentadas/**`:**
   - En `api-gateway` (`PoliticaRutasPublicas` + `FiltroAutenticacionJwt`), restringir la excepción pública sin JWT únicamente a `GET /api/donaciones/segmentadas` cuando recibe un único query param `estado=ENTREGADA` y sin `donanteId` (mitigando también HTTP Parameter Pollution). Cualquier otro estado, el listado sin `estado=ENTREGADA` y `GET /api/donaciones/segmentadas/{id}` retornan `HTTP 401` *fail-fast* en el borde.
   - En `servicio-donaciones` (`JwtAuthenticationFilter`), procesar siempre el header `Authorization` si está presente (para identificar al usuario autenticado vía `@JwtUser`) y permitir solicitudes anónimas únicamente para `GET /api/donaciones/segmentadas?estado=ENTREGADA` sin `donanteId`.
   - En `DonacionesController`, aplicar control de acceso fino y mínimo privilegio:
     - Lectura anónima: únicamente `estado=ENTREGADA` sin `donanteId`, omitiendo el objeto `donante` (`null`) para no exponer PII.
     - Lectura autenticada no-admin: `DONANTE` accede a sus propias donaciones (`donanteId == user.id`), y cualquier rol puede consultar `estado=ENTREGADA` sin `donanteId` con PII de terceros redactada; el acceso a estados internos de terceros responde `403 Forbidden`.
     - `GET /api/donaciones/segmentadas/{id}`: requiere JWT y permite acceso únicamente a `ADMIN`, al `DONANTE` propietario o a la `ENTIDAD_BENEFICIARIA` asignada (esta última con `donante` redactado).
2. **Validación doble de fotografías de bienes en backend:**
   - Centralizar en `ValidadorImagenBien` la verificación de URLs `http(s)` válidas o imágenes Base64/Data URI con MIME permitido (`PNG`, `JPEG`, `WEBP`, `GIF`), firma binaria válida y tamaño `<= 5 MB`.
   - Aplicar la validación tanto en `BienPostDto` (`@AssertTrue` → `HTTP 400`) como en `ObjectStorageServiceImplem` (`IllegalArgumentException` → `HTTP 400`), manteniendo el fallback a Base64 únicamente ante indisponibilidad de Supabase con imágenes previamente validadas.

### Alternativas Consideradas
1. **Crear un endpoint nuevo `/api/public/donaciones/entregadas` y cerrar por completo `/api/donaciones/segmentadas`:** descartada por requerir cambios coordinados adicionales en contratos/rutas de Gateway y clientes existentes cuando la política por estado `ENTREGADA` + sanitización de respuesta preserva 100% la compatibilidad de la landing y el mapa público.
2. **Validar fotos solo en `ObjectStorageServiceImplem` sin anotar `BienPostDto`:** descartada porque permitiría saltar la validación cuando el bean de Object Storage no está activo en pruebas unitarias y demoraría el rechazo al paso de persistencia en lugar de `@Valid`.

### Consecuencias
- **Positivas:** Cierre total de la fuga de PII y de donaciones internas `EN_DEPOSITO` en el endpoint público; defensa en profundidad homogénea para fotografías en frontend y backend; compatibilidad intacta con la landing pública (`/`), `/donaciones/mapa`, `/mis-donaciones` y `/disponibles`.
- **Negativas / Trade-offs:** Clientes externos que consultaban `GET /api/donaciones/segmentadas` sin especificar `?estado=ENTREGADA` o `GET /api/donaciones/segmentadas/{id}` sin token ahora reciben `401 Unauthorized`.

### Referencias
- `api-gateway/src/main/java/com/donatrack/apigateway/security/PoliticaRutasPublicas.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/security/FiltroAutenticacionJwt.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/security/JwtAuthenticationFilter.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/controllers/DonacionesController.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/exceptions/UnauthenticatedException.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/handlers/GlobalExceptionHandler.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/validations/ValidadorImagenBien.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/dtos/bienes/BienPostDto.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/implem/ObjectStorageServiceImplem.java`

---

## ADR-027: Endurecimiento Integral de Seguridad, Defensa en Profundidad en Notificaciones/GraphQL/Refresh Tokens y Manejo de Sesión en Frontend (Flujo de Error 1)

- **Estado:** Aceptada
- **Fecha:** 2026-11-24
- **Módulos afectados:** `servicio-notificaciones`, `servicio-donaciones`, `servicio-incentivos`, `servicio-logistica`, `servicio-autenticacion`, `frontend`, `docker-compose.yml`

### Contexto
Durante la auditoría end-to-end del **Flujo de Error 1 (Control de accesos y seguridad)** se comprobaron controles efectivos en `api-gateway` (`401`, hardening HTTP y rate limit Redis `429`) y vistas bloqueadas en `frontend`, pero surgieron 7 brechas críticas, medias y menores:
1. En `servicio-notificaciones`, `JwtAuthenticationFilter.shouldNotFilter` eximía cualquier endpoint distinto de `GET /api/notificaciones/{id}` (dejando abiertos `POST /api/notificaciones/{id}`, `/leer`, `/leer-todas`, `/usuarios/medios` y `/donante/**`/`/entidad-beneficiaria/**`/`/EntregaFallida/**`/`/EntregaRealizada/**`), `NotificacionController.validarAccesoUsuario` operaba en modo *fail-open* cuando `@JwtUser` era `null`, `POST /{id}/leer` carecía de control de titularidad y no existía `@SoloAdmin`/`AdminAuthorizationInterceptor`. Además, los webhooks en `/api/notificaciones/estados/**` no verificaban firma HMAC y `TwilioWebhookController` usaba `@PathParam` (WebSocket) en lugar de `@PathVariable`.
2. En `servicio-donaciones`, el resolver GraphQL `donacionEntrante(id)` retornaba datos sensibles del donante (incluido DNI) a cualquier usuario autenticado, y `EntidadBeneficiariaController` ejecutaba Bean Validation (`400`) antes de validar el rol (`403`) ante cuerpos inválidos.
3. Si bien `api-gateway` rechazaba `token_type=REFRESH` con `401`, los `JwtUtils` de `servicio-donaciones`, `servicio-incentivos`, `servicio-logistica` y `servicio-notificaciones` aceptaban el firma de un `REFRESH` token en llamadas directas sin gateway.
4. En `frontend`, la redirección automática hacia `/login` por acceso anónimo a rutas protegidas no mostraba mensaje de advertencia, `?error=oauth2` no renderizaba alerta de error, y una respuesta `401 Unauthorized` ante JWT expirado fuera de `/api/auth/**` no invalidaba la sesión ni redirigía a `/login`.
5. `GlobalExceptionHandler` en `servicio-autenticacion` exponía `ex.getClass().getName()` ante excepciones internas `500`.

### Decisión
1. **Cierre total de bypass JWT, anti-IDOR y webhooks HMAC en `servicio-notificaciones`:**
   - Restringir `JwtAuthenticationFilter.shouldNotFilter` exclusivamente a `/v3/api-docs`, `/swagger-ui`, `/actuator`, `/api/health` y `/api/notificaciones/estados`.
   - Convertir `NotificacionController` (*fail-closed* con `401` si falta `@JwtUser`, `403` si no es dueño ni `ADMIN`), exigir titularidad o `ADMIN` en `NotificacionServicieImpl.marcarComoLeida(id, user)` y `MediosContactoController`, y agregar `@SoloAdmin` + `AdminAuthorizationInterceptor` en los controladores internos/disparo de notificaciones.
   - Validar firmas `X-Signature: sha256=<hex>` mediante `ValidadorWebhookNotificaciones` (`SENDGRID_WEBHOOK_SECRET` / `TWILIO_WEBHOOK_SECRET`) devolviendo `401` si son inválidas o ausentes, y corregir `@PathVariable("idNotificacion")` en `TwilioWebhookController`.
2. **Defensa en profundidad en `JwtUtils`, GraphQL y RBAC temprano:**
   - Rechazar tokens con `token_type=REFRESH` lanzando `UnsupportedJwtException` (`401`) en `JwtUtils` de `servicio-donaciones`, `servicio-incentivos`, `servicio-logistica` y `servicio-notificaciones`.
   - Aplicar `GraphQlAuthorizationService.requerirPermisoDonante` en `DonacionQueryResolver.donacionEntrante`.
   - Incorporar `@RolesPermitidos` en `AdminAuthorizationInterceptor` de `servicio-donaciones` y anotar `EntidadBeneficiariaController` (`crearEntidad`, `update`) y `NecesidadesMaterialesController` (`registrarNecesidad`, `aumentarCantidad`) con `{"ENTIDAD_BENEFICIARIA", "ADMIN"}` para responder `403` antes de la validación del payload.
3. **Experiencia de acceso denegado/sesión expirada en `frontend` y sanitización en `servicio-autenticacion`:**
   - Propagar un atributo de advertencia de un solo uso (`ATRIBUTO_ADVERTENCIA_LOGIN`) hacia `/login` al redirigir usuarios no autenticados, manejar `?error=oauth2`, e incorporar `SesionExpiradaException` + `SesionExpiradaExceptionHandler` desde `RestClientConfig` únicamente en llamadas autenticadas fuera de `/api/auth/**` (manteniendo el manejo `HttpClientErrorException.Unauthorized` de `AutenticacionServiceImplem`).
   - Sanitizar `handleAllOtherExceptions` en `servicio-autenticacion` registrando el detalle vía SLF4J y devolviendo un mensaje genérico `500`.

### Alternativas Consideradas
1. **Pasar `?requiereLogin=true` en la query string en todas las redirecciones a `/login`:** descartada porque rompería contratos existentes en controladores/tests que esperan `redirect:/login` exacto; el atributo de sesión de un solo uso mantiene el URI `/login` limpio y además evita mensajes obsoletos al recargar.
2. **Interceptar `401` en `/api/auth/**` dentro de `RestClientConfig` con `SesionExpiradaException`:** descartada porque login, registro y cambio de contraseña usan `401` para credenciales actuales inválidas.

### Consecuencias
- **Positivas:** Paridad completa entre el borde (`api-gateway`) y cada microservicio ante llamadas directas (Postman), eliminación de los IDOR en `servicio-notificaciones` y GraphQL, rechazo temprano `403` antes de validación `400`, webhooks autenticados por HMAC-SHA256 y UX clara de advertencia en `/login` para accesos anónimos o sesiones expiradas.
- **Negativas / Trade-offs:** Cualquier consumidor futuro que invoque webhooks de `/api/notificaciones/estados/**` debe firmar el cuerpo con HMAC-SHA256 en `X-Signature`; las llamadas internas REST hacia `servicio-notificaciones` requieren JWT con rol `ADMIN`.

### Referencias
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/dto/Security/JwtAuthenticationFilter.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/Security/AdminAuthorizationInterceptor.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/Security/ValidadorWebhookNotificaciones.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/controllers/NotificacionController.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/controllers/MediosContactoController.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/controllers/webhooks/SengridWebhookController.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/controllers/webhooks/TwilioWebhookController.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/graphql/DonacionQueryResolver.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/security/AdminAuthorizationInterceptor.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/controllers/EntidadBeneficiariaController.java`
- `servicio-autenticacion/src/main/java/com/donatrack/servicioautenticacion/handlers/GlobalExceptionHandler.java`
- `frontend/src/main/java/com/donatrack/frontend/config/RestClientConfig.java`
- `frontend/src/main/java/com/donatrack/frontend/handlers/SesionExpiradaExceptionHandler.java`
- `frontend/src/main/java/com/donatrack/frontend/controllers/AuthController.java`
- `frontend/src/main/resources/templates/auth/login.html`
- `docker-compose.yml`

---

## ADR-028: Suscripción de `servicio-notificaciones` a `usuario.registrado` en RabbitMQ para Persistencia de Contacto y Despacho en Outbox

- **Estado:** Aceptada
- **Fecha:** 2026-11-24
- **Módulos afectados:** `servicio-notificaciones`, `.agents/references/architecture-and-messaging.md`

### Contexto
Al diagnosticar por qué las filas en `outbox_notificacion` registraban invariablemente el mismo destinatario (`lucasarielrodriguez2019@gmail.com`) y por qué `servicio-notificaciones` no almacenaba los correos de los nuevos usuarios registrados, se identificó:
1. `servicio-autenticacion` emite `UsuarioRegistradoEvent(id, email, rol)` al topic exchange `auth.topic` con la routing key `usuario.registrado` tras cada alta exitosa (`POST /api/auth/register`).
2. Mientras que `servicio-donaciones` y `servicio-incentivos` estaban suscriptos a este evento, `servicio-notificaciones` no declaraba `auth.topic` ni disponía de cola o listener para `usuario.registrado`.
3. La entidad JPA `Usuario` en `servicio-notificaciones` no mapea la columna `email` de la tabla compartida `usuario`, delegando la resolución de destinatarios exclusivamente en la tabla `medio_contacto` a través de `GestorContactos.obtenerMedioPrincipal()`.
4. Al no recibir el evento de registro, la tabla `medio_contacto` permanecía vacía para los nuevos usuarios. Cuando posteriormente se disparaba una notificación (asignación, entrega, incentivo), `NotificadorImpl` detectaba `medioPrincipal == null` y guardaba el registro in-app en `notificacion`, pero omitía encolarlo en `outbox_notificacion`.
5. En consecuencia, las únicas notificaciones que ingresaban al Outbox eran las de los usuarios del seed inicial (`seeds/seed-mysql.sql`), cuyos registros en `medio_contacto` tenían asignado dicho email de prueba, provocando que el 100% de los envíos en Outbox tuvieran ese mismo destinatario.

### Decisión
1. **Suscripción Asincrónica a `auth.topic` en `servicio-notificaciones`:**
   - Declarar el bean `TopicExchange` para `auth.topic` (`donatrack.events.auth-exchange`).
   - Declarar la cola durable `notificaciones.usuario.registrado.queue` (`donatrack.events.queues.usuario-registrado`).
   - Declarar el binding con routing key `usuario.registrado` (`donatrack.events.routing-keys.usuario-registrado`).
2. **DTO y Listener de Registro:**
   - Crear el record `UsuarioRegistradoEvent(Long id, String email, String rol)` con `@JsonIgnoreProperties(ignoreUnknown = true)` en `com.donatrack.servicionotificaciones.events`.
   - Incorporar en `NotificacionListener` el método `@RabbitListener(queues = "${donatrack.events.queues.usuario-registrado}")` que delega en `mediosContactoService.sincronizarContactos(id, email, null)`.
   - `sincronizarContactos` asegura la persistencia en `medio_contacto` con `tipo = TipoContacto.EMAIL`, `predeterminado = true` y vínculo al `usuarioCreador`.
3. **Robustez en Modelo de Dominio y Persistencia de Medios:**
   - Proteger `Usuario.getGestorContactos()` para asegurar inicialización perezosa si `@PostLoad` no hubiera intervenido (`initGestorContactos()`).
   - Inyectar `MedioDeContactoJpaRepository` en `MediosContactoServiceImpl` para persistir explícitamente las instancias nuevas o modificadas de `MedioDeContacto`. Esto garantiza que los medios posean ID y estado administrado (managed) en el contexto de persistencia.
   - Mantener la relación `@ManyToOne` en `Notificacion.medioUtilizado` sin cascada `PERSIST` (`CascadeType.PERSIST`), previniendo errores de `detached entity passed to persist` al notificar a usuarios y entidades preexistentes.
4. **Validación Exhaustiva:**
   - Crear `NotificacionListenerTest` cubriendo el happy path de consumo, validación ante payloads nulos/sin ID y aislamiento de excepciones.
   - Crear el test de integración `UsuarioRegistroOutboxIntegrationTest` que comprueba que tras recibir `usuario.registrado`, el email queda persistido en `medio_contacto` y que al notificar al donante se encola en `outbox_notificacion` con su dirección de correo correspondiente.

### Alternativas Consideradas
1. **Llamada REST síncrona desde `servicio-autenticacion` o `frontend` a `/api/notificaciones/usuarios/medios`:** descartada porque violaría el desacoplamiento entre microservicios y la resiliencia requerida por el estándar DonaTrack (los servicios deben sincronizarse asincrónicamente por RabbitMQ).
2. **Mapear directamente la columna `email` en la entidad `Usuario` de `servicio-notificaciones`:** descartada como sustituto porque el dominio de notificaciones modela múltiples canales y prioridades (`MedioDeContacto`: email, teléfono/WhatsApp, predeterminado), siendo `medio_contacto` la fuente de verdad.

### Consecuencias
- **Positivas:** Registro automático y consistente del canal de correo electrónico para cada nuevo usuario, permitiendo el despacho externo vía Transactional Outbox con el email auténtico de la cuenta; desacoplamiento total vía RabbitMQ; cero regresiones en SpotBugs, JaCoCo y Checkstyle.
- **Negativas / Trade-offs:** Introduce un nuevo consumidor concurrente en `servicio-notificaciones` escuchando `auth.topic`.

### Referencias
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/config/RabbitMQConfig.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/events/UsuarioRegistradoEvent.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/events/listeners/NotificacionListener.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/service/impl/MediosContactoServiceImpl.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/repositories/MedioDeContactoJpaRepository.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/domain/Usuario.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/domain/Notificacion.java`
- `servicio-notificaciones/src/test/java/com/donatrack/servicionotificaciones/events/listeners/NotificacionListenerTest.java`
- `servicio-notificaciones/src/test/java/com/donatrack/servicionotificaciones/events/listeners/UsuarioRegistroOutboxIntegrationTest.java`
- `servicio-notificaciones/src/test/java/com/donatrack/servicionotificaciones/services/MedioContactoServiceTest.java`
- `.agents/references/architecture-and-messaging.md`

---

## ADR-029: Notificación Broadcast a Administradores, Sincronización `donacion.devuelta` y Ciclo de Replanificación Logística (Flujo de Error 3)

- **Estado:** Aceptada
- **Fecha:** 2026-11-24
- **Módulos afectados:** `servicio-logistica`, `servicio-notificaciones`, `servicio-donaciones`, `frontend`, `seeds/seed-mysql.sql`

### Contexto
Al auditar end-to-end el **Flujo de Error 3 ("Entrega no satisfactoria en destino logístico")**, se detectaron tres brechas estructurales que impedían cumplir los resultados esperados:
1. **Ausencia de notificación e interfaz para la Persona Administradora:** `NotificacionesClient.notificarFallaEntrega` emitía alertas únicamente para `DONANTE` y `ENTIDAD_BENEFICIARIA`. El enum `TipoUser` excluía a `ADMIN`, `servicio-notificaciones` no exponía consulta de administradores y `frontend` (`NotificacionesController`, `NotificacionesNavbarAdvice`, `layout/base.html`) redirigía a `/forbidden` al rol `ADMIN`.
2. **Desincronización silenciosa de RabbitMQ al regresar al depósito:** `PublicadorService.publicarDonacionEnDeposito` publicaba en `donaciones.topic` con routing key `donacion.vuelta_deposito`, mientras `servicio-donaciones` vincula `sd.donacion.devuelta.queue` a `donacion.devuelta`, provocando descarte silencioso y desincronización entre MongoDB y MySQL.
3. **Ciclo de vida y UI de replanificación incompletos:** `regresarDeposito` pasaba la entrega directamente de `NO_RECIBIDA` a `PENDIENTE` conservando el destino/entidad previos y su presencia en `EntregaDiaria` vieja, mientras `crearEntregaConDonacion` ignoraba asignaciones posteriores si existía el documento previo. Además, el frontend carecía de aviso/botón para confirmar regreso al depósito desde `/chofer/rutas` o `/disponibles`.

### Decisión
1. **Soporte de rol `ADMIN` en Notificaciones e Interfaz Web:**
   - Incorporar `TipoUser.ADMIN` en `servicio-logistica` y `servicio-notificaciones`. En `NotificacionesClient.notificarFallaEntrega`, publicar mensajes enriquecidos (`#id`, destino, motivo y próximo paso) para `DONANTE`, `ENTIDAD_BENEFICIARIA` y `ADMIN` (`idUsuario = null`).
   - En `servicio-notificaciones` (`Usuario`, `UsuarioJpaRepository`, `UsuariosServiceImpl`), resolver el broadcast por rol `ADMIN`/`ADMINISTRADOR` desde `donatrack_db.usuario` y persistir/despachar in-app + Outbox a todos los administradores (incorporando sus `medio_contacto` en `seeds/seed-mysql.sql`).
   - Habilitar `/notificaciones`, la campana global y el punto de no leídas para `ADMIN` y `ENTIDAD_BENEFICIARIA` en `frontend` (`NotificacionesController`, `NotificacionesNavbarAdvice`, `layout/base.html`).
2. **Alineación de Contrato RabbitMQ y Estados en `servicio-logistica`:**
   - Corregir `PublicadorService.publicarDonacionEnDeposito` para emitir exactamente con routing key `donacion.devuelta`.
   - Incorporar el estado `TipoEstado.DEVUELTA_DEPOSITO` en `servicio-logistica` (`NO_RECIBIDA -> DEVUELTA_DEPOSITO -> PENDIENTE`) junto con etiquetas legibles en español en `TipoEstado`/`Estado`, aislando la entrega devuelta de `AsignacionRutasJob` mientras vuelve a estado `EN_DEPOSITO` en `servicio-donaciones`.
   - Actualizar `EntregasServiceImplem.crearEntregaConDonacion` para reactivar a `PENDIENTE` una entrega en `DEVUELTA_DEPOSITO` (o `NO_RECIBIDA`), actualizando destino, coordenadas, bienes y entidad beneficiaria ante una reasignación.
3. **Visibilidad Operativa en Frontend y Consistencia Cross-Servicio:**
   - Agregar `POST /chofer/entregas/{id}/deposito` exclusivo para `ADMIN` en `ChoferController` y exponerlo tanto en paradas `NO_RECIBIDA` de `/chofer/rutas` como en una sección dedicada de entregas fallidas en `/disponibles`.
   - Propagar `justificacion` en `DonacionesAsignadasDto` de `servicio-donaciones` y `frontend` para que la entidad visualice el motivo registrado, unificar el límite de reclamo a 500 caracteres y alinear la paleta `rose` en `/mis-donaciones`.

### Alternativas Consideradas
1. **Consultar por REST desde `servicio-logistica` los IDs de usuarios `ADMIN` en `servicio-autenticacion`:** descartada porque acoplaría síncronamente un flujo asíncrono ante caídas de autenticación; delegar la resolución de administradores por rol en `servicio-notificaciones` sobre su propia tabla `usuario` mantiene la resiliencia y el desacoplamiento por RabbitMQ.
2. **Eliminar físicamente el documento `Entrega` de MongoDB en `regresarDeposito`:** descartada porque borraría la trazabilidad operativa en logística y rompería referencias históricas de `EntregaDiaria`; introducir `DEVUELTA_DEPOSITO` preserva el historial y permite rehidratar la entrega al reasignarla.

### Consecuencias
- **Positivas:** Notificación efectiva a los tres actores exigidos (Entidad Beneficiaria, Donante y Administrador), sincronización confiable de regreso al depósito entre MongoDB y MySQL vía `donacion.devuelta`, replanificación limpia ante nuevas asignaciones sin datos residuales y mensajes de error/UI consistentes.
- **Negativas / Trade-offs:** La tabla `usuario` de `servicio-notificaciones` asume lectura de la columna `rol` compartida en `donatrack_db` (nullable en JPA para compatibilidad con tests H2).

### Referencias
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/domain/entregas/estados/TipoEstado.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/domain/entregas/estados/Estados.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/EntregasServiceImplem.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/PublicadorService.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/clients/NotificacionesClient.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/service/impl/UsuariosServiceImpl.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/dtos/entidadesBeneficiarias/DonacionesAsignadasDto.java`
- `frontend/src/main/java/com/donatrack/frontend/controllers/ChoferController.java`
- `frontend/src/main/java/com/donatrack/frontend/controllers/NotificacionesController.java`
- `frontend/src/main/resources/templates/chofer/rutas.html`
- `frontend/src/main/resources/templates/donaciones/disponibles.html`
- `seeds/seed-mysql.sql`

---

## ADR-030: Unificación de Persistencia Relacional en `donatrack_db` y Aislamiento de Tabla `donante_incentivo`

- **Estado:** Aceptada
- **Fecha:** 2026-11-24
- **Módulos afectados:** `servicio-incentivos`, `docker-compose.yml`, `seeds/seed-mysql.sql`, `AGENTS.md`, `seeds/README.md`, `.agents/`

### Contexto
Originalmente `servicio-autenticacion`, `servicio-donaciones` y `servicio-notificaciones` compartían la base relacional `donatrack_db` en MySQL 8, mientras que `servicio-incentivos` utilizaba una base separada (`donatrack_servicio-incentivos`, y puerto local `3307` en `application.properties`).

Al unificar todos los servicios relacionales sobre una única base `donatrack_db` (manteniendo la persistencia políglota con MongoDB en `servicio-logistica` y Redis en `api-gateway`), se detectó una colisión directa de nombres físicos de tabla:
1. Tanto `servicio-donaciones` (`Donante`) como `servicio-incentivos` (`Donante`) mapeaban `@Table(name = "donante")`.
2. Ambas entidades tienen esquemas y ciclos de vida incompatibles: en `servicio-donaciones`, `nombre` almacena solo el nombre de pila (nullable en altas iniciales sin CSV) y se administran datos filiatorios/geográficos; en `servicio-incentivos`, `nombre` almacena el nombre legible completo o razón social (`NOT NULL`), más columnas de gamificación (`comienzo_racha`, `id_categoria`, `id_mision_actual`, `insignias_visibles` booleano primitivo).
3. Compartir la tabla `donante` provocaría race conditions ante el evento `usuario.registrado` (donde `donanteRepository.existe(id)` haría que `servicio-incentivos` omita asignar categoría inicial y primera misión si `servicio-donaciones` insertó primero), sobreescritura silenciosa de `nombre` ante `donante.actualizado` y fallos de integridad referencial.
4. Ninguna de las otras 6 tablas de `servicio-incentivos` (`categoria_donante`, `insignia`, `mision`, `donacion`, `ranking`, `ranking_item`) ni sus nombres de constraints colisionan con las tablas de `donatrack_db`.

### Decisión
1. **Unificar el datasource relacional en `donatrack_db`:** actualizar `SPRING_DATASOURCE_URL` en `docker-compose.yml` y `spring.datasource.url` en `servicio-incentivos/src/main/resources/application.properties` para apuntar a `donatrack_db` (puerto `3306`, zona horaria `America/Argentina/Buenos_Aires` acorde a ADR-019).
2. **Aislar la entidad `Donante` de Incentivos en tabla propia (`donante_incentivo`):** cambiar `@Table(name = "donante")` a `@Table(name = "donante_incentivo")` en `com.donatrack.servicioincentivos.domain.donante.Donante`, preservando intactos el nombre de entidad JPQL (`Donante`), los contratos REST y la sincronización asincrónica por RabbitMQ (`usuario.registrado` y `donante.actualizado`).
3. **Consolidar el seed SQL:** eliminar la creación de `donatrack_servicio-incentivos` en `seeds/seed-mysql.sql` e integrar sus 7 tablas dentro de `donatrack_db` usando `donante_incentivo` y actualizando la FK `fk_donacion_incentivos_donante`.
4. **Cobertura de regresión:** verificar mediante consulta nativa en `InsigniaUrlPublicacionJpaTest` que Hibernate persiste y consulta efectivamente sobre `donante_incentivo`.

### Alternativas Consideradas
1. **Compartir la tabla `donante` entre `servicio-donaciones` y `servicio-incentivos`:** descartada por acoplamiento de esquemas, colisión semántica en `nombre`, conflictos de nulabilidad (`insignias_visibles` / `nombre`) y omisión de asignación de misión/categoría inicial ante `usuario.registrado`.
2. **Mantener dos bases MySQL separadas (`donatrack_db` y `donatrack_servicio-incentivos`):** descartada a pedido de unificación operativa sobre una única base relacional compartida para todos los servicios MySQL (simplificando despliegue cloud y operación).
3. **Renombrar todas las tablas de `servicio-incentivos` con prefijo `inc_`:** descartada por innecesaria al no existir otras colisiones de tablas ni de restricciones, minimizando el impacto sobre el esquema y seeds existentes.

### Consecuencias
- **Positivas:** Todos los microservicios relacionales operan sobre una única base `donatrack_db` sin colisiones ni acoplamiento entre modelos de dominio; se corrige además la inconsistencia histórica del puerto local `3307` y timezone `UTC` en `servicio-incentivos`; los despliegues en proveedores cloud con una sola base MySQL funcionan sin adaptación extra.
- **Negativas / Trade-offs:** Entornos Docker ya inicializados previamente deben recargar `seeds/seed-mysql.sql` (o recrear el volumen `mysql_data`) para crear las tablas de incentivos dentro de `donatrack_db`.

### Referencias
- `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/domain/donante/Donante.java`
- `servicio-incentivos/src/main/resources/application.properties`
- `servicio-incentivos/src/test/java/com/donatrack/servicioincentivos/services/InsigniaUrlPublicacionJpaTest.java`
- `docker-compose.yml`
- `seeds/seed-mysql.sql`
- `seeds/README.md`
- `AGENTS.md`
- `.agents/references/architecture-and-messaging.md`
- `.agents/skills/docker-verify/SKILL.md`

---

## ADR-031: Degradación Explícita en Frontend, Preservación de Ruta Original en Fallbacks y Convergencia Ágil en Gateway/Eureka (Flujo de Resiliencia)

- **Estado:** Aceptada
- **Fecha:** 2026-11-24
- **Módulos afectados:** `api-gateway`, `service-registry`, `frontend`

### Contexto
Durante la auditoría end-to-end del **Flujo de Resiliencia** (inyección de caída deliberada en `servicio-notificaciones` y en `servicio-incentivos`), se comprobó que la operatividad principal (alta de donaciones, confirmación de recepción con fotografía) y la recuperación asíncrona vía RabbitMQ funcionaban sin errores HTTP `500` ni pérdida de datos, pero surgieron brechas en la experiencia de degradación controlada y en el contrato/convergencia del borde:
1. **Degradación silenciosa y estados engañosos en interfaz web:** `NotificacionesServiceImplem.obtenerNotificaciones` tragaba las excepciones `RestClientException` devolviendo `List.of()`, haciendo que `/notificaciones` y `/entidad/notificaciones` mostraran estados vacíos falsos sin informar la indisponibilidad; además duplicaba llamadas `POST`+`GET` y `EntidadesBeneficiariasController.verNotificaciones` consultaba dos veces por render. En `servicio-incentivos` caído, `/donantes/{id}` continuaba mostrando tarjetas en `0` y gráfico vacío debajo de la alerta, `/mis-incentivos` mostraba solapas con mensajes vacíos de dominio y `/rankings` dejaba habilitado `"Calcular ranking del mes"`.
2. **Fuga de ruta interna en Circuit Breaker abierto:** Cuando Resilience4j abría el circuito en `api-gateway` (`CallNotPermittedException`), `GATEWAY_ORIGINAL_REQUEST_URL_ATTR` aún no estaba poblado y `FallbackController` devolvía `"path": "/fallback/servicio-*"` en el JSON `503`.
3. **Convergencia lenta tras recuperación del microservicio:** Los intervalos por defecto de Eureka (`30s`) y cache de LoadBalancer (`35s`) retrasaban entre `40s` y `46s` la reanudación de tráfico `200 OK` en `api-gateway` luego de que el servicio recuperado pasaba `/api/health`.

### Decisión
1. **Contrato explícito de indisponibilidad en notificaciones (`frontend`):**
   - `NotificacionesServiceImplem.obtenerNotificaciones` realiza una única petición `GET /api/notificaciones/{id}` y lanza `BackendNoDisponibleException` ante fallas de conectividad o 5xx/503; únicamente `tieneNotificacionesSinLeer` (`NotificacionesNavbarAdvice`) y `cargarNotificaciones` capturan esa excepción para degradar silenciosamente la campana del navbar sin afectar otras pantallas.
   - `NotificacionesController.verNotificaciones` y `EntidadesBeneficiariasController.verNotificaciones` capturan `BackendNoDisponibleException | RestClientException`, consultan una sola vez por carga, muestran banner ámbar explícito (`errorServicio`), ocultan los empty states de dominio y ofrecen un enlace `"Reintentar"`.
2. **Coherencia visual en degradación de incentivos (`frontend`):**
   - `donantes/perfil.html` oculta las tarjetas KPI en `0` y el bloque `tabla-actividad` cuando `metricasDisponibles == false`, alineándose con `donantes/mi-impacto.html`.
   - `incentivos/mis-incentivos.html` oculta las solapas de empty states cuando `servicioNoDisponible == true` y muestra un card de pausa temporal con botón `"Reintentar"`.
   - `ranking/ranking.html` deshabilita `"Calcular ranking del mes"` cuando `servicioNoDisponible == true`.
3. **Preservación de ruta externa y convergencia ágil (`api-gateway`, `service-registry`):**
   - Incorporar `FiltroRutaOriginalGateway` (`Ordered.HIGHEST_PRECEDENCE`) para registrar `donatrack.gateway.rutaOriginal` antes del filtro `CircuitBreaker`, y consultarlo primero en `FallbackController.resolverRutaOriginal` ignorando URIs `/fallback/**`.
   - Ajustar el refresco de registro/balanceo a `5s` (`eureka.client.registry-fetch-interval-seconds=5`, `spring.cloud.loadbalancer.cache.ttl=5s`, `eureka.server.response-cache-update-interval-ms=5000`, `eureka.server.eviction-interval-timer-in-ms=5000`) y `wait-duration-in-open-state-seconds=10` en `api-gateway`.

### Alternativas Consideradas
1. **Cachear respuestas antiguas de notificaciones/incentivos en Redis o `HttpSession` durante la caída:** descartada para evitar mostrar saldos/misiones/notificaciones potencialmente obsoletos o inconsistentes con escrituras recientes, priorizando transparencia explícita de indisponibilidad temporal y recuperación automática al volver el servicio.
2. **Capturar la ruta original únicamente en `ManejadorErroresGateway`:** descartada porque los fallbacks con `fallbackUri=forward:/fallback/{servicio}` se despachan por `FallbackController` sin pasar por `ErrorWebExceptionHandler`.

### Consecuencias
- **Positivas:** Experiencia de degradación coherente y honesta en todas las vistas dependientes de servicios accesorios, menos tráfico fallido contra el gateway, respuestas `503` consistentes con el contrato público en modo `CLOSED` y `OPEN`, y convergencia de recuperación reducida tras el arranque del contenedor.
- **Negativas / Trade-offs:** Mayor frecuencia de polling (`5s`) entre `api-gateway` y `service-registry` (despreciable para la escala de 6 microservicios del monorepo) y ausencia de caché histórica en notificaciones/incentivos mientras el servicio está apagado.

### Referencias
- `api-gateway/src/main/java/com/donatrack/apigateway/resilience/FiltroRutaOriginalGateway.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/resilience/FallbackController.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/resilience/PropiedadesResilienciaGateway.java`
- `api-gateway/src/main/resources/application.properties`
- `service-registry/src/main/resources/application.properties`
- `frontend/src/main/java/com/donatrack/frontend/services/implems/NotificacionesServiceImplem.java`
- `frontend/src/main/java/com/donatrack/frontend/controllers/NotificacionesController.java`
- `frontend/src/main/java/com/donatrack/frontend/controllers/EntidadesBeneficiariasController.java`
- `frontend/src/main/resources/templates/notificaciones/notificaciones.html`
- `frontend/src/main/resources/templates/entidadBeneficiaria/fragments/tarjeta-notificacion.html`
- `frontend/src/main/resources/templates/donantes/perfil.html`
- `frontend/src/main/resources/templates/incentivos/mis-incentivos.html`
- `frontend/src/main/resources/templates/ranking/ranking.html`

---

## ADR-032: Arquitectura de Despliegue Multi-Cloud Gratuita (Docker Compose + Caddy y Servicios Gestionados Always Free)

- **Estado:** Aceptada
- **Fecha:** 2026-11-24
- **Módulos afectados:** `docker-compose.cloud.yml`, `deploy/`, `frontend`, `api-gateway`, `servicio-autenticacion`, `servicio-donaciones`, `servicio-incentivos`, `servicio-logistica`, `servicio-notificaciones`, `script-camiones`

### Contexto
Se requiere desplegar la arquitectura completa de DonaTrack en la nube a costo cero (`USD 0`) y **sin tarjeta de crédito**, manteniendo intactos todos los requerimientos funcionales y no funcionales de la Entrega Final (gRPC-Web + H2C en tiempo real, Eureka Service Discovery, Rate Limiting en Redis, mensajería RabbitMQ/AMQP, difusión social en n8n, observabilidad OTLP, autorestart y aislamiento de red productivo definido en ADR-004).

Al analizar las restricciones reales del sistema y de los planes gratuitos vigentes se detectó:
1. Los 8 servicios Java 21 con agente OpenTelemetry consumen ~3.2–4.5 GB de RAM en conjunto; sumar las bases de datos, el broker y el stack local de observabilidad lleva el consumo a ~6–8 GB.
2. `servicio-logistica` expone simultáneamente REST (`:8083`) y gRPC cleartext H2C (`:9090`) sobre la red privada de Eureka, lo que es incompatible con PaaS gratuitos por contenedor (Render/Koyeb/Railway/Cloud Run), que exponen un único puerto HTTPS, carecen de red privada en el tier gratuito o duermen contenedores con *cold starts* que disparan los Circuit Breakers y timeouts de `api-gateway` y `frontend`.
3. Un clúster gestionado de Kubernetes (AKS) agota rápidamente el crédito académico de USD 100 por costos fijos de LoadBalancer público y múltiples nodos, y un k3s mono-nodo añade ~500–800 MB de overhead y complejidad operativa sin aportar alta disponibilidad real.
4. `frontend`, `api-gateway`, los microservicios JPA/Mongo/AMQP y `script-camiones` requerían parametrización adicional para operar detrás de un reverse proxy HTTPS (`X-Forwarded-Proto`, `DONATRACK_GATEWAY_URL`, cookies seguras, credenciales OAuth2 externas, pools HikariCP acotados y conexión `amqps://` con TLS).

### Decisión
1. **Topología Multi-Cloud Híbrida (VM Linux única + Servicios Gestionados Always Free sin tarjeta):**
   - **Cómputo (`docker-compose.cloud.yml` sobre VM Ubuntu 24.04 en Azure for Students):** aloja exclusivamente `caddy` (reverse proxy con TLS automático Let's Encrypt en puertos `80`/`443`), los 8 microservicios Java con memoria acotada (`-Xms`/`-Xmx` y `mem_limit`), `n8n` interno (`127.0.0.1:5678`, accesible solo por túnel SSH), un `otel-collector` liviano (`deploy/otel-collector-cloud.yaml`), `autoheal` y `script-camiones` bajo perfil `simulador`. Todos los puertos internos (`8080`–`8086`, `8761`, `9090`) quedan cerrados al exterior (`expose:` en red `donatrack-internal`, cumpliendo ADR-004).
   - **Persistencia, Mensajería, Storage y Observabilidad externos Always Free (sin tarjeta):**
     - MySQL 8 (`donatrack_db`): **TiDB Cloud Starter** (5 GiB, TLS `VERIFY_IDENTITY`, HikariCP acotado a 4 conexiones por servicio).
     - MongoDB (`ServicioLogisticaDB`): **MongoDB Atlas M0** (512 MB, `mongodb+srv://`).
     - Redis (Rate Limiting): **Redis Cloud Free** (30 MB, sin tope mensual de comandos) o Upstash vía `SPRING_DATA_REDIS_URL`.
     - Broker AMQP 0-9-1: **CloudAMQP Loyal Lemming (LavinMQ Free)** (40 conexiones, 2M msgs/mes, `amqps://` vía `SPRING_RABBITMQ_ADDRESSES`).
     - Object Storage + CDN: **Supabase Storage** (ADR-021, ya desplegado).
     - Observabilidad (métricas, trazas y logs): **Grafana Cloud Free** (OTLP nativo vía `basicauth/grafana_cloud` + `otlphttp/grafana_cloud` en `otel-collector`).
2. **Adaptaciones retrocompatibles en el código de aplicación:**
   - Habilitar `server.forward-headers-strategy=framework` en `frontend` y `api-gateway`, cookies de sesión `HttpOnly`/`SameSite=Lax` con `SESSION_COOKIE_SECURE=true` en cloud, y parametrización de credenciales OAuth2 (Google/GitHub) en `frontend` y `servicio-autenticacion`.
   - Exponer `api.public-gateway-url` (`PUBLIC_GATEWAY_URL`) desde `NavegacionNavbarAdvice` e inyectar `window.DONATRACK_GATEWAY_URL` en `layout/base.html` para que `grpc-camiones-client.js` conecte por HTTPS al mismo origen (`https://${DOMAIN}`) sin abrir el puerto `8086`, con `flush_interval -1` en `deploy/Caddyfile` para streaming gRPC-Web sin buffering.
   - Incorporar soporte opcional de `RABBIT_URI` (`amqp://`/`amqps://`) con redacción segura de credenciales en logs dentro de `script-camiones` (`Configuracion` y `RabbitCoordenadaPublisher`), y parametrizar propiedades JDBC/Mongo/AMQP/Redis en los microservicios preservando todos los defaults locales.
3. **Automatización operativa y CD:** incorporar `deploy/scripts/setup-vm-ubuntu.sh` (Docker, swap 4 GB, UFW `22/80/443`), `deploy/scripts/seed-cloud.sh` (carga TLS con CA bundle de `seed-mysql.sql` en TiDB Cloud y `seed-mongo.js` en Atlas), `deploy/scripts/redeploy.sh` (redeploy selectivo o completo con `--no-pull` o `git pull`), el workflow `.github/workflows/deploy-cloud.yml` (CD bajo demanda `workflow_dispatch` con acciones `deploy`/`stop`/`start`/`restart`/`status`/`logs` sobre todo el stack o un servicio puntual), `deploy/cloud.env.example` y la guía completa `deploy/DEPLOY-CLOUD.md`.

### Alternativas Consideradas
1. **Kubernetes gestionado (AKS) o k3s mono-nodo:** descartada como sobreingeniería para el alcance y presupuesto cero; AKS consume el crédito estudiantil en pocas semanas por LoadBalancer y nodos múltiples, mientras que k3s en una sola VM suma consumo de RAM y complejidad de Ingress gRPC-Web sin ofrecer HA real.
2. **Desplegar cada microservicio en un PaaS gratuito (Render, Koyeb, Railway, Cloud Run):** descartada por incompatibilidad con doble puerto HTTP + gRPC H2C en `servicio-logistica`, ausencia de red privada para Eureka, límites de RAM (512 MB) y *cold starts* incompatibles con los timeouts y consumidores AMQP continuos.
3. **Alojar toda la persistencia y observabilidad localmente dentro de la misma VM de Azure:** descartada como opción principal porque duplica el consumo de RAM (~7–8 GB) exigiendo una VM más costosa y desaprovechando los tiers *Always Free* multi-cloud.

### Consecuencias
- **Positivas:** Costo operativo USD 0 sin tarjeta de crédito; arquitectura multi-cloud real que mantiene intactos Eureka, gRPC-Web→H2C, RabbitMQ, n8n, autoheal y OTLP; HTTPS automático con Let's Encrypt y cero puertos internos expuestos; entorno local (`docker-compose.yml`) 100% intacto sin regresiones.
- **Negativas / Trade-offs:** La disponibilidad del cómputo depende de una única VM (mitigado por `autoheal`, `restart: unless-stopped` y estado desacoplado en servicios managed externos); al usar CloudAMQP Free no se dispone del endpoint Prometheus `:15692/metrics/per-object` que sí existe en RabbitMQ local; la primera ejecución de TiDB Cloud mantiene `JPA_DDL_AUTO=update` para crear `outbox_notificacion`.

### Referencias
- `docker-compose.cloud.yml`
- `deploy/Caddyfile`
- `deploy/otel-cloud.env`
- `deploy/otel-collector-cloud.yaml`
- `deploy/cloud.env.example`
- `deploy/scripts/setup-vm-ubuntu.sh`
- `deploy/scripts/seed-cloud.sh`
- `deploy/scripts/redeploy.sh`
- `deploy/DEPLOY-CLOUD.md`
- `.github/workflows/deploy-cloud.yml`
- `frontend/src/main/java/com/donatrack/frontend/controllers/NavegacionNavbarAdvice.java`
- `frontend/src/main/resources/templates/layout/base.html`
- `frontend/src/main/resources/application.properties`
- `api-gateway/src/main/resources/application.properties`
- `script-camiones/src/main/java/com/donatrack/scriptcamiones/config/Configuracion.java`
- `script-camiones/src/main/java/com/donatrack/scriptcamiones/publicador/RabbitCoordenadaPublisher.java`


---

## ADR-033: Ejecución Asincrónica del Batch de Asignación de Donaciones (202 Accepted)

- **Estado:** Aceptado
- **Fecha:** 2026-11-25
- **Módulos afectados:** `servicio-donaciones`, `frontend`

### Contexto
El endpoint `POST /api/ranking/ejecucion` (y su alias `/api/rankings/ejecucion`) en `RankingNecesidadesController` invocaba de manera sincrónica y bloqueante `AsignacionDonacionesJob.ejecutar()`, devolviendo `200 OK` con `BatchJobResult` recién al concluir el cálculo completo de matchmaking sobre todas las donaciones `EN_DEPOSITO` y entidades beneficiarias. En escenarios con alto volumen de donaciones/necesidades, la ejecución sincrónica puede exceder el timeout del `RestClient` en `frontend` (`readTimeout=5s`) o disparar el `CircuitBreaker` en `api-gateway`, degradando la experiencia del administrador.

### Decisión
1. **Desacoplamiento asíncrono vía `@Async` y guarda atómica anti-spam en `servicio-donaciones`:**
   - Exponer `estaEjecutando()`, `intentarReservarEjecucion()`, `liberarReserva()` y `ejecutarReservado()` en `AsignacionDonacionesJob` sobre su `AtomicBoolean ejecutando`, conservando `ejecutar()` sincrónico para el cron nocturno en `BatchScheduler`.
   - Incorporar `AsignacionAsyncDispatcher` (`@Async`) y `ejecutarAsignacionAsync()` en `RankingNecesidadesService` / `RankingNecesidadesServiceImplem`: antes de encolar en `@Async`, el hilo HTTP verifica `estaEjecutando()` y realiza la reserva atómica `compareAndSet(false, true)`, evitando que múltiples peticiones concurrentes o repetidas ("spam") se acumulen en la cola del executor y re-ejecuten el batch tras finalizar la primera corrida.
   - En `RankingNecesidadesController.ejecutarAsignacion()` (`@SoloAdmin`): si `ejecutarAsignacionAsync()` retorna `true`, responder **HTTP 202 Accepted** con `AsignacionAceptadaDto("Solicitud de asignación de necesidades aceptada para procesamiento asíncrono", "ACEPTADA")`; si retorna `false` (ya hay una ejecución en curso), responder **HTTP 409 Conflict** con `AsignacionAceptadaDto("Ya se encuentra una instancia de asignación de necesidades en ejecución.", "EN_EJECUCION")`.
2. **Adaptación del contrato y feedback en `frontend`:**
   - Actualizar `DonacionService.ejecutarAsignacion()` y `DonacionServiceImplem.ejecutarAsignacion()` a retorno `void` consumiendo la respuesta `202 Accepted` con `.toBodilessEntity()` (en paridad con `CamionesServiceImplem.planificarRutas()` definido en ADR-012) y eliminar el DTO sincrónico `BatchJobResultDto`.
   - En `DonacionesController.ejecutarAsignacion()`, ante `202 Accepted` notificar mediante `mensajeExito` `"La solicitud de asignación de necesidades fue aceptada y se está procesando en segundo plano."` (sin exponer códigos HTTP ni marcar `matchmakingRecienEjecutado` prematuramente), y capturar `HttpClientErrorException.Conflict` (`409`) para mostrar en `mensajeError` que ya existe una ejecución en curso.

### Alternativas Consideradas
1. **Usar `CompletableFuture.runAsync(...)` sobre `ForkJoinPool.commonPool()` (como `EntregasServiceImplem`):** descartada porque `servicio-donaciones` ya habilita `@EnableAsync` y dispone del `ThreadPoolTaskScheduler` (`batch-job-*`) con apagado ordenado configurado.
2. **Mantener ejecución sincrónica con timeouts extendidos:** descartada porque bloquea hilos HTTP y acopla la disponibilidad del navegador/gateway a la duración del algoritmo batch.
3. **Responder `202` incondicional delegando la exclusión únicamente al hilo `@Async`:** descartada porque ante ráfagas de clics las solicitudes excedentes quedan encoladas en el pool y disparan re-ejecuciones sucesivas apenas termina la primera instancia.

### Consecuencias
- **Positivas:** Respuesta inmediata `202 Accepted` resistente a timeouts de Gateway/Frontend; paridad arquitectónica con ADR-012; garantía estricta de única instancia activa sin encolamiento por spam (`409 Conflict` *fail-fast*) y control RBAC estricto (`401`/`403`) intacto.
- **Negativas / Trade-offs:** Al redirigir inmediatamente tras la aceptación, los rankings recién calculados pueden demorar unos instantes en reflejarse en la vista hasta que el job finalice en segundo plano.

### Referencias
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/batch/AsignacionDonacionesJob.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/batch/AsignacionAsyncDispatcher.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/dtos/asignacionDonaciones/AsignacionAceptadaDto.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/RankingNecesidadesService.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/implem/RankingNecesidadesServiceImplem.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/controllers/RankingNecesidadesController.java`
- `frontend/src/main/java/com/donatrack/frontend/services/DonacionService.java`
- `frontend/src/main/java/com/donatrack/frontend/services/implems/DonacionServiceImplem.java`
- `frontend/src/main/java/com/donatrack/frontend/controllers/DonacionesController.java`

---

## ADR-034: Aislamiento de Pool de Conexiones, Inserción Multi-Fila para CSV Masivo y Reintento Acotado en Perfil

- **Estado:** Aceptada
- **Fecha:** 2026-11-25
- **Módulos afectados:** `docker-compose.cloud.yml`, `api-gateway`, `frontend`, `servicio-donaciones`, `servicio-autenticacion`, `servicio-notificaciones`

### Contexto
Durante la auditoría end-to-end del **Flujo Principal 1 (Migración masiva CSV >10.000 filas y primer acceso)** en el despliegue multi-cloud (`TiDB Cloud` + `CloudAMQP`), se observaron dos oportunidades de mejora bajo carga concurrente (hallazgos `H-01` y `H-02`):
1. **`H-01` (Resiliencia en consultas de lectura bajo carga):** con el pool HikariCP acotado a 4 conexiones por servicio y consumidores RabbitMQ (`concurrency=4-8`) activos durante el procesamiento de 20.000 filas, las peticiones HTTP/GraphQL hacia `servicio-donaciones` compitieron por conexiones JDBC, provocando un fallback transitorio `503` en `/graphql` y un fallo en la lectura inicial de `/api/donantes/me` en `/mi-impacto` (mostrando temporalmente el email en lugar del nombre hasta recargar). Asimismo, `api-gateway` mantenía timeouts de `10s` frente al `readTimeout` de `15s` en `RestClientConfig`.
2. **`H-02` (Velocidad de staging y drenaje en carga masiva):** `DonantePendiente` utiliza `GenerationType.IDENTITY`, por lo que Hibernate desactiva el batching JDBC de `saveAll(...)` y ejecuta `INSERT` individuales secuenciales contra TiDB Cloud (~10 min para 19.985 filas). Además, `prefetch=50` y `concurrency=4-8` en `servicio-autenticacion` limitaban el ritmo de drenaje posterior en `auth.topic`, sin informar explícitamente al administrador en `/donantes` que la incorporación continúa progresivamente en segundo plano.

### Decisión
1. **Aislamiento de pool HikariCP y alineación de timeouts (`H-01`):**
   - Ampliar en `docker-compose.cloud.yml` los valores por defecto de HikariCP en `x-mysql-env` a `MYSQL_MAX_POOL_SIZE=12` y `MYSQL_MIN_IDLE=2`, manteniendo la concurrencia del listener `usuario.registrado` en `servicio-donaciones` acotada a `4-6` para reservar al menos 6 conexiones libres para peticiones HTTP/GraphQL interactivas.
   - Alinear en `api-gateway/src/main/resources/application.properties` tanto `gateway.resilience.timeout-seconds` (`15`) como `spring.cloud.gateway.httpclient.response-timeout` (`15s`) con el `readTimeout` (`15s`) de `RestClientConfig`.
   - Incorporar en `DonanteServiceImplem.obtenerMiPerfil()` (`frontend`) un reintento acotado (máximo 2 intentos, pausa de `150 ms`) exclusivamente ante fallos `5xx` o de transporte/timeout, sin reintentar errores `4xx` ni `SesionExpiradaException`.
   - Explicitar en el mensaje flash de `DonanteController.importarDonantes(...)` que los donantes se incorporan progresivamente en segundo plano.
2. **Inserción multi-fila en sublotes y ajuste de concurrencia AMQP (`H-02`):**
   - En `servicio-donaciones` (`DonanteServiceImplem`), separar las inserciones nuevas de `DonantePendiente` (`id == null`) para persistirlas vía `JdbcTemplate` con `INSERT ... VALUES (...), ...` parametrizado en sublotes de hasta `250` filas (`TAMANO_SUBLOTE_INSERT`), reduciendo decenas de miles de round-trips a TiDB Cloud sin depender de `rewriteBatchedStatements` en el JDBC URL.
   - Elevar `spring.rabbitmq.listener.simple.prefetch` a `100` en `servicio-donaciones`, `servicio-autenticacion` y `servicio-notificaciones`, y ajustar la concurrencia de `usuario.crear` en `servicio-autenticacion` a `6-10` (acotada por el pool HikariCP de 12).

### Alternativas Consideradas
1. **Cambiar la estrategia de PK de `DonantePendiente` a `SEQUENCE` / `TABLE` en Hibernate:** descartada porque requiere alterar la definición SQL de `seeds/seed-mysql.sql` y tablas existentes en TiDB Cloud.
2. **Depender únicamente de `rewriteBatchedStatements=true` en la cadena JDBC:** descartada porque la configuración de conexión en producción reside en variables de entorno externas (`.env.cloud`), mientras que el `INSERT` multi-fila parametrizado garantiza un único round-trip por sublote independientemente de los flags del driver.
3. **Reintentos múltiples con backoff largo en el frontend:** descartada para no bloquear hilos del servlet ni propagar latencia percibida al usuario ante una caída real del servicio.

### Consecuencias
- **Positivas:** Se preserva capacidad JDBC para `/graphql` y `/api/donantes/me` aun durante importaciones masivas; el primer ingreso a `/mi-impacto` tolera picos transitorios `5xx` sin degradar el saludo; la fase de staging de `donante_pendiente` reduce drásticamente el número de round-trips SQL y el consumidor de `usuario.crear` aprovecha mejor la concurrencia sin saturar HikariCP.
- **Negativas / Trade-offs:** La creación de usuarios y donantes sigue siendo eventualmente consistente tras el retorno `202 Accepted`; el tamaño de sublote de `250` filas (`2.750` parámetros por sentencia) debe mantenerse muy por debajo del límite de placeholders (`65.535`) de MySQL/TiDB.

### Referencias
- `docker-compose.cloud.yml`
- `api-gateway/src/main/resources/application.properties`
- `frontend/src/main/java/com/donatrack/frontend/services/implems/DonanteServiceImplem.java`
- `frontend/src/main/java/com/donatrack/frontend/controllers/DonanteController.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/implem/DonanteServiceImplem.java`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/events/listeners/RabbitMQEventListener.java`
- `servicio-autenticacion/src/main/java/com/donatrack/servicioautenticacion/events/listeners/RabbitMQEventListener.java`
- `servicio-notificaciones/src/main/resources/application.properties`


---

## ADR-035: Deduplicación de Entregas en Planificación de Rutas y Control de Solicitudes en Vuelo (`servicio-logistica`)

- **Estado:** Aceptada
- **Fecha:** 2026-11-25
- **Módulos afectados:** `servicio-logistica`

### Contexto
En `servicio-logistica`, el flujo de planificación asincrónica (`AsignacionRutasJob` → `RoutingApiClient` → webhook `/api/webhook/rutas` → `RutaInboxWorker` → `RutasServiceImpl`) presentaba duplicidad de entregas asignadas a múltiples camiones:
1. **`Entrega` en `PENDIENTE` ya incluida en una `EntregaDiaria` activa:** `RutasServiceImpl.gestionarRutasExitosas` persistía una nueva `EntregaDiaria` sin cambiar el estado de la `Entrega` en MongoDB (que recién pasa a `EN_TRASLADO` cuando el chofer inicia el recorrido en `empezarTraslado`). En consecuencia, entregas ya planificadas (incluida la entrega `#4` de `seeds/seed-mongo.js`) volvían a ser seleccionadas por `AsignacionRutasJob` y reasignadas a otro camión.
2. **Ventana asincrónica sin bloqueo por entrega en vuelo:** `AsignacionRutasJob.ejecutando` liberaba su lock apenas el proveedor devolvía `202 Accepted` (`PENDING`), antes de recibir el webhook. Disparo manual repetido o coincidencia con `BatchScheduler` generaba múltiples `requestId` distintos con las mismas entregas, eludiendo la idempotencia por `requestId` de `RutaInboxServiceImpl`.
3. **Ausencia de deduplicación al persistir rutas y trazabilidad de replanificación:** `RutasServiceImpl` guardaba cada `RutaDto` sin validar si las paradas ya pertenecían a una `EntregaDiaria` activa ni omitir rutas vacías; a su vez, `crearEntregaConDonacion` reactivaba entregas `DEVUELTA_DEPOSITO`/`NO_RECIBIDA` a `PENDIENTE` dejando la referencia activa en la `EntregaDiaria` histórica previa.

### Decisión
1. **Exclusión de entregas en rutas activas (`EntregaDiaria` / `Parada`):**
   - Incorporar `replanificada` en `Parada` y helpers compartidos en `EntregaDiaria` (`esParadaActiva`, `tieneEntregasActivas`, `extraerEntregaIdsActivos`) para identificar las entregas que ya integran una `EntregaDiaria` no finalizada (`PENDIENTE` o `EN_TRASLADO` con `!replanificada`).
   - En `EntregasServiceImplem.crearEntregaConDonacion`, al reactivar una entrega desde `NO_RECIBIDA` o `DEVUELTA_DEPOSITO`, marcar sus paradas previas como `replanificada = true` (preservando la trazabilidad histórica en `EntregaDiaria`, evitando que la ruta anterior la bloquee o pueda reiniciarla en `empezarTraslado`, y exponiéndola como `DEVUELTA_DEPOSITO` en el panel histórico).
2. **Seguimiento de entregas en vuelo durante la planificación asincrónica (`EstadoRutasService`):**
   - Ampliar `EstadoRutasService` y `EstadoRutasServiceImplem` para registrar los `entregaId` asociados a cada `requestId` no terminal (`PENDING`) con TTL de seguridad de 15 minutos, liberándolos al pasar a `COMPLETED` o `FAILED`.
   - `AsignacionRutasJob` filtra tanto las entregas presentes en `EntregaDiaria.extraerEntregaIdsActivos(...)` como las retenidas en `estadoRutasService.obtenerEntregasEnPlanificacionPendiente()`, conservando la disponibilidad completa de todos los camiones para asignar rutas con entregas nuevas.
3. **Deduplicación defensiva en `RutasServiceImpl`:**
   - Sincronizar `gestionarRutasExitosas` / `gestionarRutasErroneas`, filtrar paradas cuya `Entrega` ya figure en una ruta activa (o en otra ruta del mismo webhook) o no esté en estado `PENDIENTE`, omitir `EntregaDiaria` sin paradas válidas y publicar `donacion.planificada` únicamente para las entregas efectivamente persistidas.

### Alternativas Consideradas
1. **Introducir un estado intermedio `PLANIFICADA` en `TipoEstado`:** descartada para no alterar el contrato de estados con `chofer/rutas.html`, `empezarTraslado`, tests existentes ni `seeds/seed-mongo.js`.
2. **Bloquear también los camiones que ya poseen una ruta hoy:** descartada por decisión de producto para permitir que un camión reciba nuevas rutas correspondientes a entregas nuevas no duplicadas.

### Consecuencias
- **Positivas:** Se elimina la duplicación de entregas entre camiones tanto por re-ejecuciones sucesivas como por solicitudes concurrentes en vuelo, manteniendo compatibilidad total con `seeds/seed-mongo.js`, el flujo de replanificación tras falla y la asignación de nuevas rutas a cualquier camión disponible.
- **Negativas / Trade-offs:** El registro en vuelo en `EstadoRutasServiceImplem` reside en memoria de la instancia de `servicio-logistica` (cubierto en forma durable ante reinicios o múltiples réplicas por la deduplicación persistente en `RutasServiceImpl` contra MongoDB).

### Referencias
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/domain/entregas/Parada.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/domain/entregas/EntregaDiaria.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/EstadoRutasService.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/EstadoRutasServiceImplem.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/batch/AsignacionRutasJob.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/RutasServiceImpl.java`
- `servicio-logistica/src/main/java/com/donatrack/serviciologistica/services/implem/EntregasServiceImplem.java`
- `servicio-logistica/src/test/java/com/donatrack/serviciologistica/batch/AsignacionRutasJobTest.java`
- `servicio-logistica/src/test/java/com/donatrack/serviciologistica/services/RutasServiceImplTest.java`
- `servicio-logistica/src/test/java/com/donatrack/serviciologistica/services/EstadoRutasServiceTest.java`
- `servicio-logistica/src/test/java/com/donatrack/serviciologistica/services/EntregasServiceTest.java`

---

## ADR-036: Optimización Multi-Imagen, Subida Paralela y Aislamiento de Timeouts en Recepción de Donaciones

- **Estado:** Aceptado
- **Fecha:** 2026-11-25
- **Módulos afectados:** `frontend`, `api-gateway`, `servicio-donaciones`

### Contexto
Durante las pruebas del Flujo Principal 3 en producción multi-cloud con múltiples bienes e imágenes adjuntas simultáneamente (4–5 fotografías en un único lote), se detectaron tres cuellos de botella acoplados:
1. **Latencia elevada e inflación de payload (+33% Base64):** `frontend` recibía todos los `MultipartFile` sin compresión previa en navegador, mantenía previsualizaciones pesadas con `FileReader.readAsDataURL`, convertía cada archivo a Base64 dentro de un único JSON y lo reenviaba por `RestClient` hacia `api-gateway` -> `servicio-donaciones`.
2. **Subida secuencial síncrona a Supabase y corte estricto a los `15 s`:** `servicio-donaciones` (`DonacionServiceImplem.createDonacion`) subía las fotografías secuencialmente (`forEach`) con hasta `13 s` de timeout por imagen en `ObjectStorageServiceImplem`, mientras `RestClientConfig` (`frontend`) y `api-gateway` (`gateway.resilience.timeout-seconds=15` y `response-timeout=15s`) abortaban a los `15 s`, disparando fallbacks `503 Service Unavailable` en `cb-donaciones` y degradando el resto de las vistas del módulo.
3. **Ausencia de límite acumulado en lote y de manejo amigable para `413`:** `bienes.js` y `DonacionesController` solo validaban `5 MB` por archivo individual sin controlar el peso acumulado del formulario, y `frontend` carecía de `@ExceptionHandler(MaxUploadSizeExceededException.class)`, exponiendo respuestas crudas `413 Request Entity Too Large` en el navegador al exceder el tope de Spring/Caddy.

### Decisión
1. **Optimización y validación en cliente (`frontend` `bienes.js`):**
   - Reemplazar `FileReader.readAsDataURL` por `URL.createObjectURL` (con revocación explícita) para previsualizaciones instantáneas de bajo consumo de memoria.
   - Redimensionar y comprimir automáticamente en `<canvas>` las imágenes JPG/PNG/WEBP mayores a `700 KB` (máximo `1600 px` de lado mayor, JPEG calidad `0.82`) antes del envío, conservando GIFs intactos y haciendo fallback silencioso al archivo original si no reduce tamaño.
   - Validar el peso acumulado de fotografías por donación (`MAX_TOTAL_FOTOS_BYTES = 25 MB`) tanto en `bienes.js` como en `DonacionesController`.
2. **Subida paralela en `servicio-donaciones`:**
   - En `DonacionServiceImplem.almacenarFotosEnParalelo`, cuando hay `>= 2` bienes con foto, ejecutar las subidas hacia Supabase en paralelo mediante `CompletableFuture` sobre `Executors.newVirtualThreadPerTaskExecutor()` (Java 21), propagando excepciones de validación sin envolverlas en `CompletionException`.
3. **Aislamiento de timeouts de upload y manejo explícito de errores (`api-gateway` + `frontend`):**
   - Incorporar en `api-gateway` `gateway.resilience.upload-timeout-seconds=45` aplicado exclusivamente a Circuit Breakers dedicados (`cb-donaciones-uploads`, `cb-logistica-uploads`) y `metadata.response-timeout=45000` en las rutas `POST` de uploads, preservando `15 s` para las consultas REST generales.
   - Proveer un bean dedicado `uploadRestClient` (`readTimeout=45s`) en `RestClientConfig` usado por `DonacionServiceImplem.crearDonacion`.
   - Agregar `UploadSizeExceptionHandler` (`@ControllerAdvice` para `MaxUploadSizeExceededException` con validación anti-open-redirect del `Referer`) y captura explícita de `413`, `503`, `504` y `ResourceAccessException` en `DonacionesController`.

### Alternativas Consideradas
1. **Subida directa navegador -> Supabase mediante URLs prefirmadas:** descartada para no exponer lógica ni credenciales/tokens de Storage en la capa pública y mantener la validación de firma binaria (`ValidadorImagenUtil`) y el contrato existente `POST /api/donaciones`.
2. **Elevar el timeout global de todo `api-gateway` a 45 s:** descartada para no debilitar la detección rápida de fallos (`ADR-002`, `ADR-031`) en endpoints interactivos de lectura.

### Consecuencias
- **Positivas:** Reducción drástica del tamaño transferido desde navegador, subida concurrente a Supabase en el tiempo de la imagen más lenta en lugar de la suma secuencial, aislamiento de fallos de upload respecto a `cb-donaciones`, y mensajes claros en UI ante excesos de tamaño o indisponibilidad.
- **Negativas / Trade-offs:** La compresión en cliente depende del soporte estándar de `<canvas>` y `DataTransfer` del navegador (mitigado por validación server-side de `25 MB` y `uploadRestClient` de `45 s` si el navegador no comprime).

### Referencias
- `frontend/src/main/resources/static/js/donaciones/bienes.js`
- `frontend/src/main/java/com/donatrack/frontend/config/ValidadorImagenUtil.java`
- `frontend/src/main/java/com/donatrack/frontend/config/RestClientConfig.java`
- `frontend/src/main/java/com/donatrack/frontend/services/implems/DonacionServiceImplem.java`
- `frontend/src/main/java/com/donatrack/frontend/controllers/DonacionesController.java`
- `frontend/src/main/java/com/donatrack/frontend/handlers/UploadSizeExceptionHandler.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/resilience/PropiedadesResilienciaGateway.java`
- `api-gateway/src/main/java/com/donatrack/apigateway/resilience/ResilienceGatewayConfiguration.java`
- `api-gateway/src/main/resources/application.properties`
- `servicio-donaciones/src/main/java/com/donatrack/serviciodonaciones/services/implem/DonacionServiceImplem.java`





---

## ADR-037: Proveedor de Email Conmutable (SendGrid / Twilio Email) en `servicio-notificaciones`

- **Estado:** Aceptado
- **Fecha:** 2026-11-25
- **Módulos afectados:** `servicio-notificaciones`, `docker-compose.yml`, `docker-compose.cloud.yml`, `deploy/cloud.env.example`

### Contexto
En producción multi-cloud, las bienvenidas de la migración CSV figuraban como `ENVIADO` en `outbox_notificacion` (SendGrid respondía `2xx`), pero no llegaban a las casillas `@frba.utn.edu.ar`. El remitente configurado (`SENDGRID_FROM_EMAIL`) pertenece a un dominio institucional que no autoriza a SendGrid (SPF/DKIM/DMARC), por lo que los proveedores de correo descartaban o enviaban a spam los mensajes. El equipo ya utiliza una cuenta Twilio (SMS/WhatsApp) que incluye la API nativa Twilio Email (`comms.twilio.com/v1/Emails`) con remitente `<AccountSid>@twilio.email`, dominio ya autenticado por Twilio.

### Decisión
1. Incorporar `EmailTwilioSender` (implementa `EmailSender`) que invoca `POST https://comms.twilio.com/v1/Emails` con `java.net.http.HttpClient` (timeout `10 s`) y Basic Auth `TWILIO_ACCOUNT_SID:TWILIO_AUTH_TOKEN`, reutilizando la semántica de errores de ADR-024: `IOException`/`429`/`5xx` → `EnvioTransitorioException` (backoff del Outbox) y `4xx`/email no ASCII → `EnvioPermanenteException` (`FALLIDO`). Credenciales dummy activan modo simulado.
2. `EmailEstrategia` selecciona el sender según `notificaciones.email.proveedor` (`EMAIL_PROVIDER`, valores `sendgrid` | `twilio`, por defecto `sendgrid`), sin cambios en Outbox, RabbitMQ ni en el resto de los servicios.
3. Remitente configurable con `TWILIO_EMAIL_FROM` (vacío → `<AccountSid>@twilio.email`) y `TWILIO_EMAIL_FROM_NAME`.

### Alternativas Consideradas
1. **Autenticar el dominio `frba.utn.edu.ar` en SendGrid:** descartada por requerir registros DNS institucionales fuera del control del equipo.
2. **Reemplazar SendGrid definitivamente por Twilio:** descartada para conservar la integración existente (webhook de estados SendGrid) y permitir volver atrás solo con una variable de entorno.
3. **Usar la SDK Java de Twilio:** la SDK no expone la API `comms.twilio.com`; se usa el cliente HTTP del JDK sin agregar dependencias.

### Consecuencias
- **Positivas:** Entregabilidad inmediata usando el dominio autenticado de Twilio, un solo proveedor para Email/SMS/WhatsApp, conmutación por variable de entorno y sin impacto en resiliencia (el despacho sigue siendo asincrónico vía Outbox).
- **Negativas / Trade-offs:** En cuentas Twilio Trial el envío puede quedar limitado a destinatarios verificados y a la cuota gratuita; el remitente `@twilio.email` no es de marca propia. El webhook de estados de SendGrid no aplica a envíos por Twilio Email.

### Referencias
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/service/senders/Email/EmailTwilioSender.java`
- `servicio-notificaciones/src/main/java/com/donatrack/servicionotificaciones/service/notificadores/EmailEstrategia.java`
- `servicio-notificaciones/src/main/resources/application.properties`
- `servicio-notificaciones/src/test/java/com/donatrack/servicionotificaciones/service/senders/Email/EmailTwilioSenderTest.java`
- `docker-compose.cloud.yml`, `docker-compose.yml`, `deploy/cloud.env.example`
