#!/usr/bin/env node
import { execSync } from 'node:child_process';
import fs from 'node:fs';

const PATTERNS = [
  { name: 'SendGrid API Key', regex: /SG\.[A-Za-z0-9_-]{10,}\.[A-Za-z0-9_-]{20,}/g },
  { name: 'Twilio Account SID', regex: /\bAC[a-f0-9]{32}\b/g },
  { name: 'Twilio Auth Token', regex: /twilio\.auth-token\s*=\s*(?!\$\{)([a-f0-9]{32})/gi },
  { name: 'AWS Access Key', regex: /\bAKIA[0-9A-Z]{16}\b/g },
  { name: 'GitHub PAT', regex: /\bgh[pousr]_[A-Za-z0-9]{36,}\b/g },
  { name: 'Private Key PEM', regex: /-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----/g },
  { name: 'Hardcoded JWT Secret (no env fallback)', regex: /^(?:security\.)?jwt\.secret\s*=\s*(?!\$\{)([A-Za-z0-9+/=]{32,})/gm },
];

const IGNORE_FILES = [/\.env\.example$/i, /\.md$/i, /scan-secrets\.mjs$/i, /file-guard\.mjs$/i, /\.svg$/i, /\.png$/i, /\.jpg$/i, /\.jar$/i];

function getTrackedFiles() {
  const out = execSync('git ls-files', { encoding: 'utf8' });
  return out
    .split(/\r?\n/)
    .map((s) => s.trim())
    .filter((f) => f && fs.existsSync(f))
    .filter((f) => !IGNORE_FILES.some((re) => re.test(f)));
}

function redact(match) {
  if (match.length <= 10) return '***REDACTED***';
  return `${match.slice(0, 6)}...${match.slice(-4)}`;
}

const files = getTrackedFiles();
const findings = [];

for (const file of files) {
  let content;
  try {
    content = fs.readFileSync(file, 'utf8');
  } catch {
    continue;
  }
  const lines = content.split(/\r?\n/);
  lines.forEach((line, idx) => {
    for (const pat of PATTERNS) {
      pat.regex.lastIndex = 0;
      const m = pat.regex.exec(line);
      if (m) {
        findings.push({
          file,
          line: idx + 1,
          type: pat.name,
          sample: redact(m[0]),
        });
      }
    }
  });
}

if (findings.length === 0) {
  console.log(`OK: ${files.length} archivos trackeados escaneados sin secretos detectados.`);
  process.exit(0);
}

console.log(`ALERTA: Se detectaron ${findings.length} posible(s) secreto(s) en archivos trackeados:\n`);
for (const f of findings) {
  console.log(`  - ${f.file}:${f.line} [${f.type}] (${f.sample})`);
}
console.log('\nRecomendación: mover a variables de entorno (${ENV_VAR:placeholder}) y rotar credenciales expuestas.');
process.exit(1);
