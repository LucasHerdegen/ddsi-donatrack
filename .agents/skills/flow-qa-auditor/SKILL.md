---
name: flow-qa-auditor
description: >-
  Audits any DonaTrack user flow, screen, or feature end-to-end as a strict QA reviewer
  without needing reminders. Automatically covers happy path, failure/validation paths,
  RBAC security (401/403), zero raw errors on screen or console, visual/color/UX consistency,
  and backend/RabbitMQ logs. Runs in audit-only mode: reports findings with severity and
  proposes concrete fixes that require manual user approval before editing code.
  Use whenever the user asks to test, review, verify, or QA a flow, screen, form, or feature
  (e.g., "probá el flujo X", "revisá esta pantalla", "testeá...", "auditá el flujo de...").
---

# Auditor QA de Flujos End-to-End (DonaTrack)

Protocolo estricto y reproducible para probar cualquier flujo, pantalla o funcionalidad de DonaTrack de punta a punta.

> **Regla de Oro — Modo Solo Auditoría:**
> Durante la auditoría **NO editar código de aplicación**. El objetivo es encontrar todos los problemas con evidencia real, reportarlos con claridad y proponer soluciones concretas que requieran **aprobación manual explícita del usuario** antes de tocar archivos.

---

## Paso 0 — Selección de Entorno y Pre-vuelo Obligatorio

1. **Detectar el entorno objetivo (Local vs. Nube/Producción):**
   - **Modo Nube** *(activar automáticamente cuando el usuario pida probar "en la nube", "en producción", "cloud", "desplegado" o mencione `donatrack-g04.duckdns.org`)*:
     - **URL Web (navegador):** `https://donatrack-g04.duckdns.org`
     - **URL API Gateway / GraphQL / gRPC-Web:** `https://donatrack-g04.duckdns.org/api/...` (mismo origen HTTPS detrás de Caddy; sin puertos `:8085`/`:8086`).
     - **Pre-vuelo cloud:** verificar con `curl` que `https://donatrack-g04.duckdns.org/home` y `https://donatrack-g04.duckdns.org/api/categorias` respondan `200 OK` (con header `X-Rate-Limit-Remaining`). Si la clave SSH local está disponible (`~/.ssh/donatrack_azure_ed25519`), también comprobar `docker compose -f docker-compose.cloud.yml --env-file .env.cloud ps` en `azureuser@20.80.21.245`.
     - **Navegación obligatoria:** al delegar al subagente `browser`, indicarle explícitamente navegar a **`https://donatrack-g04.duckdns.org/...`** (nunca a `localhost:8085`).
   - **Modo Local** *(por defecto si el usuario no menciona la nube)*:
     - **URL Web:** `http://localhost:8085` · **URL API Gateway:** `http://localhost:8086`
     - **Pre-vuelo local:**
       ```bash
       node .agents/skills/docker-verify/scripts/check-stack-health.mjs
       ```
   Si algún servicio requerido para el flujo está caído (o la VM de Azure está apagada), reportarlo como `BLOQUEADO` antes de continuar.
2. Si el flujo corresponde a uno de los 12 flujos oficiales de Entrega Final, consultar [final-delivery-flows.md](../../references/final-delivery-flows.md) (y `docs/GUIA-ENTREGA-FINAL.md` en modo nube) para actor, credenciales de `seeds` y criterios obligatorios.
3. Identificar explícitamente:
   - Entorno elegido (`Local` o `Nube — https://donatrack-g04.duckdns.org`).
   - Actor(es) y credenciales de prueba a usar.
   - Rutas web y endpoints de API involucrados en el entorno seleccionado.
   - Servicios/contenedores de backend y colas RabbitMQ/CloudAMQP tocados por el flujo.

---

## Paso 1 — Matriz Mínima Obligatoria de Pruebas

Todo flujo auditado **debe** pasar por estas tres sub-etapas. No alcanza con probar solo el camino feliz.

