# Arquitectura, Mensajería y Contratos — DonaTrack

Referencia técnica de consulta bajo demanda para evitar errores de integración entre los 9 módulos de DonaTrack.

---

## 1. Topología de Servicios, Puertos y Bases de Datos

| Servicio (Eureka ID) | Puerto | Base de Datos / Tecnología | Health Endpoint |
| :--- | :--- | :--- | :--- |
| `service-registry` | `8761` | Eureka Server | `/actuator/health` |
| `api-gateway` | `8086` | Redis 7 (`6379`) — Spring Cloud Gateway (WebFlux) | `/actuator/health` |
| `frontend` | `8085` | `HttpSession` — Spring MVC + Thymeleaf + OAuth2 Client | `/` |
| `servicio-autenticacion` | `8080` | MySQL `donatrack_db` (JPA/Hibernate) | `/api/health` |
| `servicio-donaciones` | `8081` | MySQL `donatrack_db` (JPA/Hibernate) | `/actuator/health` |
| `servicio-incentivos` | `8082` | MySQL `donatrack_db` (JPA/Hibernate, tabla `donante_incentivo`) | `/api/health` |
| `servicio-logistica` | `8083` | MongoDB `ServicioLogisticaDB` (**Morphia ODM**) | `/api/health` |
| `servicio-logistica-grpc` | `9090` | Netty gRPC Server (mismo proceso que `servicio-logistica`) | Eureka metadata |
| `servicio-notificaciones` | `8084` | MySQL `donatrack_db` (JPA/Hibernate) | `/api/health` |
| `script-camiones` | CLI | Java puro + RabbitMQ AMQP + OSRM | — |

> **Nota `servicio-incentivos` (ADR-030):** Comparte `donatrack_db` (puerto `3306`, timezone ART) con Auth, Donaciones y Notificaciones; su entidad `Donante` mapea a `donante_incentivo` para no colisionar con `donante` de `servicio-donaciones`.

---

## 2. Tabla de Rutas del API Gateway (`api-gateway`, puerto `8086`)

El orden importa (`discovery.locator.enabled=false`, rutas `-uploads` de `50MB` preceden a sus rutas generales de `2MB`, y las rutas específicas de `servicio-incentivos` preceden a `/api/donantes/**`):

| Prioridad | ID de Ruta | Destino Eureka | Predicados `Path` / `Method` | Políticas de Borde |
| :--- | :--- | :--- | :--- | :--- |
| `routes[0]` | `servicio-autenticacion` | `lb://servicio-autenticacion` | `/api/auth/**` | `RequestSize(2MB)`, `CircuitBreaker(cb-autenticacion)`, `Retry(GET)` |
| `routes[1]` | `servicio-notificaciones` | `lb://servicio-notificaciones` | `/api/notificaciones/**` | `RequestSize(2MB)`, `CircuitBreaker(cb-notificaciones)`, `Retry(GET)` |
| `routes[2]` | `servicio-logistica-uploads` | `lb://servicio-logistica` | `POST /api/entregas/*/fotos` | `RequestSize(50MB)`, `CircuitBreaker(cb-logistica)` |
| `routes[3]` | `servicio-logistica` | `lb://servicio-logistica` | `/api/camiones/**`, `/api/entregas/**`, `/api/telemetria/**`, `/api/webhook/rutas/**` | `RequestSize(2MB)`, `CircuitBreaker(cb-logistica)`, `Retry(GET)` |
| `routes[4]` | `servicio-incentivos` | `lb://servicio-incentivos` | `/api/ranking`, `/api/ranking/**`, `/api/donantes/para-ranking/**`, `/api/donantes/categoria`, `/api/donantes/*/metricas`, `/api/donantes/*/historial`, `/api/donantes/*/categoria`, `/api/donantes/*/mision`, `/api/donantes/*/insignias`, `/api/donantes/*/insignias/**` | `RequestSize(2MB)`, `CircuitBreaker(cb-incentivos)`, `Retry(GET)` |
| `routes[5]` | `servicio-donaciones-uploads` | `lb://servicio-donaciones` | `POST /api/donantes/csv`, `POST /api/donaciones` | `RequestSize(50MB)`, `CircuitBreaker(cb-donaciones)` |
| `routes[6]` | `servicio-donaciones` | `lb://servicio-donaciones` | `/api/donaciones`, `/api/donaciones/**`, `/api/donantes`, `/api/donantes/**`, `/api/categorias`, `/api/categorias/**`, `/api/subcategorias`, `/api/subcategorias/**`, `/api/entidades-beneficiarias`, `/api/entidades-beneficiarias/**`, `/api/rankings`, `/api/rankings/**` | `RequestSize(2MB)`, `CircuitBreaker(cb-donaciones)`, `Retry(GET)` |
| `routes[7]` | `servicio-logistica-grpc` | `lb://servicio-logistica-grpc` | `/com.donatrack.logistica.grpc.**`, `/com.donatrack.logistica.grpc.*/**` | Streaming sin buffering (sin CB/Retry/RequestSize) |

