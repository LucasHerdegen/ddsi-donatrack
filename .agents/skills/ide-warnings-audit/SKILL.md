---
name: ide-warnings-audit
description: >-
  Audits Java modules across DonaTrack to detect IDE-level warnings (javac -Xlint compiler
  warnings, PMD unused/dead code and error-prone patterns, SpotBugs, Checkstyle structural
  issues, and optionally native IntelliJ IDEA Inspector or JetBrains Qodana Community).
  Use when auditing code quality, cleaning up IDE warnings, or reviewing legacy and new code.
---

# Auditoría de Warnings del IDE (DonaTrack)

Consolida en un único reporte priorizado los warnings equivalentes a los del IDE (IntelliJ IDEA) en todo el monorepo o en módulos puntuales, soportando un **modo híbrido**:

1. **Modo rápido / universal (`--mode=fast`, por defecto):** Corre en segundos **con IntelliJ abierto**, sin depender del IDE instalado y 100% compatible con Windows, macOS, Linux y CI. Combina:
   - `javac -Xlint:all,-processing,-serial` (vía perfil Maven `-Plint` en el `pom.xml` raíz): detecta `unchecked`, `rawtypes`, `deprecation`, `removal`, `overrides`, `fallthrough`, `try`, `cast`, etc.
   - **PMD 7** on-demand con el ruleset curado [pmd-ide-ruleset.xml](./resources/pmd-ide-ruleset.xml): detecta variables/campos/parámetros/métodos privados sin usar, imports innecesarios, `catch` vacíos, `==` en objetos, recursos sin cerrar, `System.out.println`, `printStackTrace`, simplificaciones booleanas, FQNs innecesarios.
   - **SpotBugs** (`target/spotbugsXml.xml`) y **Checkstyle** (`target/checkstyle-result.xml`), separando issues estructurales (`AvoidStarImport`, `MissingSwitchDefault`, `EmptyCatchBlock`, `ModifierOrder`) del ruido puramente cosmético.
2. **Modo IntelliJ nativo (`--mode=intellij`):** Ejecuta `inspect.bat` / `inspect.sh` de IntelliJ IDEA usando el perfil compartido [intellij-inspection-profile.xml](./resources/intellij-inspection-profile.xml). *Requiere cerrar IntelliJ IDEA en este proyecto antes de correr.*
3. **Modo Qodana Community (`--mode=qodana`):** Ejecuta el motor exacto de IntelliJ IDEA dentro de Docker (`jetbrains/qodana-jvm-community`) **sin necesidad de cerrar IntelliJ**.

## Instrucciones paso a paso

1. **Ejecutar auditoría completa (por defecto, los 9 módulos):**
   ```bash
   node .agents/skills/ide-warnings-audit/scripts/audit-ide-warnings.mjs
   ```
   Opciones útiles:
   - Auditar solo uno o más módulos:
     ```bash
     node .agents/skills/ide-warnings-audit/scripts/audit-ide-warnings.mjs --module=servicio-donaciones,servicio-logistica
     ```
   - Filtrar solo archivos modificados en Git:
     ```bash
     node .agents/skills/ide-warnings-audit/scripts/audit-ide-warnings.mjs --changed
     ```
   - Exportar el listado completo sin truncar a un archivo Markdown:
     ```bash
     node .agents/skills/ide-warnings-audit/scripts/audit-ide-warnings.mjs --report=target/ide-warnings-report.md
     ```
   - Auditoría profunda con el motor nativo de IntelliJ:
     ```bash
     node .agents/skills/ide-warnings-audit/scripts/audit-ide-warnings.mjs --mode=intellij
     # o vía Docker sin cerrar el IDE:
     node .agents/skills/ide-warnings-audit/scripts/audit-ide-warnings.mjs --mode=qodana
     ```

2. **Priorizar los hallazgos antes de tocar código:**
   - **Prioridad Alta (arreglar primero):** SpotBugs, `javac -Xlint` (`deprecation`, `removal`, `unchecked`, `rawtypes`, `try`), PMD `Error Prone` (`CloseResource`, `CompareObjectsWithEquals`, `EmptyCatchBlock`, `BrokenNullCheck`).
   - **Prioridad Media (limpieza progresiva):** Código sin usar (`Unused*`, `UnnecessaryImport`), `AvoidPrintStackTrace`, `SystemPrintln`, `AvoidStarImport`, `MissingSwitchDefault`.
   - **Prioridad Baja (no tocar masivamente salvo pedido explícito):** Formato legacy de Checkstyle (`Indentation`, `LineLength`).

3. **Aplicar correcciones de forma segura:**
   - Respetar el alcance acordado con el usuario (preguntar antes de hacer refactors masivos sobre módulos no solicitados).
   - Al terminar las correcciones, validar siempre con la skill `verify-build` (`mvn verify -pl <modulos>` o `mvn clean verify`).

## Formato de Reporte
Presentar al usuario:
- **Resumen ejecutivo:** conteo de warnings por prioridad (Alta / Media / Baja) y por módulo.
- **Top categorías detectadas:** las reglas con más ocurrencias.
- **Plan de remediación sugerido:** agrupado por severidad/riesgo antes de aplicar cambios masivos.
