#!/usr/bin/env node
import { execSync, spawnSync } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const SKILL_DIR = path.resolve(__dirname, '..');
const REPO_ROOT = path.resolve(SKILL_DIR, '..', '..', '..');

const ALL_MODULES = [
  'servicio-donaciones',
  'servicio-notificaciones',
  'servicio-incentivos',
  'servicio-autenticacion',
  'servicio-logistica',
  'frontend',
  'api-gateway',
  'service-registry',
  'script-camiones',
];

const STRUCTURAL_CHECKSTYLE_RULES = new Set([
  'AvoidStarImportCheck',
  'EmptyBlockCheck',
  'EmptyCatchBlockCheck',
  'FallThroughCheck',
  'FileTabCharacterCheck',
  'MissingSwitchDefaultCheck',
  'ModifierOrderCheck',
  'MultipleVariableDeclarationsCheck',
  'NeedBracesCheck',
  'NoFinalizerCheck',
  'OneStatementPerLineCheck',
  'OneTopLevelClassCheck',
  'OuterTypeFilenameCheck',
]);

function parseArgs(argv) {
  const opts = {
    mode: 'fast',
    modules: [...ALL_MODULES],
    changedOnly: false,
    skipCompile: false,
    reportPath: null,
    maxPerCategory: 15,
  };
  for (const arg of argv) {
    if (arg.startsWith('--mode=')) opts.mode = arg.slice(7).toLowerCase();
    else if (arg.startsWith('--module=')) {
      opts.modules = arg
        .slice(9)
        .split(',')
        .map((s) => s.trim())
        .filter(Boolean);
    } else if (arg === '--changed') opts.changedOnly = true;
    else if (arg === '--skip-compile') opts.skipCompile = true;
    else if (arg.startsWith('--report=')) opts.reportPath = arg.slice(9);
    else if (arg.startsWith('--max=')) opts.maxPerCategory = Number(arg.slice(6)) || 15;
  }
  return opts;
}

function runCmd(cmd, args, cwd = REPO_ROOT) {
  const isWin = process.platform === 'win32';
  const needsCmdWrapper = isWin && (cmd === 'mvn' || cmd.endsWith('.bat') || cmd.endsWith('.cmd'));
  const execCmd = needsCmdWrapper ? 'cmd.exe' : cmd;
  const execArgs = needsCmdWrapper ? ['/d', '/s', '/c', cmd, ...args] : args;
  const result = spawnSync(execCmd, execArgs, {
    cwd,
    encoding: 'utf8',
    windowsHide: true,
    maxBuffer: 64 * 1024 * 1024,
  });
  return {
    status: result.status ?? 1,
    stdout: result.stdout || '',
    stderr: result.stderr || '',
  };
}

function getChangedFiles() {
  try {
    const out = execSync('git status --porcelain', { cwd: REPO_ROOT, encoding: 'utf8' });
    return new Set(
      out
        .split(/\r?\n/)
        .filter((l) => l.trim().length > 0 && !l.startsWith('D '))
        .map((l) => l.slice(3).trim().replace(/^"|"$/g, '').replace(/\\/g, '/')),
    );
  } catch {
    return new Set();
  }
}

function toRelPath(absPath) {
  if (!absPath) return '';
  const cleaned = absPath.trim().replace(/^\/([A-Za-z]:)/, '$1');
  return path.relative(REPO_ROOT, cleaned).replace(/\\/g, '/');
}

function decodeXml(str) {
  return String(str || '')
    .replace(/&apos;/g, "'")
    .replace(/&quot;/g, '"')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&amp;/g, '&')
    .trim();
}

function extractAttr(tag, name) {
  const m = tag.match(new RegExp(`${name}="([^"]*)"`));
  return m ? decodeXml(m[1]) : '';
}