---

## 3. Topología Completa de RabbitMQ (`5672` / UI `15672`)

> **Regla crítica:** Nunca redeclarar un exchange existente con un tipo distinto (`Topic` vs `Direct`) ni con propiedades de durabilidad incompatibles — RabbitMQ rechaza la conexión con `PRECONDITION_FAILED`.

### Exchange 1: `donaciones.topic` (`TopicExchange`)
Eventos de ciclo de vida de donaciones y entregas:

| Routing Key | Cola(s) Consumidora(s) | Consumidor |
| :--- | :--- | :--- |
| `donacion.creada` | `sd.donacion.creada.queue` | `servicio-incentivos` |
| `donacion.asignada` | `incentivos.donacion.asignada.queue`, `donaciones_asignada_queue` | `servicio-incentivos`, `servicio-logistica` |
| `donacion.planificada` | `sd.donacion.planificada.queue` | `servicio-donaciones` |
| `donacion.en_traslado` | `sd.donacion.en_traslado.queue` | `servicio-donaciones` |
| `donacion.entregada` | `sd.donacion.entregada.queue`, `incentivos.donacion.entregada.queue` | `servicio-donaciones`, `servicio-incentivos` |
| `donacion.fallida` | `sd.donacion.fallida.queue` | `servicio-donaciones` |
| `donacion.devuelta` | `sd.donacion.devuelta.queue` | `servicio-donaciones` |
| `donante.actualizado` | `incentivos.donante.actualizado.queue` | `servicio-incentivos` |
| `donante.inactivo` | *(publicado por `servicio-donaciones`)* | — |

### Exchange 2: `auth.topic` (`TopicExchange`)
Sincronización de altas de usuarios y migración CSV:

| Routing Key | Cola(s) Consumidora(s) | Consumidor |
| :--- | :--- | :--- |
| `usuario.registrado` | `sd.usuario.registrado.queue`, `incentivos.usuario.registrado.queue`, `notificaciones.usuario.registrado.queue` | `servicio-donaciones`, `servicio-incentivos`, `servicio-notificaciones` |
| `usuario.crear` | `auth.crear.usuario.queue` | `servicio-autenticacion` |

### Exchange 3: `eventos` (`DirectExchange`, durable=`true`, autoDelete=`false`)
Eventos consumidos por `servicio-notificaciones` (`Jackson2JavaTypeMapper.TypePrecedence.INFERRED`):

| Routing Key | Cola en `servicio-notificaciones` |
| :--- | :--- |
| `nueva.notificacion` | `notificaciones.nueva-notificacion.queue` |
| `donante.contacto.actualizado` | `notificaciones.donante.contacto.actualizado.queue` |
| `donacion.asignacion` | `notificaciones.donacion.asignacion.queue` |
| `donacion.traslado` | `notificaciones.donacion.traslado.queue` |
| `donacion.entregada` | `notificaciones.donacion.entregada.queue` |
| `donacion.fallida` | `notificaciones.donacion.fallida.queue` |
| `mision.cumplida` | `notificaciones.mision.cumplida.queue` |
| `insignia.cumplida` | `notificaciones.insignia.cumplida.queue` |
| `cambio.categoria` | `notificaciones.cambio.categoria.queue` |

### Exchange 4: `coordenadas.exchange` (`DirectExchange`)
Telemetría en tiempo real:

| Routing Key | Cola | Productor → Consumidor |
| :--- | :--- | :--- |
| `coordenadas.key` | `coordenadas.queue` | `script-camiones` → `servicio-logistica` (persiste en MongoDB + emite stream gRPC) |

---

## 4. Estrategia de Autenticación y Autorización (JWT + OAuth2 + Roles)