### 1A. Happy Path Real (UI + Persistencia)
- Ejecutar el flujo completo en un navegador real (delegando la interacción UI al subagent `browser`; nunca saltear la UI usando solo `curl`).
- Completar la operación con datos válidos.
- **Recargar la página (F5)** tras completar la acción para verificar persistencia real en backend/DB y confirmar que el estado visible coincide con el esperado.

### 1B. Failure Paths y Casos Borde
Ejecutar al menos las pruebas negativas aplicables al flujo:
- **Campos obligatorios vacíos:** enviar el formulario sin completar campos requeridos.
- **Datos inválidos de dominio:** cantidades `<= 0`, fechas de vencimiento pasadas en bienes perecederos, formatos de email/teléfono/archivo inválidos, valores extremos.
- **Validación doble (Front + Back):**
  - Confirmar que la UI bloquea con mensajes claros por campo y conserva una experiencia limpia.
  - Confirmar que una llamada directa al API Gateway (`http://localhost:8086/api/...` en local o `https://donatrack-g04.duckdns.org/api/...` en nube) con el mismo payload inválido devuelve **HTTP 400** y no persiste registros basura.
- **Casos borde de interacción:** cancelar a mitad del flujo, doble click en botones de envío si corresponde, y comportamiento con listas/estados vacíos.

### 1C. Seguridad y Control de Accesos (RBAC)
- **Sin sesión (anónimo):** abrir la ruta web protegida sin estar logueado → debe redirigir a `/login`; llamar al endpoint del API Gateway sin `Authorization` (o con JWT expirado) → **HTTP 401**.
- **Rol insuficiente:** abrir la ruta web o llamar al API con un usuario autenticado de rol distinto al permitido → vista `/forbidden` o **HTTP 403**.
- *(Si la vista es intencionalmente pública, ej. `/` o `/donaciones/mapa`, confirmar que carga completa sin login y no filtra datos privados.)*

---

## Paso 2 — Cero Errores Crudos (FAIL Automático)

Cualquiera de estos síntomas marca el flujo como **FAIL** de inmediato, aunque la operación de negocio haya guardado el dato:

- **En pantalla:** `Whitelabel Error Page`, stack traces de Java/Thymeleaf, JSON crudo impreso en HTML, páginas en blanco, HTTP `500`.
- **Valores rotos en UI:** textos `null`, `undefined`, `NaN`, placeholders sin resolver (`${...}`), o nombres técnicos/enums crudos (ej. `ASIGNACION_REALIZADA`) donde debería haber una etiqueta legible para el usuario.
- **Consola y Red del navegador:** cualquier `console.error`, excepción JS no capturada (`Uncaught`), assets `404` (JS, CSS, imágenes, íconos) o llamadas XHR/fetch con `500`.

---

## Paso 3 — Auditoría Visual, Colores y UX

Consultar la lista de criterios en [ui-ux-checklist.md](./references/ui-ux-checklist.md) e inspeccionar los screenshots reales capturados por el navegador en:
- **Desktop** (ancho estándar) y **Mobile** (`~375px` cuando aplique a la pantalla).

Verificar especialmente:
1. Paleta y tipografía consistentes con DonaTrack (`primary #4f46e5`, `accent #f43f5e`, fuente `Inter`, contraste legible WCAG AA).
2. Badges de estado, botones y tablas con estilos uniformes respecto al resto de la app.
3. Feedback visual claro en éxito, error y carga (toasts/banners/mensajes por campo).
4. Layout prolijo: sin overflow horizontal, sin textos cortados ni solapamientos, y modales sin bugs de `z-index` con el header sticky.
5. Idioma español consistente (sin mezcla accidental de etiquetas técnicas o en inglés).

---

## Paso 4 — Verificación "Bajo el Capó" (Logs + RabbitMQ / CloudAMQP)

Al terminar las pruebas en navegador, verificar que no hubo fallos silenciosos en backend:

