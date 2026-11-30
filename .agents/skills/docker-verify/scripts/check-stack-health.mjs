#!/usr/bin/env node
const ENDPOINTS = [
  { name: 'service-registry (Eureka)', url: 'http://localhost:8761/actuator/health' },
  { name: 'api-gateway', url: 'http://localhost:8086/actuator/health' },
  { name: 'servicio-autenticacion', url: 'http://localhost:8080/api/health' },
  { name: 'servicio-donaciones', url: 'http://localhost:8081/actuator/health' },
  { name: 'servicio-incentivos', url: 'http://localhost:8082/api/health' },
  { name: 'servicio-logistica', url: 'http://localhost:8083/api/health' },
  { name: 'servicio-notificaciones', url: 'http://localhost:8084/api/health' },
  { name: 'frontend (SSR)', url: 'http://localhost:8085/' },
  { name: 'rabbitmq (management)', url: 'http://localhost:15672/' },
  { name: 'n8n', url: 'http://localhost:5679/healthz' },
];

const timeoutMs = Number(process.argv[2] || 3000);

async function probe(target) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  const start = Date.now();
  try {
    const res = await fetch(target.url, { signal: controller.signal, redirect: 'manual' });
    const ms = Date.now() - start;
    const ok = res.status >= 200 && res.status < 400;
    return { ...target, ok, status: res.status, ms };
  } catch (err) {
    const ms = Date.now() - start;
    return { ...target, ok: false, status: err.name === 'AbortError' ? 'TIMEOUT' : 'DOWN', ms };
  } finally {
    clearTimeout(timer);
  }
}

const results = await Promise.all(ENDPOINTS.map(probe));
let healthy = 0;

console.log('=== DonaTrack Stack Health Check ===');
for (const r of results) {
  if (r.ok) healthy++;
  const badge = r.ok ? 'OK  ' : 'FAIL';
  console.log(`[${badge}] ${r.name.padEnd(27)} -> ${String(r.status).padEnd(7)} (${r.ms}ms) ${r.url}`);
}
console.log(`\nResumen: ${healthy}/${results.length} servicios respondiendo correctamente.`);
process.exit(healthy === results.length ? 0 : 1);
