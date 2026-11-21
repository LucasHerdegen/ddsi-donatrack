---
name: security-audit
description: >-
  Audits authentication, JWT validation, RBAC (401/403), Redis rate limiting, input validation,
  and hardcoded secrets across DonaTrack microservices and frontend. Use when hardening security,
  adding protected routes, investigating 401/403/429 behavior, or preparing Flujo de Error 1 and 2.
---

# Auditoría de Seguridad, RBAC e Higiene de Secretos (DonaTrack)

Verifica y fortalece los controles de seguridad exigidos para la Entrega 6 y la Entrega Final (Flujo de Error 1, Flujo de Error 2, Rate Limiting y protección de credenciales).

## Checklist de Auditoría

### 1. Higiene de Secretos y Credenciales
Ejecutar el escáner estático incluido en la skill:

```bash
node .agents/skills/security-audit/scripts/scan-secrets.mjs
```

- Reemplazar cualquier secreto real encontrado (SendGrid API key, Twilio SID/AuthToken, JWT secret, OAuth2 client-secret, Mongo/MySQL prod passwords) por referencias `${ENV_VAR:placeholder_dev}` y documentar en `*.env.example`.
- Nunca imprimir valores de `.env` ni commitear archivos `.env` / `.env.*`.

### 2. Autenticación (401) y Autorización por Rol (403) — Flujo de Error 1
Consultar [architecture-and-messaging.md](../../references/architecture-and-messaging.md) y verificar en cada capa:
- **`frontend` (`WebMvcConfig.java` + `AdminAuthInterceptor.java`):**
  - Toda vista exclusiva de `ADMIN` (`/admin/**`, `/camiones/**`, `/asignaciones/**`, `/donantes/**`, `/rankings/**`, etc.) debe estar registrada en `AdminAuthInterceptor` (redirect a `/forbidden` → `403`).
  - Vistas que requieren sesión (`DONANTE`, `ENTIDAD_BENEFICIARIA`) deben redirigir a `/login` si `session.sesion == null`.
- **Microservicios backend:**
  - `servicio-donaciones`: verificar `JwtAuthenticationFilter` (`excludedPaths` mínimo indispensable) y `@SoloAdmin` (`AdminAuthorizationInterceptor` → `403`).
  - `servicio-notificaciones`: verificar `JwtAuthenticationFilter` y que un usuario solo acceda a sus propias notificaciones/medios de contacto.
  - `servicio-incentivos` y `servicio-logistica`: auditar endpoints sensibles (alta/baja de camiones, generación manual de rankings, cambios de estado de entregas) para asegurar que no queden expuestos sin validación JWT/rol ante llamadas directas (ej. Postman).
- **Integridad:** comprobar que una petición rechazada con `401` o `403` **nunca** modifique el estado de la base de datos.

### 3. Rate Limiting (`api-gateway`)
- Verificar `FiltroRateLimitGlobal` + Redis (`ratelimit.habilitado=true`).
- Confirmar que `/api/auth/**` aplica cooldown escalonado (`60s` → `600s` → `3600s`) tras `10` intentos fallidos y devuelve HTTP `429` con headers `X-Rate-Limit-Remaining: 0` y `Retry-After`.
- Confirmar que `frontend/RestClientConfig` propaga `X-Forwarded-For` y maneja `429` mediante `RateLimitExceptionHandler` → `error/429.html`.

### 4. Validación de Entrada (Flujo de Error 2)
- Toda validación de formulario en `frontend` (`@Valid` + `BindingResult`) **debe duplicarse** en el DTO/servicio backend correspondiente (nunca confiar solo en el navegador).
- Casos obligatorios: bienes perecederos con fecha de vencimiento pasada, cantidades ≤ 0, campos obligatorios vacíos, `ObjectId` inválidos en MongoDB (`servicio-logistica`).

## Formato de Reporte
- **Hallazgos de Secretos:** Resultado de [scan-secrets.mjs](./scripts/scan-secrets.mjs) (archivo, línea, tipo, sin exponer el valor completo del secreto).
- **Cobertura Auth/RBAC:** Tabla módulo × protección (401/403) y brechas encontradas.
- **Acciones recomendadas / aplicadas:** Priorizadas por severidad (Crítica / Alta / Media).