function parseJavacWarnings(output) {
  const findings = [];
  const lines = output.split(/\r?\n/);
  const re = /^\[WARNING\]\s+(.+?\.java):\[(\d+),(\d+)\]\s+(?:\[([^\]]+)\]\s+)?(.+)$/;
  for (const line of lines) {
    const m = line.match(re);
    if (!m) continue;
    const file = toRelPath(m[1].trim());
    if (file.includes('/target/') || file.includes('/grpc/')) continue;
    findings.push({
      tool: 'javac-xlint',
      severity: 'HIGH',
      rule: m[4] || 'compiler-warning',
      file,
      line: Number(m[2]),
      message: m[5].trim(),
    });
  }
  return findings;
}

function parsePmdXml(xmlPath) {
  if (!fs.existsSync(xmlPath)) return [];
  const xml = fs.readFileSync(xmlPath, 'utf8');
  const findings = [];
  const fileRegex = /<file\s+name="([^"]+)">([\s\S]*?)<\/file>/g;
  let fm;
  while ((fm = fileRegex.exec(xml)) !== null) {
    const file = toRelPath(decodeXml(fm[1]));
    if (file.includes('/target/') || file.includes('/grpc/')) continue;
    const body = fm[2];
    const vRegex = /<violation\s+([^>]+)>([\s\S]*?)<\/violation>/g;
    let vm;
    while ((vm = vRegex.exec(body)) !== null) {
      const attrs = vm[1];
      const msg = decodeXml(vm[2]).replace(/\s+/g, ' ');
      const rule = extractAttr(attrs, 'rule');
      const ruleset = extractAttr(attrs, 'ruleset');
      const priority = Number(extractAttr(attrs, 'priority') || '3');
      const line = Number(extractAttr(attrs, 'beginline') || '1');
      const severity = ruleset === 'Error Prone' || priority <= 2 ? 'HIGH' : 'MEDIUM';
      findings.push({
        tool: 'pmd',
        severity,
        rule: `${ruleset}/${rule}`,
        file,
        line,
        message: msg,
      });
    }
  }
  return findings;
}

function parseSpotBugsXml(xmlPath) {
  if (!fs.existsSync(xmlPath)) return [];
  const xml = fs.readFileSync(xmlPath, 'utf8');
  const findings = [];
  const bugRegex = /<BugInstance\s+([^>]+)>([\s\S]*?)<\/BugInstance>/g;
  let bm;
  while ((bm = bugRegex.exec(xml)) !== null) {
    const attrs = bm[1];
    const body = bm[2];
    const type = extractAttr(attrs, 'type');
    const srcMatch = body.match(/<SourceLine\s+([^>]*?)\/?\s*>/);
    const srcPath = srcMatch ? extractAttr(srcMatch[1], 'sourcepath') : '';
    const line = srcMatch ? Number(extractAttr(srcMatch[1], 'start') || '1') : 1;
    const msgMatch = body.match(/<LongMessage>([\s\S]*?)<\/LongMessage>/);
    const message = msgMatch ? decodeXml(msgMatch[1]) : type;
    findings.push({
      tool: 'spotbugs',
      severity: 'HIGH',
      rule: type,
      file: srcPath || toRelPath(xmlPath),
      line,
      message,
    });
  }
  return findings;
}

function parseCheckstyleXml(xmlPath) {
  if (!fs.existsSync(xmlPath)) return { structural: [], styleCounts: {} };
  const xml = fs.readFileSync(xmlPath, 'utf8');
  const structural = [];
  const styleCounts = {};
  const fileRegex = /<file\s+name="([^"]+)">([\s\S]*?)<\/file>/g;
  let fm;
  while ((fm = fileRegex.exec(xml)) !== null) {
    const file = toRelPath(decodeXml(fm[1]));
    if (file.includes('/target/') || file.includes('/grpc/')) continue;
    const body = fm[2];
    const eRegex = /<error\s+([^>]+?)\/>/g;
    let em;
    while ((em = eRegex.exec(body)) !== null) {
      const attrs = em[1];
      const source = extractAttr(attrs, 'source');
      const shortRule = source.includes('.') ? source.split('.').pop() : source;
      const line = Number(extractAttr(attrs, 'line') || '1');
      const message = extractAttr(attrs, 'message');
      if (STRUCTURAL_CHECKSTYLE_RULES.has(shortRule)) {
        structural.push({
          tool: 'checkstyle',
          severity: 'MEDIUM',
          rule: shortRule,
          file,
          line,
          message,
        });
      } else {
        styleCounts[shortRule] = (styleCounts[shortRule] || 0) + 1;
      }
    }
  }
  return { structural, styleCounts };
}

