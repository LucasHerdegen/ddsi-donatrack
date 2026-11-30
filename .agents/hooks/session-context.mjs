#!/usr/bin/env node
import { execSync } from 'node:child_process';
import { getWorkspaceRoot, readStdinJson, writeJson } from './_common.mjs';

function runQuick(cmd, cwd) {
  try {
    return execSync(cmd, { cwd, encoding: 'utf8', stdio: ['ignore', 'pipe', 'ignore'], timeout: 4000 }).trim();
  } catch {
    return '';
  }
}

try {
  const payload = await readStdinJson();
  const root = getWorkspaceRoot(payload);

  const branch = runQuick('git rev-parse --abbrev-ref HEAD', root) || 'desconocida';
  const statusLines = runQuick('git status --short', root)
    .split(/\r?\n/)
    .filter(Boolean);

  const dirtySummary =
    statusLines.length === 0
      ? 'working tree limpio'
      : `${statusLines.length} archivo(s) con cambios locales`;

  const msg = [
    `[DonaTrack Harness Activo] Rama Git: \`${branch}\` (${dirtySummary}).`,
    'Reglas raíz en `AGENTS.md` + reglas locales en `frontend/`, `api-gateway/` y `servicio-logistica/`.',
    'Skills disponibles en `.agents/skills/` (planificación, estándares Java/SpotBugs, testing JUnit 5, Maven CI, Docker, seguridad, RabbitMQ, gRPC y flujos E2E).',
    'Guardrails activos: bloqueo de `.env`/secretos/comandos destructivos, auditoría post-edición Java (FQNs/wildcards) y recordatorio de verificación Maven antes de cerrar.',
  ].join(' ');

  writeJson({
    injectSteps: [
      {
        systemMessage: {
          systemMessage: msg,
        },
      },
    ],
  });
} catch {
  writeJson({});
}
