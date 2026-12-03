#!/usr/bin/env node
// Resume en la consola las métricas de un proyecto de SonarQube del curso (equivale a mirar el panel web).
//
// Uso (desde curso/):
//   node scripts/sonar-resumen.mjs [claveDelProyecto]          por defecto: curso-tienda
//   node scripts/sonar-resumen.mjs curso-tienda --hallazgos    añade el detalle de los problemas por regla
//
// Usa el usuario admin del curso (ver scripts/sonar.mjs). El token de análisis solo sirve para analizar, no para consultar.
const URL_SONAR = process.env.SONAR_URL ?? 'http://localhost:9000';
const AUTH = 'Basic ' + Buffer.from(`admin:${process.env.SONAR_CLAVE ?? 'Curso2026!Sonar'}`).toString('base64');

async function api(ruta, parametros = {}) {
  const r = await fetch(`${URL_SONAR}${ruta}?${new URLSearchParams(parametros)}`, { headers: { Authorization: AUTH } });
  if (!r.ok) throw new Error(`${ruta} -> HTTP ${r.status}: ${await r.text()}`);
  return r.json();
}

const clave = process.argv.slice(2).find((a) => !a.startsWith('--')) ?? 'curso-tienda';
const conHallazgos = process.argv.includes('--hallazgos');

// Espera a que SonarQube termine de procesar el último análisis
for (let i = 0; i < 40; i++) {
  const ce = await api('/api/ce/component', { component: clave }).catch(() => ({}));
  if (ce.current?.status === 'SUCCESS' && (ce.queue ?? []).length === 0) break;
  if (ce.current?.status === 'FAILED') throw new Error('El procesamiento del análisis falló en SonarQube');
  await new Promise((r) => setTimeout(r, 3000));
}

const metricas = ['ncloc', 'coverage', 'line_coverage', 'branch_coverage', 'tests', 'bugs', 'vulnerabilities', 'code_smells',
  'security_hotspots', 'duplicated_lines_density', 'reliability_rating', 'security_rating', 'sqale_rating'];
const medidas = await api('/api/measures/component', { component: clave, metricKeys: metricas.join(',') });
console.log(`Proyecto ${clave}`);
for (const m of medidas.component.measures) {
  console.log(`  ${m.metric.padEnd(26)} ${m.value ?? m.period?.value}`);
}

const puerta = (await api('/api/qualitygates/project_status', { projectKey: clave })).projectStatus;
console.log(`Puerta de calidad: ${puerta.status}`);
for (const c of puerta.conditions) console.log(`  ${c.status.padEnd(6)} ${c.metricKey} real=${c.actualValue} umbral=${c.errorThreshold}`);

if (conHallazgos) {
  const f = await api('/api/issues/search', { componentKeys: clave, ps: 500, facets: 'rules,types', resolved: 'false' });
  console.log(`\nProblemas abiertos: ${f.total}`);
  const tipos = f.facets.find((x) => x.property === 'types')?.values ?? [];
  console.log('  por tipo: ' + tipos.map((t) => `${t.val}=${t.count}`).join('  '));
  console.log('  por regla:');
  for (const r of f.facets.find((x) => x.property === 'rules')?.values ?? []) console.log(`    ${String(r.count).padStart(3)}  ${r.val}`);
}
