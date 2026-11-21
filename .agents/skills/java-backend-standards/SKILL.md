---
name: java-backend-standards
description: >-
  Enforces DonaTrack Java 21, Spring Boot 3.4, Google Checkstyle, and SpotBugs (Max/Low)
  coding standards. Use when writing, reviewing, or refactoring Java code, fixing Checkstyle
  or SpotBugs violations, or auditing imports and defensive copies across Maven modules.
---

# Estándares Java 21, Checkstyle y SpotBugs (DonaTrack)

Garantiza que todo código Java en el monorepo sea idiomático, consistente con `checkstyle.xml` y apruebe SpotBugs (`effort=Max`, `threshold=Low`) en `mvn clean verify`.

## Reglas Obligatorias

1. **Cero FQNs en el cuerpo del código:** Prohibido usar nombres calificados como `java.util.List<String>` o `org.springframework.http.ResponseEntity` dentro de clases/métodos. Declarar siempre el `import` en cabecera y usar el nombre simple.
2. **Imports explícitos sin wildcards:** Prohibido `import java.util.*;` o `import static ...*;`.
3. **Orden de imports (`CustomImportOrder`):**
   - Bloque 1: `import static ...;` ordenados alfabéticamente.
   - Una línea en blanco.
   - Bloque 2: resto de `import ...;` ordenados alfabéticamente.
4. **Formato (`checkstyle.xml`):**
   - Indentación: **2 espacios** (continuación: **4 espacios**), **cero tabs**.
   - Fin de línea: **Unix LF (`\n`)**.
   - Longitud máxima de línea: **100 caracteres** (excepto `package`, `import` y URLs).
   - Llaves obligatorias en `if`/`else`/`for`/`while`/`do` (`NeedBraces`).
   - `switch` debe incluir rama `default` (`MissingSwitchDefault`).
   - Sin bloques `catch` vacíos salvo que la excepción se llame `expected` con comentario justificado (`EmptyCatchBlock`).
5. **Cumplimiento estricto de SpotBugs (`effort=Max`, `threshold=Low`):**
   - `EI_EXPOSE_REP` / `EI_EXPOSE_REP2`: En getters/constructores de colecciones o fechas mutables, usar copias defensivas (`List.copyOf(...)`, `new ArrayList<>(...)`) o tipos inmutables (`record`, `LocalDate`, `LocalDateTime`, `Instant`).
   - Si un caso particular requiere exponer referencia mutable (ej. form backing objects de Thymeleaf), documentar el motivo técnico en `spotbugs-exclude.xml` antes de excluir.
   - Cerrar todo `InputStream`/`Reader`/conexión con `try-with-resources`.
   - Evitar `System.out.println` en servicios Spring: usar SLF4J (`@Slf4j` o `LoggerFactory`).
   - **Nunca** editar clases autogeneradas en `target/generated-sources/`.

## Validación Rápida

Ejecutar el script verificador sobre los archivos Java modificados (o sobre un módulo puntual):

```bash
node .agents/skills/java-backend-standards/scripts/check-java-style.mjs
# o sobre un módulo/archivo específico:
node .agents/skills/java-backend-standards/scripts/check-java-style.mjs servicio-donaciones
```

Luego confirmar SpotBugs en el módulo afectado:

```bash
mvn test-compile spotbugs:check -pl <modulo>
```

## Criterio de Aceptación
- El script [check-java-style.mjs](./scripts/check-java-style.mjs) finaliza sin violaciones.
- `mvn test-compile spotbugs:check -pl <modulo>` finaliza con `BUILD SUCCESS`.
