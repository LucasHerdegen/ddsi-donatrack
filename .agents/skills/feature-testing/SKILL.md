---
name: feature-testing
description: >-
  Guides behavior-driven development and JUnit 5 testing for new features, REST endpoints,
  service rules, reactive gateway filters, and frontend controllers in DonaTrack. Use whenever
  creating or modifying a use case, service, controller, filter, or domain rule.
---

# Desarrollo y Testing Guiado por Comportamiento (JUnit 5 — DonaTrack)

Asegura que cada funcionalidad nueva o corregida cuente con cobertura automatizada real (Happy Path + Failing Paths) antes de considerarse terminada.

## Herramientas del Proyecto
- **JUnit 5** (`org.junit.jupiter.api.*`) — nunca JUnit 4.
- **AssertJ** (`assertThat(...)`) y **Mockito** (`@ExtendWith(MockitoExtension.class)`).
- **Web MVC:** `MockMvc` (`@WebMvcTest` o `MockMvcBuilders.standaloneSetup`).
- **Gateway Reactivo (`api-gateway`):** `StepVerifier` (`reactor-test`) y `WebTestClient`.
- **Persistencia JPA en tests:** H2 en memoria (dependencia ya provista en el root `pom.xml`).

## Instrucciones paso a paso

1. **Analizar el contrato y las reglas del dominio:**
   - Identificar precondiciones, entradas válidas, permisos requeridos (`Rol`) y fallos esperables.
2. **Diseñar el Happy Path:**
   - Escribir primero el test JUnit 5 del escenario exitoso (ej. HTTP `200`/`201`, transición válida de `TipoEstadoDonacion`, publicación en RabbitMQ verificada con `verify(...)`, o renderizado de vista Thymeleaf con modelo esperado).
3. **Diseñar los Failing Paths (mínimo 1–2 casos):**
   - **Datos inválidos (Flujo Error 2):** fecha de vencimiento pasada, cantidad ≤ 0, campos obligatorios vacíos → HTTP `400 Bad Request` o excepción de dominio, verificando que el repositorio **no** persista nada (`verifyNoInteractions` / `never()`).
   - **Seguridad (Flujo Error 1):** sin token o token expirado → `401`, rol insuficiente → `403`.
   - **Recurso inexistente:** ID no encontrado o `ObjectId` mal formado (en `servicio-logistica`) → `404` / `400`.
   - **Resiliencia:** simular timeout o caída de un servicio/cola dependiente y comprobar degradación controlada (sin 500).
4. **Implementar el código mínimo y limpio:**
   - Respetar las reglas de `java-backend-standards` (sin FQNs, sin wildcard imports, limpio para SpotBugs).
5. **Ejecutar el test de forma focalizada:**
   ```bash
   mvn test -pl <modulo> -Dtest=NombreDeLaClaseTest
   ```
6. **Validar módulo completo:**
   ```bash
   mvn verify -pl <modulo>
   ```

## Formato de Reporte
- **Funcionalidad implementada:** Breve descripción y módulo(s).
- **Casos de prueba creados:**
  - *Happy Path:* ...
  - *Failing Path(s):* ...
- **Resultado:** Comando ejecutado y conteo de tests pasados/fallados.