1. **Emisión (`servicio-autenticacion`):**
   - Login clásico o SSO (Google/GitHub vía OAuth2 en `frontend` → callback `/login/oauth2/callback/*` → exchange con `servicio-autenticacion`).
   - Emite JWT firmado con HMAC (`security.jwt.secret`), expiración 3600s y refresh token 604800s. Claims incluyen `sub` (userId) y `rol` (`DONANTE`, `ENTIDAD_BENEFICIARIA`, `ADMIN`, `CHOFER`).
   - El auto-registro público (`POST /api/auth/register`) solo admite `DONANTE` y `ENTIDAD_BENEFICIARIA`; registrar `CHOFER` o `ADMIN` requiere JWT válido de `ADMIN` (401 sin token / 403 con otro rol).
2. **Sesión en Frontend (`frontend`):**
   - Guarda `SesionUsuario` (incluyendo JWT y rol) en `HttpSession`.
   - `RestClientConfig` inyecta automáticamente `Authorization: Bearer <token>` y `X-Forwarded-For` hacia `api-gateway`.
   - Interceptores de rol en `WebMvcConfig`: `AdminAuthInterceptor` (rutas admin → `/forbidden`), `ChoferAuthInterceptor` (`/chofer/**` → `CHOFER`/`ADMIN`) y `EntidadAuthInterceptor` (`/entidad/**` → `ENTIDAD_BENEFICIARIA`/`ADMIN`), más validación `esDonante` en `/mis-donaciones`, `/mis-incentivos`, `/mi-impacto` y `/notificaciones`.
3. **Validación Perimetral en API Gateway (Defensa en Profundidad — `ADR-001`):**
   - `FiltroAutenticacionJwt` + `ValidadorJwtGateway` validan firma HMAC (`JWT_SECRET`), expiración y rechazan `token_type=REFRESH` en todas las rutas protegidas (`401` JSON *fail-fast* + `WWW-Authenticate: Bearer`), manteniendo intacto `Authorization` hacia los microservicios.
   - `PoliticaRutasPublicas` exime únicamente `OPTIONS`, `/actuator/**`, `/fallback/**`, streams gRPC (`/com.donatrack.logistica.grpc.**`), `POST /api/auth/{login,register,social-login,refresh}`, `GET` públicos (`/api/categorias/**`, `/api/subcategorias/**`, `/api/donaciones/segmentadas/**`, `/api/entidades-beneficiarias/**`, `/api/entregas/diarias/hoy`) y webhooks (`/api/webhook/rutas/**`, `/api/notificaciones/estados/**`).
   - `ClienteKeyResolver` reutiliza la validación cacheada para limitar tráfico general por `usr:<userId/sub>` real y hace fallback a `ip:<clientIp>` ante tokens ausentes o forjados.
4. **Validación y Autorización Fina en Microservicios:**
   - `servicio-donaciones`: `JwtAuthenticationFilter` (excluye `/v3/api-docs`, `/swagger-ui`, `/actuator`, `/api/categorias`, `/api/subcategorias`, y `GET /api/donaciones/segmentadas` + `GET /api/entidades-beneficiarias`), `@JwtUser` + `@SoloAdmin` (`AdminAuthorizationInterceptor` → 403 en alta/baja de donaciones, transiciones, listado/baja/CSV de donantes, ranking/matchmaking y baja de entidades).
   - `servicio-notificaciones`: `JwtAuthenticationFilter` + `@JwtUser`.
   - `servicio-incentivos`: `JwtAuthenticationFilter` (excluye `/v3/api-docs`, `/swagger-ui`, `/actuator`, `/api/health`) + `@SoloAdmin` (`AdminAuthorizationInterceptor` → 403) en `RankingController`, `DonacionController` y endpoints administrativos de `DonanteController`.
   - `servicio-logistica`: `JwtAuthenticationFilter` (excluye `/v3/api-docs`, `/swagger-ui`, `/actuator`, `/api/health`, `/api/hello`, `/api/webhook/rutas` y `GET /api/entregas/diarias/hoy` usado por `script-camiones`) + `AdminAuthorizationInterceptor` (`@SoloAdmin` y `@RolesPermitidos` → 403): `@SoloAdmin` en `CamionController`, dashboard/ingesta de telemetría, `GET /api/entregas` y `POST /api/entregas/{id}/deposito`; `@RolesPermitidos({"CHOFER", "ADMIN"})` en `GET /api/entregas/diarias/panel` y `POST /api/entregas/diarias/{id}/traslado`; `@RolesPermitidos({"CHOFER", "ENTIDAD_BENEFICIARIA", "ADMIN"})` en `POST /api/entregas/{id}/falla` (con `motivo` obligatorio); `@RolesPermitidos({"ENTIDAD_BENEFICIARIA", "ADMIN"})` en `POST /api/entregas/{id}/fotos`.

