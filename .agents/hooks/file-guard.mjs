#!/usr/bin/env node
import path from 'node:path';
import {
  extractTargetPath,
  extractWrittenContent,
  readStdinJson,
  writeJson,
} from './_common.mjs';

const SECRET_PATTERNS = [
  { name: 'SendGrid API Key', regex: /SG\.[A-Za-z0-9_-]{10,}\.[A-Za-z0-9_-]{20,}/ },
  { name: 'Twilio Account SID', regex: /\bAC[a-f0-9]{32}\b/ },
  { name: 'AWS Access Key', regex: /\bAKIA[0-9A-Z]{16}\b/ },
  { name: 'GitHub PAT', regex: /\bgh[pousr]_[A-Za-z0-9]{36,}\b/ },
  { name: 'Private Key PEM', regex: /-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----/ },
];

const EXEMPT_SECRET_FILES = [
  /\.env\.example$/i,
  /\.md$/i,
  /scan-secrets\.mjs$/i,
  /file-guard\.mjs$/i,
];

function isProtectedEnvFile(filePath) {
  const base = path.basename(filePath).toLowerCase();
  if (base === '.env') return true;
  if (base.startsWith('.env.') && !base.endsWith('.example') && !base.endsWith('.sample')) {
    return true;
  }
  return false;
}

function isGeneratedPath(filePath) {
  const normalized = filePath.replace(/\\/g, '/').toLowerCase();
  return normalized.includes('/target/') || normalized.includes('/generated-sources/');
}

try {
  const payload = await readStdinJson();
  const args = payload?.toolCall?.args || {};
  const targetPath = extractTargetPath(args);
  const content = extractWrittenContent(args);

  if (targetPath && isProtectedEnvFile(targetPath)) {
    writeJson({
      decision: 'deny',
      reason: `Bloqueado por seguridad: no se permite modificar archivos de entorno con secretos (${path.basename(targetPath)}). Usá *.env.example o variables de entorno.`,
    });
    process.exit(0);
  }

  if (targetPath && isGeneratedPath(targetPath)) {
    writeJson({
      decision: 'deny',
      reason: `Bloqueado: ${targetPath} está dentro de un directorio autogenerado (target/generated-sources). Editá el archivo fuente (.java o .proto) y recompilá con Maven.`,
    });
    process.exit(0);
  }

  const isExempt = targetPath && EXEMPT_SECRET_FILES.some((re) => re.test(targetPath));
  if (content && !isExempt) {
    for (const pat of SECRET_PATTERNS) {
      if (pat.regex.test(content)) {
        writeJson({
          decision: 'deny',
          reason: `Bloqueado por higiene de secretos: se detectó un posible ${pat.name} hardcodeado al escribir ${path.basename(targetPath || 'archivo')}. Usá variables de entorno (\${ENV_VAR:...}) en su lugar.`,
        });
        process.exit(0);
      }
    }
  }

  writeJson({ decision: 'allow' });
} catch {
  writeJson({ decision: 'allow' });
}
