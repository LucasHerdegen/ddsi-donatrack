# AGENTS.md — DonaTrack (UTN FRBA DDSI TPA 2026 — Grupo 04)

Guía principal de ingeniería para agentes de IA en el monorepo **DonaTrack** (Sistema de Gestión y Trazabilidad de Donaciones para UTN Solidaria).
El proyecto cursa la **Entrega 6 / Entrega Final** (arquitectura de microservicios, gRPC, Rate Limiting, observabilidad, resiliencia y seguridad).

---

## 0. Protocolo de Trabajo y Clarificación

- **Preguntar antes de asumir:** Antes de empezar a editar código o ejecutar cambios con impacto arquitectónico, de seguridad, de alcance o con múltiples opciones válidas, **si tenés dudas o decisiones abiertas, preguntale primero al usuario** (de forma concreta y con opciones recomendadas) en lugar de asumir silenciosamente.
- **Investigar primero el código:** No preguntar lo que se puede verificar leyendo el repositorio; usar las preguntas únicamente para decisiones reales de producto, diseño, seguridad o alcance.
- **Documentar decisiones arquitectónicas (ADRs obligatorio):** Cada vez que se tome, modifique o reemplace una decisión de arquitectura (límites de microservicios, autenticación/autorización, API Gateway, resiliencia, mensajería RabbitMQ, persistencia políglota, gRPC o despliegue), **debe quedar registrada como un ADR numerado secuencialmente en `docs/ADRs.md`** (con Contexto, Decisión, Alternativas Consideradas, Consecuencias y Referencias) antes de dar por terminada la tarea.

---

## 1. Mapa del Monorepo (Maven Multimódulo — Java 21 / Spring Boot 3.4.4 / Spring Cloud 2024.0.1)

| Módulo | Puerto | Persistencia / Infra | Responsabilidad | Healthcheck |
| :--- | :--- | :--- | :--- | :--- |
| `service-registry` | `8761` | — | Netflix Eureka Server (service discovery) | `/actuator/health` |
| `api-gateway` | `8086` | Redis 7 (`6379`) | Spring Cloud Gateway (WebFlux), validación JWT perimetral, Rate Limiting, Circuit Breaker/Fallbacks, Hardening y proxy H2C/gRPC-Web | `/actuator/health` |
| `frontend` | `8085` | HttpSession | Cliente liviano SSR (Thymeleaf + Tailwind + Leaflet + gRPC-Web), OAuth2 SSO | `/` |
| `servicio-autenticacion` | `8080` | MySQL (`donatrack_db`) | Registro, login, OAuth2, emisión/refresh de JWT, auditoría de sesiones | `/api/health` |
| `servicio-donaciones` | `8081` | MySQL (`donatrack_db`) | Donantes, donaciones, segmentación, estados, entidades, necesidades, matchmaking, import CSV | `/actuator/health` |
| `servicio-incentivos` | `8082` | MySQL (`donatrack_db`, tabla `donante_incentivo`) | Analítica, misiones secuenciales, insignias, categorías, rankings mensuales, webhook n8n | `/api/health` |
| `servicio-logistica` | `8083` / `9090` (gRPC) | MongoDB (`ServicioLogisticaDB`, **Morphia ODM**) | Flota de camiones, rutas/entregas, planificador externo (lotes ≤100 + webhook), telemetría gRPC | `/api/health` |
| `servicio-notificaciones` | `8084` | MySQL (`donatrack_db`) | Dueño de medios de contacto; envío async vía RabbitMQ (SendGrid Email, Twilio SMS/WhatsApp) | `/api/health` |
| `script-camiones` | CLI | RabbitMQ + OSRM | Simulador Java puro de telemetría GPS por calles reales hacia `coordenadas.exchange` | — |

Infraestructura auxiliar en `docker-compose.yml`: **MySQL 8** (`3306`), **MongoDB** (`27017`), **Redis 7** (`6379`), **RabbitMQ 3 Management** (`5672`/`15672`), **n8n** (`5678`, workflow `servicio-incentivos/.../workflows/PublicacionInsigniaDonaTrack.json`).

Observabilidad y autorestart (configuración en `observabilidad/`, ver ADR-008 y ADR-009): agente **OpenTelemetry** en cada servicio Java (vía `Dockerfile` + `observabilidad/otel.env`, cada servicio declara `OTEL_SERVICE_NAME`) → **otel-collector** → **Prometheus** (`9091` en el host; `9090` queda para el gRPC de logística), **Loki** y **Tempo** (sólo red interna) → **Grafana** (`3000`, dashboards y alertas provisionados como código). **autoheal** reinicia los contenedores con label `autoheal=true` que quedan `unhealthy`; todo servicio nuevo debe tener healthcheck, `restart: unless-stopped` y ese label.