- **En Modo Local:**
  ```bash
  node .agents/skills/flow-qa-auditor/scripts/check-flow-health.mjs --since 5m <servicios_involucrados>
  ```
- **En Modo Nube (VM Azure `20.80.21.245`):**
  Si hay acceso SSH disponible, consultar los logs de los contenedores en la VM durante los últimos 5 minutos (o usar Grafana Cloud `https://radiantpetrel2491.grafana.net` / GitHub Actions `action: logs`):
  ```bash
  ssh -i ~/.ssh/donatrack_azure_ed25519 azureuser@20.80.21.245 "cd ~/donatrack && docker compose -f docker-compose.cloud.yml --env-file .env.cloud logs --since 5m <servicios_involucrados>"
  ```

Revisar:
- Ausencia de `ERROR`, `Exception`, `NullPointerException` o timeouts inesperados en los logs de los contenedores durante la ventana de la prueba.
- Si el flujo publica eventos asincrónicos en RabbitMQ / CloudAMQP, confirmar que las colas drenaron sin quedar mensajes trabados o sin ack.
- Registrar en el reporte si quedaron datos de prueba creados durante la corrida (especialmente importante en **Modo Nube** sobre TiDB Cloud y MongoDB Atlas; nunca recargar seeds en producción sin confirmación explícita).

---

## Paso 5 — Reglas Anti-Alucinación y Formato de Reporte

- **Evidencia obligatoria:** Prohibido marcar `PASS` basándose únicamente en la lectura del código fuente. Cada dimensión debe respaldarse con evidencia verificada (observación visual en navegador/screenshot, código HTTP real o salida de logs).
- **Honestidad ante bloqueos:** Si un paso no se pudo ejecutar (por falta de seed, servicio caído o dependencia externa), marcarlo `BLOQUEADO` explicando la causa exacta.

### Formato Obligatorio del Reporte Final

Presentar siempre la salida con esta estructura:

1. **Veredicto General:** `PASS` | `PASS CON OBSERVACIONES` | `FAIL` | `BLOQUEADO`
2. **Resumen por Dimensión:**
   | Dimensión | Estado | Evidencia breve |
   | :--- | :---: | :--- |
   | Happy Path (UI + Persistencia) | PASS / FAIL / BLOQUEADO | ... |
   | Failure Paths y Validación (Front + Back) | PASS / FAIL / BLOQUEADO | ... |
   | Seguridad y RBAC (401/403) | PASS / FAIL / BLOQUEADO | ... |
   | Cero Errores Crudos (UI / Consola / Red) | PASS / FAIL / BLOQUEADO | ... |
   | UI/UX, Colores y Responsive | PASS / FAIL / BLOQUEADO | ... |
   | Backend, Logs y Mensajería Async | PASS / FAIL / BLOQUEADO | ... |

3. **Hallazgos y Propuestas de Solución (Pendientes de Aprobación):**
   Si no hay hallazgos, indicarlo explícitamente. Si los hay, listarlos ordenados por severidad (`Blocker` → `Mayor` → `Menor`) con ID secuencial (`H-01`, `H-02`, ...):
   - **`[H-01] [Severidad: Blocker|Mayor|Menor]` Título corto**
     - **Observado:** qué ocurrió exactamente.
     - **Esperado:** qué debería ocurrir.
     - **Reproducción:** pasos mínimos (usuario, ruta, datos).
     - **Ubicación probable:** archivo(s), plantilla o endpoint sospechoso.
     - **Solución propuesta:** cambio técnico concreto sugerido (sin aplicar).

4. **Datos de prueba generados:** listar brevemente si quedaron registros creados en DB durante la auditoría.
5. **Confirmación manual:** cerrar preguntando explícitamente al usuario qué hallazgos aprueba corregir antes de modificar cualquier archivo (ej.: *"¿Querés que aplique las soluciones propuestas para todos los hallazgos, o solo algunos (por ejemplo H-01 y H-02)?"*).