---

## 5. Reglas de Dominio Clave

### Máquina de Estados de Donación (`TipoEstadoDonacion`)
- `EN_DEPOSITO` → `ASIGNACION_REALIZADA` | `VENCIDA`
- `ASIGNACION_REALIZADA` → `LISTA_PARA_ENTREGAR`
- `LISTA_PARA_ENTREGAR` → `EN_TRASLADO`
- `EN_TRASLADO` → `ENTREGADA` | `ENTREGA_FALLIDA` (con justificación obligatoria; puede volver a depósito para replanificar)

### Algoritmos de Matchmaking (Top 10 por subcategoría idéntica)
- **Compatibilidad Semántica:** $S_{sem} = a_1 \chi_1^2 + a_2 \chi_2 + a_3 \chi_3$ con $a_1 + a_2 + a_3 = 1$, donde $\chi_1$ es similitud de Levenshtein normalizada, $\chi_2 = \min(R, 1/R)$ con $R = \text{CantDonada}/\text{CantRequerida}$, y $\chi_3 = 1$ (Extraordinaria) o $0.5$ (Recurrente).
- **Prioridad a Sub-atendidos:** $S_{sub} = \frac{1}{1 + \alpha \cdot \text{CantDonacionesTrimestre}}$.

### Difusión de Insignias (n8n)
- `servicio-incentivos` llama al webhook de n8n (`${N8N_URL}${N8N_INSIGNIA_WEBHOOK_PATH}`), después del commit, con `{idUsuario, nombreDonante, nombreInsignia, descripcion, fotoInsignia}`. `servicio-notificaciones` no llama a n8n: sólo notifica al usuario a partir de `insignia.cumplida`.
- El workflow `servicio-incentivos/src/main/java/com/donatrack/servicioincentivos/workflows/PublicacionInsigniaDonaTrack.json` (ID `iGgo2suX9plBPznh`, webhook `POST /webhook/insignia-obtenida`) responde 202 al validar el payload, genera la imagen de la insignia y publica en Mastodon usando `BROWSERLESS_TOKEN` y `MASTODON_ACCESS_TOKEN` desde `.env`.

---

## 6. Observabilidad y Monitoreo Proactivo (ADR-008 / ADR-009)

| Componente | Puerto | Rol |
| :--- | :--- | :--- |
| Agente OpenTelemetry (en cada JVM) | — | Trazas, métricas y logs vía OTLP. Se activa con `JAVA_TOOL_OPTIONS` desde `observabilidad/otel.env` |
| `otel-collector` | `4317`/`4318` (interno) | Recibe OTLP; *scrape* de RabbitMQ (`:15692/metrics/per-object`) y n8n (`/metrics`) |
| `prometheus` | `9091` (host) → `9090` | Métricas (receptor OTLP + remote write de Tempo). Retención 7 d |
| `loki` | `3100` (interno) | Logs por OTLP; `service_name` como label, `trace_id` como metadata estructurada |
| `tempo` | `3200` (interno) | Trazas; genera service graph y span metrics. Retención 48 h |
| `grafana` | `3000` | Datasources, dashboard "DonaTrack — Servicios" y reglas de alerta provisionados desde `observabilidad/grafana/` |
| `autoheal` | — | Reinicia contenedores `autoheal=true` en estado `unhealthy` |

- Nombres de métricas útiles (OTLP → Prometheus):
  - `http_server_request_duration_seconds_{bucket,count,sum}`, con `service_name`, `http_route` y `http_response_status_code`;
  - `jvm_memory_used_bytes` y `jvm_memory_limit_bytes`, con `jvm_memory_type`;
  - `jvm_thread_count`;
  - `rabbitmq_queue_messages_ready`, con `queue`.
- Las trazas cruzan RabbitMQ: el agente propaga el contexto W3C en los headers de cada mensaje.

