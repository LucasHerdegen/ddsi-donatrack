---
name: verify-build
description: >-
  Runs Maven compilation, JUnit 5 tests, SpotBugs (Max/Low), and JaCoCo verification matching
  the GitHub Actions CI pipeline. Use immediately after modifying Java code or POMs and before
  finishing any implementation task.
---

# Verificación de Build, Tests y Calidad Estática (Maven CI)

Replica localmente las validaciones de `.github/workflows/ci.yml` optimizando el feedback según el alcance del cambio.

## Estrategia de Ejecución (desde la raíz del monorepo)

### Camino Rápido (iteración sobre 1 o 2 módulos)
Usar durante el desarrollo antes de la corrida final:

```bash
mvn test-compile -pl <modulo> -am
mvn test -pl <modulo>
mvn verify -pl <modulo>
```

> Si se modificó `camion_tracking.proto`, correr `mvn clean verify -pl servicio-logistica` para regenerar stubs de Protobuf.

### Camino Completo (obligatorio antes de cerrar cambios transversales, PR o tag `entrega-final`)

```bash
mvn clean verify
```

Esto ejecuta exactamente lo mismo que CI:
1. Compilación con Java 21 (`maven-compiler-plugin`, `release=21`) y generación Protobuf.
2. Tests JUnit 5 (`maven-surefire-plugin` con `-XX:+EnableDynamicAgentLoading`).
3. Análisis de code smells (`spotbugs:check`, `effort=Max`, `threshold=Low`, `spotbugs-exclude.xml`).
4. Verificación de cobertura (`jacoco:check`).

## Protocolo ante Fallos

1. **Error de compilación:** Revisar imports faltantes, tipos incompatibles o firmas entre módulos; corregir y volver a compilar.
2. **Test fallido:** Leer el reporte en `<modulo>/target/surefire-reports/*.txt`, distinguir regresión real vs test desactualizado, corregir y re-ejecutar.
3. **Fallo de SpotBugs:**
   - Leer el bug pattern exacto (ej. `EI_EXPOSE_REP`, `NP_NULL_ON_SOME_PATH`, `DM_DEFAULT_ENCODING`, `OS_OPEN_STREAM`).
   - Preferir siempre corregir el código (copia defensiva, `StandardCharsets.UTF_8`, `try-with-resources`) antes que agregar exclusiones en `spotbugs-exclude.xml`.
   - Solo agregar una exclusión en `spotbugs-exclude.xml` si el patrón es estructuralmente requerido por el framework (como binding de formularios Thymeleaf), siempre con comentario explicativo.
4. **No usar `-DskipTests` ni `-Dspotbugs.skip=true`** para dar por válida una verificación.

## Formato de Reporte
- **Estado del Build:** `[Exitoso / Fallido]`
- **Comando ejecutado:** (ej. `mvn verify -pl servicio-donaciones` o `mvn clean verify`)
- **Tests / SpotBugs:** Resumen de tests pasados/fallados y resultado de SpotBugs.
- **Acciones tomadas:** (Si hubo errores, explicar brevemente la causa raíz y la corrección).