function findIntelliJInspector() {
  if (process.env.IDEA_HOME) {
    const candidate = path.join(
      process.env.IDEA_HOME,
      'bin',
      process.platform === 'win32' ? 'inspect.bat' : 'inspect.sh',
    );
    if (fs.existsSync(candidate)) return candidate;
  }
  if (process.platform === 'win32') {
    const jetbrainsDir = 'C:\\Program Files\\JetBrains';
    if (fs.existsSync(jetbrainsDir)) {
      const dirs = fs
        .readdirSync(jetbrainsDir)
        .filter((d) => d.toLowerCase().includes('intellij idea'))
        .sort()
        .reverse();
      for (const d of dirs) {
        const cand = path.join(jetbrainsDir, d, 'bin', 'inspect.bat');
        if (fs.existsSync(cand)) return cand;
      }
    }
  } else if (process.platform === 'darwin') {
    const macApps = '/Applications';
    if (fs.existsSync(macApps)) {
      const dirs = fs.readdirSync(macApps).filter((d) => d.startsWith('IntelliJ IDEA'));
      for (const d of dirs) {
        const cand = path.join(macApps, d, 'Contents', 'bin', 'inspect.sh');
        if (fs.existsSync(cand)) return cand;
      }
    }
  }
  return null;
}

function runIntelliJMode(opts) {
  const inspector = findIntelliJInspector();
  if (!inspector) {
    console.error(
      'No se encontró `inspect.bat`/`inspect.sh` de IntelliJ IDEA. Definí IDEA_HOME o usá `--mode=qodana` o `--mode=fast`.',
    );
    process.exit(2);
  }
  const profilePath = path.join(SKILL_DIR, 'resources', 'intellij-inspection-profile.xml');
  const outDir = path.join(os.tmpdir(), `donatrack-idea-inspect-${Date.now()}`);
  fs.mkdirSync(outDir, { recursive: true });

  console.log(`Ejecutando IntelliJ Inspector: ${inspector}`);
  const args = [REPO_ROOT, profilePath, outDir, '-format', 'json', '-v1'];
  if (opts.modules.length === 1) {
    args.push('-d', path.join(REPO_ROOT, opts.modules[0]));
  }
  const res = runCmd(inspector, args, REPO_ROOT);
  const combined = `${res.stdout}\n${res.stderr}`;
  if (res.status !== 0 || /Only one instance of IDEA can be run at a time/i.test(combined)) {
    console.error(
      '\nIntelliJ Inspector no pudo ejecutarse (habitualmente ocurre si IntelliJ IDEA tiene abierto este proyecto).',
    );
    console.error(
      'Opciones: cerrá IntelliJ temporalmente, o usá `--mode=qodana` (Docker) o `--mode=fast` (Maven + PMD + Xlint).',
    );
    if (res.stderr.trim()) console.error(`Detalle: ${res.stderr.trim().slice(0, 400)}`);
    process.exit(1);
  }

  const jsonFiles = fs.readdirSync(outDir).filter((f) => f.endsWith('.json') && !f.startsWith('.'));
  let total = 0;
  console.log('\n=== Resultados IntelliJ IDEA Inspector ===');
  for (const jf of jsonFiles) {
    const data = JSON.parse(fs.readFileSync(path.join(outDir, jf), 'utf8'));
    const problems = Array.isArray(data.problems) ? data.problems : [];
    if (problems.length === 0) continue;
    total += problems.length;
    console.log(`\n- ${jf.replace(/\.json$/, '')}: ${problems.length} warning(s)`);
    for (const p of problems.slice(0, opts.maxPerCategory)) {
      const f = String(p.file || '').replace(/^file:\/\/\$PROJECT_DIR\$\//, '');
      console.log(`  * ${f}:${p.line || 1} — ${p.description || ''}`);
    }
  }
  console.log(`\nTotal IntelliJ warnings: ${total} (salida completa en ${outDir})`);
}

function runQodanaMode(opts) {
  const outDir = path.join(os.tmpdir(), `donatrack-qodana-${Date.now()}`);
  fs.mkdirSync(outDir, { recursive: true });
  console.log('Ejecutando JetBrains Qodana Community (motor nativo IntelliJ vía Docker)...');
  const args = [
    'run',
    '--rm',
    '-v',
    `${REPO_ROOT}:/data/project`,
    '-v',
    `${outDir}:/data/results`,
    'jetbrains/qodana-jvm-community:latest',
    '--results-dir',
    '/data/results',
  ];
  const res = runCmd('docker', args, REPO_ROOT);
  const sarifPath = path.join(outDir, 'qodana.sarif.json');
  if (!fs.existsSync(sarifPath)) {
    console.error('No se generó qodana.sarif.json. Verificá que Docker esté corriendo.');
    console.error((res.stderr || res.stdout).slice(0, 600));
    process.exit(1);
  }
  const sarif = JSON.parse(fs.readFileSync(sarifPath, 'utf8'));
  const results = sarif?.runs?.[0]?.results || [];
  console.log(`\n=== Resultados Qodana JVM Community: ${results.length} hallazgo(s) ===`);
  const byRule = {};
  for (const r of results) {
    byRule[r.ruleId] = (byRule[r.ruleId] || 0) + 1;
  }
  for (const [rule, count] of Object.entries(byRule).sort((a, b) => b[1] - a[1]).slice(0, 25)) {
    console.log(`  - ${rule}: ${count}`);
  }
  console.log(`\nSARIF completo en: ${sarifPath}`);
}

function formatMarkdownReport(findings, styleCounts, modules, opts) {
  const lines = [];
  lines.push('# Auditoría de Warnings del IDE — DonaTrack');
  lines.push('');
  lines.push(`- **Modo:** \`${opts.mode}\` | **Módulos:** ${modules.join(', ')}`);
  if (opts.changedOnly) lines.push('- **Filtro:** Solo archivos modificados en Git');

  const high = findings.filter((f) => f.severity === 'HIGH');
  const medium = findings.filter((f) => f.severity === 'MEDIUM');
  const totalStyle = Object.values(styleCounts).reduce((a, b) => a + b, 0);

  lines.push('');
  lines.push('## Resumen Ejecutivo');
  lines.push('| Nivel / Fuente | Cantidad |');
  lines.push('| :--- | ---: |');
  lines.push(`| **Alta (javac -Xlint / SpotBugs / PMD Error Prone)** | ${high.length} |`);
  lines.push(`| **Media (PMD Unused & Best Practices / Checkstyle estructural)** | ${medium.length} |`);
  lines.push(`| **Baja (Checkstyle formato/estilo legacy)** | ${totalStyle} |`);

  const byModule = {};
  for (const f of findings) {
    const mod = f.file.split('/')[0] || 'root';
    byModule[mod] = (byModule[mod] || 0) + 1;
  }
  if (Object.keys(byModule).length > 0) {
    lines.push('');
    lines.push('## Distribución por Módulo (Alta + Media)');
    lines.push('| Módulo | Warnings |');
    lines.push('| :--- | ---: |');
    for (const [mod, count] of Object.entries(byModule).sort((a, b) => b[1] - a[1])) {
      lines.push(`| \`${mod}\` | ${count} |`);
    }
  }

  const byRule = {};
  for (const f of findings) {
    const key = `[${f.tool}] ${f.rule}`;
    byRule[key] = (byRule[key] || 0) + 1;
  }
  if (Object.keys(byRule).length > 0) {
    lines.push('');
    lines.push('## Top Reglas Detectadas (Alta + Media)');
    lines.push('| Regla | Ocurrencias |');
    lines.push('| :--- | ---: |');
    for (const [rule, count] of Object.entries(byRule).sort((a, b) => b[1] - a[1]).slice(0, 25)) {
      lines.push(`| \`${rule}\` | ${count} |`);
    }
  }

  const renderSection = (title, items) => {
    if (items.length === 0) return;
    lines.push('');
    lines.push(`## ${title} (${items.length})`);
    for (const f of items.slice(0, opts.maxPerCategory)) {
      lines.push(`- \`${f.file}:${f.line}\` **[${f.tool} / ${f.rule}]** — ${f.message}`);
    }
    if (items.length > opts.maxPerCategory) {
      lines.push(`- *... y ${items.length - opts.maxPerCategory} más (usá \`--max=500\` o \`--report=ruta.md\` para ver todos).*`);
    }
  };

  renderSection('Warnings de Prioridad Alta', high);
  renderSection('Warnings de Prioridad Media', medium);

  if (totalStyle > 0) {
    lines.push('');
    lines.push('## Resumen Checkstyle Formato/Estilo (Legacy)');
    for (const [rule, count] of Object.entries(styleCounts).sort((a, b) => b[1] - a[1]).slice(0, 10)) {
      lines.push(`- \`${rule}\`: ${count}`);
    }
  }

  return lines.join('\n');
}

function runFastMode(opts) {
  const plArg = opts.modules.join(',');
  let javacFindings = [];

  if (!opts.skipCompile) {
    console.log(`[1/2] Ejecutando javac -Xlint + SpotBugs + Checkstyle + PMD 7 (-Plint -pl ${plArg})...`);
    const mavenRes = runCmd('mvn', [
      'clean',
      'test-compile',
      'spotbugs:spotbugs',
      'checkstyle:check',
      'pmd:pmd',
      '-Plint',
      '-pl',
      plArg,
      '-B',
    ]);
    if (mavenRes.status !== 0) {
      console.error('Error durante el análisis Maven (-Plint):');
      console.error((mavenRes.stdout + '\n' + mavenRes.stderr).slice(-2500));
      process.exit(1);
    }
    javacFindings = parseJavacWarnings(mavenRes.stdout + '\n' + mavenRes.stderr);
  } else {
    console.log('[1/2] --skip-compile activo: ejecutando solo PMD 7 y reutilizando SpotBugs/Checkstyle previos...');
    const pmdRes = runCmd('mvn', ['pmd:pmd', '-Plint', '-pl', plArg, '-B']);
    if (pmdRes.status !== 0) {
      console.error('Error ejecutando PMD:');
      console.error((pmdRes.stdout + '\n' + pmdRes.stderr).slice(-2500));
      process.exit(1);
    }
  }

  console.log('[2/2] Consolidando resultados...');
  let allFindings = [...javacFindings];
  const mergedStyleCounts = {};

  for (const mod of opts.modules) {
    const targetDir = path.join(REPO_ROOT, mod, 'target');
    allFindings.push(...parseSpotBugsXml(path.join(targetDir, 'spotbugsXml.xml')));
    allFindings.push(...parsePmdXml(path.join(targetDir, 'pmd.xml')));
    const cs = parseCheckstyleXml(path.join(targetDir, 'checkstyle-result.xml'));
    allFindings.push(...cs.structural);
    for (const [k, v] of Object.entries(cs.styleCounts)) {
      mergedStyleCounts[k] = (mergedStyleCounts[k] || 0) + v;
    }
  }

  if (opts.changedOnly) {
    const changed = getChangedFiles();
    allFindings = allFindings.filter((f) => changed.has(f.file));
  }

  const report = formatMarkdownReport(allFindings, mergedStyleCounts, opts.modules, opts);
  console.log('\n' + report);

  if (opts.reportPath) {
    const fullReport = formatMarkdownReport(allFindings, mergedStyleCounts, opts.modules, {
      ...opts,
      maxPerCategory: 10000,
    });
    fs.writeFileSync(opts.reportPath, fullReport + '\n', 'utf8');
    console.log(`\nReporte completo guardado en: ${opts.reportPath}`);
  }
}

const opts = parseArgs(process.argv.slice(2));
if (opts.mode === 'intellij') {
  runIntelliJMode(opts);
} else if (opts.mode === 'qodana') {
  runQodanaMode(opts);
} else {
  runFastMode(opts);
}
