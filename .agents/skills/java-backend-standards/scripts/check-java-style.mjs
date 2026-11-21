#!/usr/bin/env node
import { execSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';

const FQN_REGEX =
  /\b(?:java|javax|jakarta|org\.springframework|org\.junit|org\.mockito|org\.assertj|com\.donatrack|io\.jsonwebtoken|reactor\.core)\.[a-zA-Z_][a-zA-Z0-9_.]*\.[A-Z][a-zA-Z0-9_]*\b/;

function collectJavaFiles(targetPath) {
  const results = [];
  if (!fs.existsSync(targetPath)) return results;
  const stat = fs.statSync(targetPath);
  if (stat.isFile()) {
    if (targetPath.endsWith('.java')) results.push(targetPath);
    return results;
  }
  const entries = fs.readdirSync(targetPath, { withFileTypes: true });
  for (const entry of entries) {
    if (entry.name === 'target' || entry.name === '.git' || entry.name === 'node_modules') continue;
    const full = path.join(targetPath, entry.name);
    if (entry.isDirectory()) {
      results.push(...collectJavaFiles(full));
    } else if (entry.isFile() && entry.name.endsWith('.java')) {
      results.push(full);
    }
  }
  return results;
}

function getModifiedJavaFiles() {
  try {
    const out = execSync('git status --porcelain', { encoding: 'utf8' });
    return out
      .split(/\r?\n/)
      .filter((line) => line.trim().length > 0 && !line.startsWith('D '))
      .map((line) => line.slice(3).trim().replace(/^"|"$/g, ''))
      .filter((f) => f.endsWith('.java') && !f.includes('/target/') && !f.includes('\\target\\'))
      .filter((f) => fs.existsSync(f));
  } catch {
    return [];
  }
}

function stripStringsAndLineComment(line) {
  return line
    .replace(/"(?:\\.|[^"\\])*"/g, '""')
    .replace(/'(?:\\.|[^'\\])*'/g, "''")
    .replace(/\/\/.*$/, '');
}

function inspectFile(filePath, strictLf) {
  const raw = fs.readFileSync(filePath, 'utf8');
  const issues = [];

  if (strictLf && raw.includes('\r\n')) {
    issues.push({ line: 1, rule: 'LineSeparator', msg: 'Usa CRLF en lugar de Unix LF (\\n).' });
  }

  const lines = raw.split(/\r?\n/);
  let inBlockComment = false;
  let lastStaticImport = '';
  let lastRegularImport = '';
  let seenRegularImport = false;

  lines.forEach((rawLine, idx) => {
    const lineNum = idx + 1;
    if (rawLine.includes('\t')) {
      issues.push({ line: lineNum, rule: 'FileTabCharacter', msg: 'Contiene tabulaciones; usar 2 espacios.' });
    }

    const trimmed = rawLine.trim();
    if (inBlockComment) {
      if (trimmed.includes('*/')) inBlockComment = false;
      return;
    }
    if (trimmed.startsWith('/*')) {
      if (!trimmed.includes('*/')) inBlockComment = true;
      return;
    }
    if (trimmed.startsWith('//') || trimmed.startsWith('*')) return;

    if (trimmed.startsWith('import ')) {
      if (/\.\*\s*;/.test(trimmed)) {
        issues.push({ line: lineNum, rule: 'AvoidStarImport', msg: `Wildcard import prohibido: ${trimmed}` });
      }
      if (trimmed.startsWith('import static ')) {
        if (seenRegularImport) {
          issues.push({ line: lineNum, rule: 'CustomImportOrder', msg: 'Los static imports deben ir antes que los imports regulares.' });
        }
        if (lastStaticImport && trimmed < lastStaticImport) {
          issues.push({ line: lineNum, rule: 'CustomImportOrder', msg: `Static import fuera de orden alfabético: ${trimmed}` });
        }
        lastStaticImport = trimmed;
      } else {
        seenRegularImport = true;
        if (lastRegularImport && trimmed < lastRegularImport) {
          issues.push({ line: lineNum, rule: 'CustomImportOrder', msg: `Import fuera de orden alfabético: ${trimmed}` });
        }
        lastRegularImport = trimmed;
      }
      return;
    }

    if (trimmed.startsWith('package ')) return;

    const cleaned = stripStringsAndLineComment(rawLine);
    const fqnMatch = cleaned.match(FQN_REGEX);
    if (fqnMatch) {
      issues.push({ line: lineNum, rule: 'NoFQN', msg: `FQN detectado en cuerpo del código (${fqnMatch[0]}). Usar import explícito.` });
    }
  });

  return issues;
}

const rawArgs = process.argv.slice(2);
const strictLf = rawArgs.includes('--strict-lf');
const args = rawArgs.filter((a) => a !== '--strict-lf');
const files = args.length > 0 ? args.flatMap(collectJavaFiles) : getModifiedJavaFiles();

if (files.length === 0) {
  console.log('Sin archivos .java para revisar.');
  process.exit(0);
}

let totalIssues = 0;
for (const file of files) {
  const issues = inspectFile(file, strictLf);
  if (issues.length > 0) {
    totalIssues += issues.length;
    console.log(`\n${file}`);
    for (const issue of issues) {
      console.log(`  L${issue.line} [${issue.rule}] ${issue.msg}`);
    }
  }
}

if (totalIssues > 0) {
  console.log(`\nTotal: ${totalIssues} observación(es) en ${files.length} archivo(s).`);
  process.exit(1);
}

console.log(`OK: ${files.length} archivo(s) .java sin violaciones detectadas.`);
