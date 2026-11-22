#!/usr/bin/env node
import { execFileSync } from 'node:child_process';

const DEFAULT_SERVICES = [
  'api-gateway',
  'frontend',
  'servicio-autenticacion',
  'servicio-donaciones',
  'servicio-incentivos',
  'servicio-logistica',
  'servicio-notificaciones',
];

const ERROR_PATTERN =
  /\b(ERROR|Exception|NullPointerException|IllegalStateException|Whitelabel Error Page|TimeoutException|500 Internal Server Error)\b/;

const args = process.argv.slice(2);
let since = '5m';
const services = [];

for (let i = 0; i < args.length; i++) {
  if (args[i] === '--since' && args[i + 1]) {
    since = args[++i];
  } else if (!args[i].startsWith('-')) {
    services.push(args[i]);
  }
}

const targetServices = services.length > 0 ? services : DEFAULT_SERVICES;
let hasIssues = false;

console.log(`=== DonaTrack Flow Health Check (logs desde hace ${since}) ===`);

for (const service of targetServices) {
  try {
    const output = execFileSync(
      'docker',
      ['compose', 'logs', '--since', since, '--no-color', service],
      { encoding: 'utf8', stdio: ['ignore', 'pipe', 'pipe'], maxBuffer: 10 * 1024 * 1024 }
    );
    const lines = output
      .split(/\r?\n/)
      .filter((line) => line.trim().length > 0 && ERROR_PATTERN.test(line));

    if (lines.length === 0) {
      console.log(`[OK  ] ${service.padEnd(25)} -> 0 líneas con errores/excepciones`);
    } else {
      hasIssues = true;
      console.log(`[WARN] ${service.padEnd(25)} -> ${lines.length} línea(s) sospechosa(s):`);
      for (const sample of lines.slice(0, 5)) {
        console.log(`       ${sample.slice(0, 180)}`);
      }
      if (lines.length > 5) {
        console.log(`       ... (${lines.length - 5} línea(s) más)`);
      }
    }
  } catch (err) {
    const msg = (err.stderr || err.message || '').toString().trim().split(/\r?\n/)[0];
    console.log(`[SKIP] ${service.padEnd(25)} -> No se pudo leer logs (${msg})`);
  }
}

async function checkRabbitMqQueues() {
  const user = process.env.RABBITMQ_USER || 'guest';
  const pass = process.env.RABBITMQ_PASS || 'guest';
  const auth = Buffer.from(`${user}:${pass}`).toString('base64');
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), 3000);

  console.log('\n=== RabbitMQ Queues Check ===');
  try {
    const res = await fetch('http://localhost:15672/api/queues', {
      headers: { Authorization: `Basic ${auth}` },
      signal: controller.signal,
    });
    if (!res.ok) {
      console.log(`[SKIP] RabbitMQ API respondió HTTP ${res.status} (verificar credenciales o estado).`);
      return;
    }
    const queues = await res.json();
    if (!Array.isArray(queues) || queues.length === 0) {
      console.log('[OK  ] No hay colas declaradas actualmente.');
      return;
    }
    const stuck = queues.filter(
      (q) => (q.messages_ready || 0) > 0 || (q.messages_unacknowledged || 0) > 0
    );
    if (stuck.length === 0) {
      console.log(`[OK  ] ${queues.length} cola(s) inspeccionada(s), todas drenadas (0 ready / 0 unacked).`);
    } else {
      hasIssues = true;
      console.log(`[WARN] ${stuck.length}/${queues.length} cola(s) con mensajes pendientes:`);
      for (const q of stuck) {
        console.log(
          `       ${q.name}: ready=${q.messages_ready || 0}, unacked=${q.messages_unacknowledged || 0}, consumers=${q.consumers || 0}`
        );
      }
    }
  } catch (err) {
    console.log(`[SKIP] No se pudo consultar RabbitMQ Management (${err.name === 'AbortError' ? 'TIMEOUT' : err.message}).`);
  } finally {
    clearTimeout(timer);
  }
}

await checkRabbitMqQueues();
process.exit(hasIssues ? 1 : 0);
