# Instrucciones para GitHub Copilot — DonaTrack

Seguir estrictamente las convenciones y reglas definidas en [`AGENTS.md`](../AGENTS.md) en la raíz del repositorio.

- Al editar archivos dentro de `frontend/`, `api-gateway/` o `servicio-logistica/`, aplicar también el `AGENTS.md` local del módulo.
- Para procedimientos paso a paso (plan de implementación, estándares Java/Checkstyle/SpotBugs, testing JUnit 5, verificación Maven, Docker, seguridad/RBAC, RabbitMQ, gRPC y flujos de entrega final), seguir las skills en `.agents/skills/<nombre>/SKILL.md` y referencias en `.agents/references/`.
- Reglas críticas siempre activas: Java 21, sin FQNs en el cuerpo del código, sin wildcard imports, indentación 2 espacios, Unix LF, SpotBugs limpio (`mvn clean verify`) y cero secretos hardcodeados.