> Para topología completa de exchanges/colas RabbitMQ, rutas del Gateway, flujo JWT y máquina de estados, consultar bajo demanda:
> - `.agents/references/architecture-and-messaging.md`
> - `.agents/references/final-delivery-flows.md`

---

## 2. Reglas Inviolables de Código y Calidad (CI / `mvn clean verify`)

El pipeline de CI (`.github/workflows/ci.yml`) ejecuta `mvn clean verify` con **Java 21 (Temurin)** en Ubuntu en cada push y PR. Todo cambio debe respetar:

### Estándar Java (`checkstyle.xml` — Google Java Style)
1. **Cero FQNs en el cuerpo del código:** Prohibido escribir `java.util.List`, `org.springframework...`, etc. dentro de métodos o declaraciones. Usar siempre el nombre simple + `import` explícito.
2. **Cero Wildcard Imports:** Prohibido `import java.util.*;` o `import static ...*;`. Cada clase/miembro va en su propia línea.
3. **Orden de imports:** primero `import static` ordenados alfabéticamente, línea en blanco, luego resto de `import` ordenados alfabéticamente.
4. **Formato:** indentación de **2 espacios** (4 para continuación), **sin tabs**, fin de línea **Unix LF (`\n`)**, longitud máxima de línea **100 caracteres**.
5. **Testing:** usar **JUnit 5** (`org.junit.jupiter.api.*`), **AssertJ** y **Mockito**. No usar JUnit 4.

### SpotBugs (`effort=Max`, `threshold=Low`) — **Rompe `mvn verify`**
- El root `pom.xml` corre `spotbugs:check` con máxima exigencia.
- Evitar `EI_EXPOSE_REP` / `EI_EXPOSE_REP2`: devolver copias defensivas en colecciones/objetos mutables o inmutables (`List.copyOf(...)`, records) en lugar de exponer referencias internas. Solo agregar exclusiones en `spotbugs-exclude.xml` con comentario técnico justificado (como en `frontend.forms` para binding de Thymeleaf o código generado Protobuf).
- Cerrar siempre recursos (`try-with-resources`), evitar null dereferences y dead stores.
- **Nunca** editar clases generadas dentro de `target/`.

---

## 3. Invariantes de Arquitectura y Dominio

1. **Límites de Microservicios:**
   - Los datos de contacto (email, teléfono, WhatsApp) pertenecen exclusivamente a `servicio-notificaciones`. El resto de los servicios operan por `id` y publican eventos a RabbitMQ.
   - `servicio-logistica` persiste en **MongoDB con Morphia ODM** (no mezclar Spring Data MongoDB ni JPA en sus entidades).
   - El frontend **no contiene lógica de negocio** ni accede a bases de datos; consume todo vía `RestClient` contra `API_BASE_URL` (`api-gateway:8086`).
2. **Mensajería Asincrónica (RabbitMQ):**
   - Nunca inventar nombres ni tipos de exchanges ad-hoc (evitar colisiones de declaración en RabbitMQ). Respetar estrictamente: `donaciones.topic` (Topic), `auth.topic` (Topic), `eventos` (Direct), `coordenadas.exchange` (Direct). Ver `.agents/references/architecture-and-messaging.md`.
3. **Estados y Reglas de Negocio Clave:**
   - Estados de donación (`TipoEstadoDonacion`): `EN_DEPOSITO`, `ASIGNACION_REALIZADA`, `LISTA_PARA_ENTREGAR`, `EN_TRASLADO`, `ENTREGADA`, `VENCIDA`, `ENTREGA_FALLIDA`.
   - Roles (`Rol`): `DONANTE`, `ENTIDAD_BENEFICIARIA`, `ADMIN`, `CHOFER`.
   - Bienes perecederos no pueden registrarse con fecha de vencimiento pasada; necesidades no admiten cantidad <= 0 ni campos obligatorios vacíos (Flujo de Error 2).
   - Necesidad extraordinaria se cierra al cubrir `cantidadSolicitada`; necesidad recurrente renueva demanda por período.
