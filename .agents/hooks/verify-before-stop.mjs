#!/usr/bin/env node
import { readSessionState, readStdinJson, writeJson } from './_common.mjs';

try {
  const payload = await readStdinJson();

  // Solo intervenir al cierre normal del turno, cuando no hay tareas en segundo plano corriendo
  // y nunca re-disparar si ya estamos en una continuación
  if (
    payload.terminationReason !== 'NO_TOOL_CALL' ||
    payload.continuationActive === true ||
    payload.fullyIdle === false
  ) {
    writeJson({ decision: 'allow' });
    process.exit(0);
  }

  const conversationId = payload?.conversationId || 'default';
  const state = readSessionState(conversationId);
  const dirty = Array.isArray(state.dirtyModules) ? state.dirtyModules : [];

  if (dirty.length === 0) {
    writeJson({ decision: 'allow' });
    process.exit(0);
  }

  const hasRoot = dirty.includes('root');
  const suggestedCmd = hasRoot
    ? 'mvn clean verify'
    : `mvn verify -pl ${dirty.join(',')} -am`;

  writeJson({
    decision: 'continue',
    reason:
      `Quedaron cambios sin verificar en: ${dirty.join(', ')}. Antes de finalizar, ejecutá \`${suggestedCmd}\` (o al menos \`mvn test -pl ${dirty.filter((m) => m !== 'root').join(',') || '.'}\`) para validar compilación, tests JUnit 5 y SpotBugs.`,
  });
} catch {
  writeJson({ decision: 'allow' });
}
