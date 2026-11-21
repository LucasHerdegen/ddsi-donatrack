#!/usr/bin/env node
import fs from 'node:fs';
import path from 'node:path';
import {
  detectModuleFromPath,
  extractCommandLine,
  extractTargetPath,
  getWorkspaceRoot,
  readSessionState,
  readStdinJson,
  writeJson,
  writeSessionState,
} from './_common.mjs';

const FQN_REGEX =
  /\b(?:java|javax|jakarta|org\.springframework|org\.junit|org\.mockito|org\.assertj|com\.donatrack|io\.jsonwebtoken|reactor)\.[a-zA-Z_][a-zA-Z0-9_.]*\.[A-Z][a-zA-Z0-9_]*\b/;

function stripStringsAndLineComment(line) {
  return line
    .replace(/"(?:\\.|[^"\\])*"/g, '""')
    .replace(/'(?:\\.|[^'\\])*'/g, "''")
    .replace(/\/\/.*$/, '');
}

function auditJavaFile(filePath, workspaceRoot) {
  if (!fs.existsSync(filePath)) return [];
  const raw = fs.readFileSync(filePath, 'utf8');
  const lines = raw.split(/\r?\n/);
  const rel = path.relative(workspaceRoot, filePath).replace(/\\/g, '/');
  const warnings = [];
  let inBlockComment = false;
  let hasTabs = false;

  for (let i = 0; i < lines.length; i++) {
    const rawLine = lines[i];
    const lineNum = i + 1;
    if (rawLine.includes('\t')) hasTabs = true;

    const trimmed = rawLine.trim();
    if (inBlockComment) {
      if (trimmed.includes('*/')) inBlockComment = false;
      continue;
    }
    if (trimmed.startsWith('/*')) {
      if (!trimmed.includes('*/')) inBlockComment = true;
      continue;
    }
    if (trimmed.startsWith('//') || trimmed.startsWith('*')) continue;

    if (trimmed.startsWith('import ')) {
      if (/\.\*\s*;/.test(trimmed)) {
        warnings.push(`${rel}:${lineNum} — Wildcard import prohibido (\`${trimmed}\`).`);
      }
      continue;
    }
    if (trimmed.startsWith('package ')) continue;

    const cleaned = stripStringsAndLineComment(rawLine);
    const fqn = cleaned.match(FQN_REGEX);
    if (fqn) {
      warnings.push(`${rel}:${lineNum} — FQN detectado en cuerpo de código (\`${fqn[0]}\`). Usar import explícito.`);
    }
  }

  if (hasTabs) {
    warnings.push(`${rel} — Contiene tabulaciones (\\t); Checkstyle exige 2 espacios.`);
  }
  return warnings.slice(0, 8);
}

function parseVerifiedModules(cmd) {
  const plMatch = cmd.match(/(?:-pl|--projects)\s+([^\s]+)/);
  if (!plMatch) return 'ALL';
  return plMatch[1]
    .split(',')
    .map((s) => {
      const trimmed = s.trim();
      if (trimmed === '.' || trimmed === './' || trimmed === '.\\') return 'root';
      return trimmed.replace(/^[./\\]+/, '');
    })
    .filter(Boolean);
}

try {
  const payload = await readStdinJson();
  const toolName = payload?.toolCall?.name || '';
  const args = payload?.toolCall?.args || {};
  const conversationId = payload?.conversationId || 'default';
  const root = getWorkspaceRoot(payload);
  const state = readSessionState(conversationId);

  if (toolName === 'run_command') {
    const cmd = extractCommandLine(args);
    const succeeded = !payload.error;
    const isMavenVerify =
      /\bmvn(?:\.cmd)?\b/i.test(cmd) &&
      /\b(?:compile|test-compile|test|verify|package)\b/i.test(cmd);

    if (succeeded && isMavenVerify) {
      const verified = parseVerifiedModules(cmd);
      if (verified === 'ALL') {
        state.dirtyModules = [];
      } else {
        state.dirtyModules = (state.dirtyModules || []).filter((m) => !verified.includes(m));
      }
      state.lastVerifiedAt = Date.now();
      writeSessionState(conversationId, state);
    }
    writeJson({});
    process.exit(0);
  }

  const targetPath = extractTargetPath(args);
  if (!targetPath || payload.error) {
    writeJson({});
    process.exit(0);
  }

  const normalized = targetPath.replace(/\\/g, '/');
  const isBuildRelevant =
    normalized.endsWith('.java') ||
    normalized.endsWith('.proto') ||
    path.basename(normalized) === 'pom.xml';

  if (isBuildRelevant && !normalized.includes('/target/')) {
    const mod = detectModuleFromPath(targetPath, root) || 'root';
    const dirtySet = new Set(state.dirtyModules || []);
    dirtySet.add(mod);
    state.dirtyModules = Array.from(dirtySet);
    state.lastCodeEditAt = Date.now();
  }

  if (normalized.endsWith('.java') && !normalized.includes('/target/')) {
    const warnings = auditJavaFile(targetPath, root);
    if (warnings.length > 0) {
      const merged = new Set([...(state.pendingWarnings || []), ...warnings]);
      state.pendingWarnings = Array.from(merged).slice(0, 12);
    }
  }

  writeSessionState(conversationId, state);
  writeJson({});
} catch {
  writeJson({});
}
