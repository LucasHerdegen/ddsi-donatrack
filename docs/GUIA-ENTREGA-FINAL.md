# Guía Operativa de Entrega Final — DonaTrack (UTN FRBA DDSI 2026 — Grupo 04)

Documento maestro para la demostración en vivo y defensa oral de la **Entrega Final** sobre el despliegue **Multi-Cloud en producción** (operable desde cualquier computadora).

---

## 1. Checklist Pre-Defensa (15 minutos antes)

1. **Encender la VM en Azure (si se apagó por el auto-shutdown de las 02:00 AM ART):**
   - Entrar desde cualquier navegador a [portal.azure.com](https://portal.azure.com/) → **Máquinas virtuales → `donatrack-vm` → Iniciar**.
   - Esperar ~90 segundos: todos los contenedores tienen `restart: unless-stopped` y se levantan solos.
2. **Confirmar que el sistema esté online y saludable:**
   - Abrir **[https://donatrack-g04.duckdns.org](https://donatrack-g04.duckdns.org)** (debe cargar la landing con candado HTTPS Let's Encrypt e imágenes desde Supabase CDN).
   - En GitHub → **[Actions → Deploy Multi-Cloud (Azure VM)](https://github.com/dds-utn/2026-tpa-mi-no-grupo-04-1/actions/workflows/deploy-cloud.yml)** → **Run workflow** con `action: status` → confirmar **12/12 contenedores activos** (`11/11 healthy` + `otel-collector`).
3. *(Opcional)* **Restaurar datos limpios de demo** si hicieron pruebas previas: ejecutar el comando de recarga de seeds (ver Sección 4.6).
4. **Tener abiertas en pestañas del navegador:**
   - App: `https://donatrack-g04.duckdns.org`
   - Observabilidad: `https://radiantpetrel2491.grafana.net`
   - Operaciones / CD: `https://github.com/dds-utn/2026-tpa-mi-no-grupo-04-1/actions/workflows/deploy-cloud.yml`
   - Colas AMQP: `https://customer.cloudamqp.com/`

---

## 2. Mapa de Links y Servicios Desplegados (Multi-Cloud)

| Servicio / Plataforma | URL / Acceso | Rol en la Arquitectura |
| :--- | :--- | :--- |
| **Frontend Web (HTTPS)** | [https://donatrack-g04.duckdns.org](https://donatrack-g04.duckdns.org) | Cliente liviano SSR (Spring MVC + Thymeleaf + Leaflet + gRPC-Web) detrás de Caddy TLS |
| **Landing Pública / Mapa Entregas** | [https://donatrack-g04.duckdns.org/home](https://donatrack-g04.duckdns.org/home) · [/donaciones/mapa](https://donatrack-g04.duckdns.org/donaciones/mapa) | Transparencia pública sin login (Top 5 destacadas, fotos desde CDN y mapa Leaflet) |
| **API Gateway (REST / GraphQL / gRPC-Web)** | `https://donatrack-g04.duckdns.org/api/...` · `/graphql` · `/com.donatrack.logistica.grpc.*` | Spring Cloud Gateway (JWT perimetral, Rate Limit Redis, Circuit Breakers, proxy gRPC-Web→H2C) |
| **Observabilidad — Grafana Cloud** | [https://radiantpetrel2491.grafana.net](https://radiantpetrel2491.grafana.net) | Métricas (Mimir), Logs (Loki) y Trazas distribuidas (Tempo) recibidas vía OTLP |
| **CI/CD — GitHub Actions (Deploy & Ops)** | [Deploy Multi-Cloud (Azure VM)](https://github.com/dds-utn/2026-tpa-mi-no-grupo-04-1/actions/workflows/deploy-cloud.yml) | Auto-deploy por `push` a `entrega_6` + control manual (`deploy`, `stop`, `start`, `restart`, `status`, `logs`) |
| **CI — GitHub Actions (Maven Verify)** | [CI Pipeline](https://github.com/dds-utn/2026-tpa-mi-no-grupo-04-1/actions/workflows/ci.yml) | Compilación Java 21, JUnit 5, SpotBugs (`Max/Low`), Checkstyle y JaCoCo |
| **Cómputo — Azure VM** | [portal.azure.com](https://portal.azure.com/) (`rg-donatrack` / `donatrack-vm`) | Ubuntu 24.04 (`Standard_B2as_v2`, 2 vCPU, 8 GiB RAM, `northcentralus`, IP estática `20.80.21.245`) |
| **MySQL 8 Managed — TiDB Cloud** | [tidbcloud.com](https://tidbcloud.com/) (`donatrack-mysql`) | Base relacional unificada `donatrack_db` (Auth, Donaciones, Incentivos, Notificaciones — ADR-030) |
| **MongoDB Managed — MongoDB Atlas** | [cloud.mongodb.com](https://cloud.mongodb.com/) (`Cluster0`) | Base documental `ServicioLogisticaDB` con Morphia ODM (`camiones`, `entregas`, `entregas_diarias`, `coordenadas`, `inbox_rutas`) |
| **Redis Managed — Redis Cloud** | [app.redislabs.com](https://app.redislabs.com/) (`donatrack-redis`) | Respaldo reactivo del Rate Limiting global y de autenticación en `api-gateway` |
| **Broker AMQP — CloudAMQP (LavinMQ)** | [customer.cloudamqp.com](https://customer.cloudamqp.com/) | Exchanges `donaciones.topic`, `auth.topic`, `eventos` y `coordenadas.exchange` sobre `amqps://` TLS |
| **Object Storage + CDN — Supabase** | [supabase.com/dashboard](https://supabase.com/dashboard) (bucket `assets`) | Almacenamiento y distribución por CDN de fotos de donaciones y comprobantes (ADR-021) |
| **Planificador Externo de Rutas (Cátedra)** | [Route Generator OpenAPI](https://api-ddsi-route-generator.dds.apps.disilab.ar/api/v1/docs) | Optimización de rutas en lotes ≤100 con webhook HTTPS a `/api/webhook/rutas` (HMAC-SHA256) |
| **n8n (Difusión de Insignias)** | `http://localhost:5678` *(solo por túnel SSH)* | Workflow `PublicacionInsigniaDonaTrack` → Browserless + Mastodon (no expuesto a Internet) |
| **Registro de Decisiones (ADRs)** | [docs/ADRs.md](./ADRs.md) | 32 ADRs completos (`ADR-001` a `ADR-032`), incluyendo arquitectura multi-cloud |

---

## 3. Credenciales de Prueba (Seeds Precargados)

| Rol | Usuario | Contraseña | Datos clave precargados para la demo |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin` | `admin123` | Panel administrativo completo, recepción en depósito, matchmaking, planificación logística, rankings y migración CSV |
| **ADMIN** | `coordinador.deposito` | `admin123` | Gestión de depósito y control de vencimientos |
| **DONANTE** | `laura.gomez` | `password123` | **Top 1 Transformador** · Donación #11 `EN_TRASLADO` (Camión 1 `AB 123 CD`, seguimiento GPS en vivo en `/mis-donaciones`) + donaciones entregadas |
| **DONANTE** | `martin.rodriguez` | `password123` | **Sostenedor** · Donación #13 `EN_TRASLADO` (Camión 2 `EF 456 GH`) |
| **DONANTE** | `sofia.lopez` | `password123` | **Top 2 Transformador** · Donación #16 `EN_TRASLADO` (Camión 3 `IJ 789 KL`) + Donación #9 `VENCIDA` |
| **DONANTE** | `lucas.fernandez` | `password123` | **Top 3 Sostenedor** · Donación #10 `ENTREGA_FALLIDA` |
| **ENTIDAD** | `comedor.escobar` | `password123` | Comedor Escobar Sonrisas — recibe entregas de Camión 1/2/3, necesidades recurrentes y extraordinarias |
| **ENTIDAD** | `escuela.rural10` | `password123` | Escuela Rural N° 10 — entregas en traslado y necesidades urgentes |
| **CHOFER** | `carlos.chofer` | `password123` | Panel `/chofer/rutas`, inicio de traslado (Flujo 5) y reporte de entrega fallida (Flujo E3) |
| **CHOFER** | `maria.chofer` | `password123` | Operación de recorridos de flota |

> **CSV masivo para Flujo 1 (>10.000 filas):** usar el archivo incluido en el repositorio: `docs/donantes_import_20000_UTF8_BOM.csv`.

---

## 4. Comandos Operativos (Ejecutables desde Cualquier Computadora)

Tenés **3 vías** para ejecutar operaciones sobre la VM de Azure (`20.80.21.245`):

- **Vía A — GitHub Actions (sin instalar nada, 1 clic desde cualquier navegador):**
  Ir a [Deploy Multi-Cloud (Azure VM)](https://github.com/dds-utn/2026-tpa-mi-no-grupo-04-1/actions/workflows/deploy-cloud.yml) → botón **Run workflow** → rama `entrega_6` → elegir `action` y `service`.
- **Vía B — Azure Portal *Run Command* (sin clave SSH ni terminal):**
  Ir a [portal.azure.com](https://portal.azure.com/) → `donatrack-vm` → **Operaciones → Ejecutar comando → `RunShellScript`** → pegar el comando bash de abajo (agregando `cd /home/azureuser/donatrack` al principio).
- **Vía C — Terminal SSH (desde una PC con la clave `donatrack_azure_ed25519`):**
  Prefijar con `ssh -i ~/.ssh/donatrack_azure_ed25519 azureuser@20.80.21.245 "<comando>"` (en Windows PowerShell: `$env:USERPROFILE\.ssh\donatrack_azure_ed25519`).

---

### 4.1 Encender / Apagar el Simulador de Camiones GPS en Vivo (`script-camiones` — Flujo 6)

**Por GitHub Actions (Vía A — recomendado desde cualquier PC):**
- Encender: `action: deploy` · `service: script-camiones`
- Ver logs del simulador: `action: logs` · `service: script-camiones`
- Apagar al terminar: `action: stop` · `service: script-camiones`

**Por Azure Portal *Run Command* o SSH (Vías B y C):**
```bash
# Encender simulador (publica coordenadas reales OSRM -> CloudAMQP -> servicio-logistica -> gRPC-Web):
cd /home/azureuser/donatrack && docker compose -f docker-compose.cloud.yml --env-file .env.cloud --profile simulador up -d --build script-camiones

# Ver coordenadas que está emitiendo en tiempo real:
cd /home/azureuser/donatrack && docker compose -f docker-compose.cloud.yml --env-file .env.cloud --profile simulador logs --tail=40 script-camiones

# Detener simulador:
cd /home/azureuser/donatrack && docker compose -f docker-compose.cloud.yml --env-file .env.cloud --profile simulador stop script-camiones
```

---

### 4.2 Flujo de Resiliencia — Simular Caída y Recuperación de un Microservicio (Parte III)

**Por GitHub Actions (Vía A — desde cualquier navegador):**
1. **Inyectar caída:** `action: stop` · `service: servicio-notificaciones` *(o `servicio-incentivos`)*
2. Demostrar en `https://donatrack-g04.duckdns.org` que registrar una donación / confirmar entrega sigue funcionando sin HTTP 500, y que `/notificaciones` o `/mis-incentivos` muestran degradación controlada.
3. **Recuperar servicio:** `action: start` · `service: servicio-notificaciones`
4. Mostrar en **CloudAMQP** / **Grafana Cloud** / `/notificaciones` que consume los mensajes encolados y regulariza el estado sin pérdida de datos.

**Por Azure Portal *Run Command* o SSH (Vías B y C):**
```bash
# 1. Apagar servicio accesorio:
cd /home/azureuser/donatrack && docker compose -f docker-compose.cloud.yml --env-file .env.cloud stop servicio-notificaciones

# 2. Volver a encender y comprobar consumo de colas:
cd /home/azureuser/donatrack && docker compose -f docker-compose.cloud.yml --env-file .env.cloud start servicio-notificaciones
cd /home/azureuser/donatrack && docker compose -f docker-compose.cloud.yml --env-file .env.cloud logs --tail=50 servicio-notificaciones
```

---

### 4.3 Verificaciones de Seguridad, Rate Limit y gRPC-Web desde Cualquier Terminal (`curl`)

Estos comandos corren desde **cualquier computadora con Internet** (Windows PowerShell, Linux o macOS, sin SSH ni credenciales):

```bash
# 1. HTTPS + cabeceras de seguridad + cookie Secure/HttpOnly (ADR-003):
curl -sSI https://donatrack-g04.duckdns.org/

# 2. Flujo de Error 1 (401 fail-fast en el API Gateway sin token JWT — ADR-001):
curl -sSi https://donatrack-g04.duckdns.org/api/donaciones

# 3. Endpoint público + header de Rate Limit respaldado en Redis Cloud:
curl -sSi https://donatrack-g04.duckdns.org/api/categorias | head -n 20

# 4. Prueba directa de gRPC-Web sobre HTTPS (Caddy -> API Gateway -> Eureka -> Logística H2C :9090 -> Atlas):
printf '\x00\x00\x00\x00\x00' | curl -sS -D - -o /dev/null -X POST \
  https://donatrack-g04.duckdns.org/com.donatrack.logistica.grpc.CamionTrackingService/ObtenerDashboardUbicaciones \
  -H "Content-Type: application/grpc-web+proto" \
  -H "Accept: application/grpc-web+proto" \
  -H "X-Grpc-Web: 1" \
  --data-binary @-

# 5. Aislamiento de puertos internos (ADR-004): debe fallar por timeout/rechazo en :8080..8086 y :8761:
curl -m 3 http://20.80.21.245:8081/actuator/health
```

---

### 4.4 Ver la UI de n8n (Flujo 8 — Difusión Social en Mastodon)

Por seguridad, `n8n` escucha únicamente en `127.0.0.1:5678` dentro de la VM. Para mostrar sus ejecuciones en vivo:
```bash
ssh -i ~/.ssh/donatrack_azure_ed25519 -L 5678:127.0.0.1:5678 azureuser@20.80.21.245
```
Luego abrir **[http://localhost:5678](http://localhost:5678)** en el navegador.

---

### 4.5 Ver Estado, Memoria y Logs en la VM

- **GitHub Actions (Vía A):** `action: status` · `service: all` (o `action: logs` · `service: <modulo>`).
- **Azure Run Command / SSH (Vías B y C):**
```bash
cd /home/azureuser/donatrack && docker compose -f docker-compose.cloud.yml --env-file .env.cloud --profile simulador ps && free -h
```

---

### 4.6 Recargar Seeds Limpios en TiDB Cloud y MongoDB Atlas (Antes de la Demo)

> **Atención:** borra y recrea las tablas en TiDB Cloud y las colecciones en MongoDB Atlas con los datos semilla originales.

```bash
cd /home/azureuser/donatrack && bash deploy/scripts/seed-cloud.sh .env.cloud --yes
# Reiniciar servicio-notificaciones para recrear la tabla outbox_notificacion si fue limpiada:
cd /home/azureuser/donatrack && docker compose -f docker-compose.cloud.yml --env-file .env.cloud restart servicio-notificaciones
```

---

### 4.7 Hacer un Fix y Redeployar (Desde Cualquier PC)

- **Automático (recomendado):** hacer `git commit` y `git push` a la rama `entrega_6`. GitHub Actions detecta qué módulo cambió (`frontend`, `servicio-donaciones`, etc.) y reconstruye/despliega **solo ese servicio en ~35–45 s** preservando `.env.cloud`.
- **Manual desde GitHub Actions:** `action: deploy` · `service: <modulo>` (o `all`).
- **Manual dentro de la VM (SSH o Azure Run Command):**
```bash
bash /home/azureuser/donatrack/deploy/scripts/redeploy.sh frontend
# O todo el stack:
bash /home/azureuser/donatrack/deploy/scripts/redeploy.sh
```

---

### 4.8 Encender / Apagar la VM de Azure (Cuidar Crédito Estudiantil)

- **Desde navegador:** [portal.azure.com](https://portal.azure.com/) → `donatrack-vm` → **Iniciar** / **Detener**.
- **Desde Azure CLI (si está instalada):**
```bash
az vm start -g rg-donatrack -n donatrack-vm
az vm deallocate -g rg-donatrack -n donatrack-vm
```

---

## 5. Guión Rápido de los 12 Flujos Oficiales de la Entrega Final

| Flujo | Cómo demostrarlo en `https://donatrack-g04.duckdns.org` | Qué verificar / destacar |
| :--- | :--- | :--- |
| **1. Migración masiva CSV (>10k) + primer acceso** | Login como `admin` → sección Donantes → importar `docs/donantes_import_20000_UTF8_BOM.csv` | Carga asincrónica sin timeout (ruta `-uploads` de 50 MB), sincronización por `auth.topic` y `eventos`, login con usuario migrado |
| **2. Declaración de necesidades** | Login como `comedor.escobar` → Mis Necesidades → crear 1 extraordinaria (con motivo y límite) + 1 recurrente (`SEMANAL`/`MENSUAL`) | Cobertura inicial 0%, distinción visual entre cierre definitivo vs. renovación periódica |
| **3. Recepción y segmentación automática** | Login como `admin` → Registrar donación mixta con foto (subida a Supabase CDN) | Un único formulario segmenta automáticamente por subcategoría/estado/vencimiento; todas quedan `EN_DEPOSITO` |
| **4. Matchmaking y asignación** | Login como `admin` → Asignaciones / Matchmaking → calcular rankings y confirmar asignación | Muestra ambos algoritmos (**Compatibilidad Semántica** + **Prioridad a Sub-atendidos**) + **Coincidencias** vía GraphQL; pasa a `ASIGNACION_REALIZADA` y dispara RabbitMQ a Logística, Incentivos y Notificaciones |
| **5. Planificación logística e inicio de recorrido** | 1) `admin` → Logística → planificar rutas (planificador externo + webhook HMAC). 2) `carlos.chofer` → `/chofer/rutas` → iniciar traslado | Lotes ≤100, Transactional Inbox en MongoDB, transición `LISTA_PARA_ENTREGAR` → `EN_TRASLADO` + notificación con enlace al mapa |
| **6. Monitoreo en vivo (gRPC) y confirmación** | 1) Encender `script-camiones` (Sección 4.1). 2) Login como `laura.gomez` → `/mis-donaciones` (ver camión moviéndose en vivo). 3) Login como entidad destino → confirmar recepción con foto. 4) Abrir `/home` y `/donaciones/mapa` en incógnito | En DevTools Network mostrar `POST .../SeguirCamiones` (`application/grpc-web+proto`, streaming sin recarga); foto almacenada en Supabase CDN; visible públicamente sin login |
| **7. Verificación de cobertura de necesidad** | Login como entidad beneficiaria → ver necesidad tras entrega parcial y tras entrega completa | Parcial mantiene abierta con saldo restante; completa marca "Satisfecha" y cierra extraordinaria (recurrente renueva en período siguiente) |
| **8. Gamificación, n8n y ranking mensual** | 1) `laura.gomez` → `/mi-impacto` y `/mis-incentivos`. 2) Completar misión → otorga insignia → `n8n` genera tarjeta (Browserless) y publica en Mastodon. 3) `admin` → `/rankings` | Trazabilidad completa en **Grafana Cloud** (mismo `trace_id` cruzando Gateway → Incentivos → RabbitMQ → Notificaciones) |
| **E1. Seguridad y control de accesos (401/403)** | 1) Sin login entrar a `/admin` → redirect `/login`. 2) Como `laura.gomez` entrar a `/admin` → `/forbidden` (403). 3) `curl` sin token a `/api/donaciones` → **401**; con token de donante a endpoint admin → **403** | Defensa en Profundidad (`ADR-001`): validación en Frontend, API Gateway y cada microservicio; cero mutaciones |
| **E2. Validación de datos inconsistentes (400)** | Intentar registrar bien perecedero con fecha pasada o necesidad con cantidad `<= 0` / campos vacíos | Bloqueado en formulario (mensajes claros por campo) y rechazado con HTTP `400` en backend |
| **E3. Entrega fallida y retorno a depósito** | `carlos.chofer` (o entidad) → reportar falla con motivo obligatorio → `admin` ve alerta y la devuelve a depósito | Estado `ENTREGA_FALLIDA`, notificación a Entidad + Donante + broadcast a Admins, sincronización `donacion.devuelta` y regreso a `EN_DEPOSITO` para replanificación (`ADR-029`) |
| **Resiliencia (Parte III)** | Apagar `servicio-notificaciones` (Sección 4.2) → registrar/asignar donación → abrir `/notificaciones` → volver a encender | Operación principal exitosa sin HTTP 500, degradación explícita en UI (`ADR-031`), recuperación automática consumiendo colas en CloudAMQP |

---

## 6. Resumen para la Defensa Oral (Arquitectura y 3 Ejes de Cátedra)

### Topología Multi-Cloud en Producción (`ADR-032`)
- **Cómputo (`Azure VM` + Docker Compose + Caddy):** 8 microservicios Java 21 + `n8n` interno + `otel-collector` + `autoheal` en red privada Docker (`donatrack-internal`), con terminación TLS automática (Let's Encrypt) y únicamente puertos `80`/`443` expuestos (`ADR-004`). Se descartó Kubernetes por sobreingeniería y consumo fijo de presupuesto sobre el crédito estudiantil, y PaaS por contenedor por incompatibilidad con Eureka y el doble puerto HTTP/gRPC-H2C (`8083`/`9090`) de `servicio-logistica`.
- **Persistencia políglota y mensajería desacopladas en servicios gestionados Always Free:** TiDB Cloud Starter (MySQL 8 + TLS), MongoDB Atlas M0 (Morphia ODM), Redis Cloud (Rate Limit reactivo), CloudAMQP LavinMQ (`amqps://`), Supabase Storage + CDN y Grafana Cloud (OTLP).

### Los 3 Ejes Arquitectónicos
1. **Autenticación y Autorización (Defensa en Profundidad — `ADR-001`):**
   `Navegador (HttpSession + Cookie Secure/HttpOnly)` → `Frontend (Interceptores de rol + RestClient Bearer + X-Forwarded-For)` → `API Gateway (Rate Limit Redis por usr:<id> verificado + FiltroAutenticacionJwt fail-fast 401 + Circuit Breaker/Hardening)` → `Microservicios (JwtAuthenticationFilter + @SoloAdmin / @RolesPermitidos / @JwtUser + control anti-IDOR)`.
2. **Integraciones Asincrónicas (RabbitMQ / AMQP 0-9-1):**
   - `eventos` (Direct): desacoplamiento total hacia `servicio-notificaciones` + patrón **Transactional Outbox** (`ADR-014`).
   - `donaciones.topic` (Topic): coreografía del ciclo de vida entre Donaciones, Logística e Incentivos + **Transactional Inbox** en Logística (`ADR-016`).
   - `auth.topic` (Topic): alta masiva CSV (`usuario.crear` / `usuario.registrado`).
   - `coordenadas.exchange` (Direct): ingesta de telemetría GPS de flota.
3. **Geolocalización en Tiempo Real (gRPC + gRPC-Web):**
   `script-camiones` (rutas reales OSRM) → `coordenadas.exchange` → `servicio-logistica` (persiste en MongoDB Atlas + `CamionStreamDispatcher` + Netty gRPC `SeguirCamiones` en `:9090` registrado en Eureka) → `api-gateway` (`GrpcWebH2cRoutingFilter` H2C sin buffering) → `Caddy` (`flush_interval -1` sobre HTTPS) → `frontend` (`grpc-camiones-client.js` + Leaflet en memoria sin persistencia local).
