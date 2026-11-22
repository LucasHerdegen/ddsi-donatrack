---
name: implementation-plan
description: >-
  Guides architectural analysis and implementation planning before writing code in DonaTrack.
  Use whenever the user requests a new feature, endpoint, UI flow, refactoring, or cross-service
  integration, unless the user explicitly asks to skip planning and implement directly.
---

# Plan de Implementación Arquitectónica (DonaTrack)

Evita generar código apresurado asegurando alineación sobre arquitectura de microservicios, contratos, seguridad, persistencia políglota y resiliencia antes de editar archivos fuente.

## Instrucciones paso a paso

1. **Pausa de código:** No editar ni generar archivos fuente (`.java`, `.html`, `.xml`, `.yml`, `.proto`) durante esta fase.
2. **Inspeccionar contexto real:**
   - Identificar los módulos afectados en el monorepo (`frontend`, `api-gateway`, `servicio-*`, `script-camiones`).
   - Consultar [architecture-and-messaging.md](../../references/architecture-and-messaging.md) y los `AGENTS.md` de los módulos involucrados.
   - Si aplica a los flujos de Entrega Final, revisar [final-delivery-flows.md](../../references/final-delivery-flows.md).
3. **Evaluar alternativas (2 a 3 opciones):**
   - Si el usuario propuso un enfoque técnico, evaluarlo críticamente contra el stack real (Spring Boot 3.4, WebFlux en Gateway, Morphia en Logística, RabbitMQ async vs REST sync, gRPC).
   - Comparar pros y contras (acoplamiento, resiliencia ante caídas de servicios, impacto en `api-gateway`, impacto en `seeds/`).
4. **Clarificar dudas antes de empezar (obligatorio):**
   - Si existen ambigüedades de diseño, alcance, seguridad o trade-offs, **preguntarle explícitamente al usuario antes de empezar a codificar** (usando preguntas claras con una opción recomendada y sin inventar preferencias).
   - Identificar "puntos ciegos":
     - **Seguridad/RBAC:** ¿Requiere JWT, `@SoloAdmin`, `AdminAuthInterceptor` o ruta nueva en `api-gateway`?
     - **Mensajería:** ¿Exchanges/routing keys ya existentes en `donaciones.topic`, `auth.topic`, `eventos` o `coordenadas.exchange`?
     - **Validación y errores:** ¿Cumple Flujo de Error 1 (401/403) y 2 (400 en front y back)?
     - **Resiliencia:** ¿Qué pasa si el servicio dependiente está caído?
     - **Testing y SpotBugs:** ¿Qué tests JUnit 5 (Happy + Failing Path) se agregarán y qué riesgo de `EI_EXPOSE_REP` existe?

5. **Registrar ADRs en `docs/ADRs.md` (obligatorio ante decisiones arquitectónicas):**
   - Toda decisión de arquitectura acordada durante el plan o la implementación (seguridad/AuthN/AuthZ, gateway, resiliencia, mensajería, persistencia, protocolos o despliegue) debe documentarse como un nuevo ADR numerado en [docs/ADRs.md](../../../docs/ADRs.md) (o actualizar el estado del ADR previo si lo reemplaza), incluyendo Contexto, Decisión, Alternativas Consideradas, Consecuencias y Referencias.

## Formato de Salida

Responder de forma concisa con esta estructura:

- **Evaluación del enfoque:** Resumen del objetivo y módulos involucrados.
- **Opciones arquitectónicas:** 2–3 alternativas con pros y contras concretos.
- **Impacto transversal:** Seguridad/RBAC, rutas Gateway, RabbitMQ/gRPC, seeds y resiliencia.
- **Dudas clave (si hay):** Preguntas concretas antes de implementar.
- **ADR a registrar:** Título/alcance del ADR que se documentará en `docs/ADRs.md` si implica una decisión arquitectónica.
- **Recomendación:** Camino sugerido y pasos de ejecución propuestos.
