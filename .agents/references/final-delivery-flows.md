# Flujos Mínimos Esperados — Entrega Final DonaTrack

Mapa operativo de los 12 flujos oficiales definidos en `docs/[DDSI UTN] TPA 2026 - Entrega final - Flujos mínimos esperados.md`, cruzados con usuarios y datos precargados de `seeds/README.md`.

---

## Credenciales de Prueba (Seeds)

- **Administradores (`admin123`):** `admin` (`admin@donatrack.org`), `coordinador.deposito`
- **Donantes (`password123`):**
  - `laura.gomez` (Transformador Top 1 — Donación #11 `EN_TRASLADO` en Camión 1)
  - `martin.rodriguez` (Sostenedor — Donación #13 `EN_TRASLADO` en Camión 2)
  - `sofia.lopez` (Transformador Top 2 — Donación #16 `EN_TRASLADO` en Camión 3, Donación #9 `VENCIDA`)
  - `lucas.fernandez` (Sostenedor Top 3 — Donación #10 `ENTREGA_FALLIDA`)
  - `arcos.plateados`, `techcorp.sa`, `supermercados.elahorro` (Personas jurídicas)
- **Entidades Beneficiarias (`password123`):** `comedor.escobar`, `escuela.rural10`, `hospital.gandulfo`, `hogar.sanmartin`
- **Choferes (`password123`):** `carlos.chofer` (`carlos.chofer@donatrack.org`), `maria.chofer` (`maria.chofer@donatrack.org`)

---

## Parte I — Flujos Principales (Caminos Felices)

| # | Flujo | Actores | Módulos Involucrados | Criterios de Éxito |
| :-: | :--- | :--- | :--- | :--- |
| **1** | Migración masiva CSV (>10k filas) y primer acceso | Admin, Donante | `frontend`, `servicio-donaciones`, `servicio-autenticacion`, `servicio-notificaciones`, RabbitMQ (`auth.topic`, `eventos`) | Procesa CSV >10.000 filas sin timeout; actualiza existentes / crea nuevos; envía credenciales; login exitoso del donante nuevo |
| **2** | Declaración de necesidades (extraordinaria + recurrente) | Entidad Beneficiaria | `frontend`, `servicio-donaciones` | Registra extraordinaria (cantidad + motivo) y recurrente (periodicidad); cobertura inicial 0%; diferencia visual entre cierre definitivo vs renovación periódica |
| **3** | Recepción y segmentación automática en depósito | Admin | `frontend`, `servicio-donaciones` | Un único formulario con lote mixto + foto → segmenta automáticamente por subcategoría, nuevo/usado y vencimiento; todas quedan `EN_DEPOSITO` |
| **4** | Matchmaking y asignación de destino | Admin | `frontend`, `servicio-donaciones`, `servicio-logistica`, `servicio-notificaciones`, `servicio-incentivos` | Ejecución programada o manual; muestra ranking (semántico + sub-atendidos); confirmación pasa a `ASIGNACION_REALIZADA` y notifica a Entidad y Donante |
| **5** | Planificación logística e inicio de recorrido | Admin, Chofer | `frontend`, `servicio-logistica`, `servicio-donaciones`, `servicio-notificaciones` | Integración con planificador externo (lotes ≤100 + webhook); donaciones pasan a `LISTA_PARA_ENTREGAR`; chofer inicia ruta → `EN_TRASLADO` + notificación con link al mapa |
| **6** | Monitoreo en tiempo real y confirmación de entrega | Entidad, Donante, Anónimo | `script-camiones`, RabbitMQ, `servicio-logistica` (gRPC 9090), `api-gateway`, `frontend` (Leaflet + gRPC-Web), `servicio-donaciones`, `servicio-notificaciones` | Camión se mueve en vivo sin recargar; Entidad confirma recepción + foto → `ENTREGADA`; comprobante al donante; visible en landing pública y `/donaciones/mapa` sin login |
| **7** | Verificación de cobertura de necesidad | Entidad Beneficiaria | `frontend`, `servicio-donaciones` | Cobertura parcial muestra restante y sigue abierta; completa marca "Satisfecha" y cierra extraordinaria; recurrente renueva demanda en período siguiente |
| **8** | Gamificación, difusión social (n8n) y ranking mensual | Donante, Admin | `frontend`, `servicio-incentivos`, `n8n` (`5678`), `servicio-notificaciones` | Panel de impacto + progreso de misiones; al cumplir misión otorga insignia y asciende categoría; n8n genera imagen y publica en red social; admin ve ranking mensual e historial |

---

## Parte II — Flujos de Error y Alternativos

| # | Flujo | Actores | Resultado Obligatorio |
| :-: | :--- | :--- | :--- |
| **E1** | Control de accesos y seguridad | Anónimo / Donante sin permisos | Ruta web protegida → redirect `/login` o `/forbidden` (403); API sin token/expirado → **HTTP 401**; API con rol insuficiente → **HTTP 403**; cero mutaciones de estado |
| **E2** | Carga de datos inconsistentes | Admin, Entidad | Perecedero con fecha de vencimiento pasada o necesidad con cantidad ≤0 / campos vacíos → bloqueado en frontend **y** backend (HTTP 400), mensajes claros por campo, nada persistido |
| **E3** | Entrega no satisfactoria en destino | Chofer, Entidad | Registro con motivo obligatorio → estado `ENTREGA_FALLIDA`; notifica a Entidad, Donante y Admin; marcada para retorno a depósito y replanificación |

---

## Parte III — Resiliencia y Tolerancia a Fallos

- **Escenario:** Apagar deliberadamente un servicio dependiente (ej. `docker compose stop servicio-notificaciones` o `servicio-incentivos`) mientras el resto del stack sigue arriba.
- **Acción:** Ejecutar una operación core (registrar donación, asignar o confirmar recepción).
- **Verificación obligatoria:**
  1. **Operatividad principal:** la operación completa sin HTTP 500 ni pantallas de error crudas.
  2. **Degradación funcional:** se informa con claridad si una función accesoria no está disponible o queda diferida.
  3. **Recuperación:** al ejecutar `docker compose start <servicio>`, consume los mensajes encolados en RabbitMQ y regulariza el estado sin pérdida de datos ni reinicio global.

---

## Parte IV — Ejes de Defensa Oral (Referencia Arquitectónica)

Al diseñar cambios o refactorizaciones, preservar claridad explicativa en estos 3 ejes:
1. **Autenticación y Autorización (Defensa en Profundidad — ADR-001):** recorrido de identidad `Navegador (HttpSession)` → `Frontend (RestClient Bearer + X-Forwarded-For)` → `API Gateway (Rate Limit Redis por userId verificado + FiltroAutenticacionJwt fail-fast 401 + Circuit Breaker/Hardening)` → `Microservicios (JwtAuthenticationFilter + @SoloAdmin / @RolesPermitidos / @JwtUser)`.
2. **Integraciones Asincrónicas (≥2 casos):** (a) Eventos de dominio hacia `servicio-notificaciones` vía exchange `eventos` (desacoplamiento + resiliencia), (b) Ciclo de vida de donaciones (`donaciones.topic`) entre Donaciones, Logística e Incentivos, (c) Alta masiva CSV (`auth.topic`) y telemetría GPS (`coordenadas.exchange`).
3. **Geolocalización en Tiempo Real:** `script-camiones` (OSRM) → RabbitMQ `coordenadas.exchange` → `servicio-logistica` (MongoDB + `CamionStreamDispatcher` + gRPC `SeguirCamiones` en `9090`) → `api-gateway` (proxy H2C/gRPC-Web sin buffering) → `frontend` (`grpc-camiones-client.js` + Leaflet).