4. **Resiliencia y Modo Degradado (Flujo de Resiliencia):**
   - La caída de servicios accesorios (ej. `servicio-notificaciones` o `servicio-incentivos`) **no** debe provocar HTTP 500 ni bloquear operaciones principales (registro de donación, confirmación de entrega). Usar timeouts explícitos, fallback controlado y comunicación asincrónica por RabbitMQ.

---

## 4. Seguridad e Higiene de Secretos

1. **Cero secretos hardcodeados:** Nunca introducir API keys, tokens (SendGrid, Twilio, OAuth2, Mastodon, Browserless), secretos JWT ni contraseñas reales en archivos trackeados por Git. Usar variables de entorno (`${VAR:default_inseguro_solo_dev}`) y documentarlas en archivos `*.env.example`.
2. **Archivos `.env` prohibidos para edición/lectura indiscriminada:** No modificar ni commitear `.env` o `.env.*` (protegido por hook).
3. **Control de Accesos (Flujo de Error 1):**
   - Petición sin credenciales válidas o expiradas → **HTTP 401 Unauthorized** (o redirect a `/login` en vistas web).
   - Usuario autenticado con rol insuficiente → **HTTP 403 Forbidden** (o vista `/forbidden` en frontend).
   - Nunca deshabilitar `FiltroAutenticacionJwt`, `JwtAuthenticationFilter`, `AdminAuthorizationInterceptor`, `AdminAuthInterceptor` ni `FiltroRateLimitGlobal` para "destrabar" un test o endpoint.

---

## 5. Flujo de Trabajo y Comandos Frecuentes

- **Test rápido de un módulo o clase:**
  ```bash
  mvn test -pl <modulo> -Dtest=NombreClaseTest
  ```
- **Verificación rápida del módulo afectado + dependencias:**
  ```bash
  mvn verify -pl <modulo> -am
  ```
- **Verificación completa (idéntica a CI — obligatoria antes de PR/entrega):**
  ```bash
  mvn clean verify
  ```
- **Levantar stack completo con Docker:**
  ```bash
  docker compose config
  docker compose up -d --build
  ```
- **Recargar seeds (sin borrar volúmenes si no hace falta):** ver `seeds/README.md`.
- **Simular telemetría de camiones:**
  ```bash
  mvn -pl script-camiones exec:java
  ```

---

## 6. Skills y Reglas Específicas del Workspace

Antes de encarar tareas especializadas, activar la skill correspondiente en `.agents/skills/`:

| Skill | Cuándo usarla |
| :--- | :--- |
| `implementation-plan` | Antes de codificar una nueva feature, endpoint o integración entre servicios |
| `java-backend-standards` | Al escribir/refactorizar Java, resolver Checkstyle o errores de SpotBugs |
| `ide-warnings-audit` | Para auditar warnings del IDE (`javac -Xlint`, PMD, SpotBugs, Checkstyle, IntelliJ/Qodana) |
| `feature-testing` | Al implementar features/endpoints con tests JUnit 5 (Happy + Failing Paths) |
| `verify-build` | Después de cambios de código para validar compilación, tests, SpotBugs y JaCoCo |
| `docker-verify` | Al tocar `Dockerfile`, `docker-compose.yml`, propiedades o conectividad entre contenedores |
| `security-audit` | Al revisar JWT, RBAC (401/403), Rate Limiting, validación de entrada o secretos |
| `rabbitmq-integration` | Al crear/depurar productores, consumidores, exchanges o colas de RabbitMQ |
| `grpc-telemetry-workflow` | Al trabajar en `.proto`, servidor gRPC (`9090`), proxy Gateway gRPC-Web o mapa en vivo |
| `e2e-flows-verification` | Para verificar los 12 flujos de la Entrega Final (8 felices, 3 error, 1 resiliencia) |
| `flow-qa-auditor` | Para auditar cualquier flujo o pantalla como QA estricto (happy/failure, 401/403, cero errores crudos, UI/UX, logs) en modo solo reporte con propuestas de fix |

Reglas locales adicionales (cargadas automáticamente al trabajar en esos módulos):
- `frontend/AGENTS.md` — SSR Thymeleaf, Tailwind, interceptores, accesibilidad WCAG AA y `RestClient`.
- `api-gateway/AGENTS.md` — WebFlux reactivo, orden de rutas, Redis Rate Limiting y H2C/gRPC-Web.
- `servicio-logistica/AGENTS.md` — Morphia ODM, gRPC Protobuf, OSRM y planificador de rutas.
