# CLAUDE.md — Puente hacia el Harness Estándar del Repositorio

Este repositorio sigue el estándar abierto de instrucciones y skills en `AGENTS.md` y `.agents/`.

Al comenzar cualquier tarea:
1. Leer y cumplir estrictamente [`AGENTS.md`](./AGENTS.md) en la raíz del proyecto.
2. Si trabajás dentro de `frontend/`, `api-gateway/` o `servicio-logistica/`, leer también el `AGENTS.md` local de ese módulo.
3. Antes de ejecutar tareas especializadas (planificación, estándares Java/SpotBugs, tests, verificación Maven/Docker, seguridad, RabbitMQ, gRPC o flujos E2E), consultar y aplicar la skill correspondiente en `.agents/skills/<nombre>/SKILL.md`.
4. Consultar arquitectura y flujos de entrega bajo demanda en `.agents/references/`.
