#!/usr/bin/env node
// Gestiona el SonarQube del curso en un contenedor (Podman o Docker). Sin dependencias.
//
// Uso (desde la carpeta curso/):
//   node scripts/sonar.mjs iniciar      arranca el contenedor y espera a que esté listo (unos 90 s la primera vez)
//   node scripts/sonar.mjs configurar   cambia la clave inicial y crea un token de análisis (se guarda en .sonar-token)
//   node scripts/sonar.mjs estado       muestra el estado
//   node scripts/sonar.mjs parar        detiene el contenedor (conserva los datos)
//   node scripts/sonar.mjs eliminar     borra el contenedor y todos sus datos
//
// Variables: SONAR_URL (por defecto http://localhost:9000), CONTENEDOR_CLI (podman o docker; por defecto el primero que exista).
//
// SOLO PARA FORMACIÓN: usa la base de datos embebida y desactiva las comprobaciones de arranque de Elasticsearch.
// Una instalación real usa PostgreSQL y los límites de sistema recomendados.
import { spawnSync } from 'node:child_process';
import { existsSync, readFileSync, writeFileSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const RAIZ = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const URL_SONAR = process.env.SONAR_URL ?? 'http://localhost:9000';
const NOMBRE = 'sonarqube';
const IMAGEN = 'docker.io/library/sonarqube:community';
const FICHERO_TOKEN = join(RAIZ, '.sonar-token');
const CLAVE_INICIAL = 'admin';
const CLAVE_CURSO = 'Curso2026!Sonar'; // solo formación

function ejecutar(cli, args) {
  return spawnSync(cli, args, { encoding: 'utf8', stdio: ['ignore', 'pipe', 'pipe'] });
}

function localizarCli() {
  const candidatos = process.env.CONTENEDOR_CLI ? [process.env.CONTENEDOR_CLI] : ['podman', 'docker'];
  for (const c of candidatos) {
    const r = ejecutar(c, ['--version']);
    if (r.status === 0) return c;
  }
  throw new Error('No se encontró podman ni docker. Instala uno de los dos (ver docs/contenedores-podman.md).');
}

function existe(cli) {
  const r = ejecutar(cli, ['ps', '-a', '--filter', `name=^${NOMBRE}$`, '--format', '{{.Status}}']);
  if (r.status !== 0) throw new Error(`${cli} no responde: ${r.stderr.trim()}`);
  return r.stdout.trim();
}

async function estadoServidor() {
  try {
    const r = await fetch(`${URL_SONAR}/api/system/status`, { signal: AbortSignal.timeout(3000) });
    return (await r.json()).status;
  } catch {
    return null;
  }
}

async function esperarListo(limiteSegundos = 300) {
  const fin = Date.now() + limiteSegundos * 1000;
  let ultimo = '';
  while (Date.now() < fin) {
    const estado = await estadoServidor();
    if (estado !== ultimo) { console.log(`  estado: ${estado ?? 'sin respuesta'}`); ultimo = estado; }
    if (estado === 'UP') return;
    await new Promise((r) => setTimeout(r, 3000));
  }
  throw new Error(`SonarQube no estuvo listo en ${limiteSegundos} s. Mira los registros: podman logs ${NOMBRE}`);
}

async function iniciar() {
  const cli = localizarCli();
  const estado = existe(cli);
  if (!estado) {
    console.log(`Creando el contenedor con ${cli} (la primera vez descarga la imagen, ~1,4 GB)...`);
    const r = ejecutar(cli, ['run', '-d', '--name', NOMBRE, '-p', '9000:9000', '-e', 'SONAR_ES_BOOTSTRAP_CHECKS_DISABLE=true', IMAGEN]);
    if (r.status !== 0) throw new Error(r.stderr.trim());
  } else if (!estado.startsWith('Up')) {
    console.log('Arrancando el contenedor existente...');
    const r = ejecutar(cli, ['start', NOMBRE]);
    if (r.status !== 0) throw new Error(r.stderr.trim());
  } else {
    console.log('El contenedor ya estaba en marcha.');
  }
  await esperarListo();
  console.log(`SonarQube listo en ${URL_SONAR}`);
}

function cabeceraBasica(usuario, clave) {
  return 'Basic ' + Buffer.from(`${usuario}:${clave}`).toString('base64');
}

async function api(ruta, { metodo = 'POST', cuerpo, auth }) {
  const r = await fetch(`${URL_SONAR}${ruta}`, {
    method: metodo,
    headers: { Authorization: auth, 'Content-Type': 'application/x-www-form-urlencoded' },
    body: cuerpo ? new URLSearchParams(cuerpo).toString() : undefined,
  });
  const texto = await r.text();
  return { estado: r.status, json: texto ? safeJson(texto) : undefined, texto };
}

function safeJson(t) { try { return JSON.parse(t); } catch { return undefined; } }

async function configurar() {
  if ((await estadoServidor()) !== 'UP') throw new Error('SonarQube no está listo. Ejecuta antes: node scripts/sonar.mjs iniciar');

  let auth = cabeceraBasica('admin', CLAVE_INICIAL);
  const prueba = await api('/api/authentication/validate', { metodo: 'GET', auth });
  if (prueba.json?.valid) {
    console.log('Cambiando la clave inicial del administrador...');
    const r = await api('/api/users/change_password', { auth, cuerpo: { login: 'admin', previousPassword: CLAVE_INICIAL, password: CLAVE_CURSO } });
    if (r.estado >= 300) throw new Error(`No se pudo cambiar la clave: ${r.texto}`);
  }
  auth = cabeceraBasica('admin', CLAVE_CURSO);
  const ok = await api('/api/authentication/validate', { metodo: 'GET', auth });
  if (!ok.json?.valid) throw new Error('No se pudo iniciar sesión como admin con la clave del curso. Si cambiaste la clave a mano, usa tu token.');

  await api('/api/user_tokens/revoke', { auth, cuerpo: { name: 'curso' } }); // idempotente
  const t = await api('/api/user_tokens/generate', { auth, cuerpo: { name: 'curso', type: 'GLOBAL_ANALYSIS_TOKEN' } });
  if (t.estado >= 300) throw new Error(`No se pudo crear el token: ${t.texto}`);
  writeFileSync(FICHERO_TOKEN, t.json.token + '\n', { mode: 0o600 });
  console.log(`Token de análisis guardado en ${FICHERO_TOKEN}`);
  console.log(`Acceso web: ${URL_SONAR}  usuario: admin  clave: ${CLAVE_CURSO}`);
}

async function estado() {
  const cli = localizarCli();
  console.log(`Contenedor (${cli}): ${existe(cli) || 'no existe'}`);
  console.log(`Servidor: ${(await estadoServidor()) ?? 'sin respuesta'}  ${URL_SONAR}`);
  console.log(`Token: ${existsSync(FICHERO_TOKEN) ? 'creado (.sonar-token)' : 'no creado (ejecuta configurar)'}`);
}

function parar() {
  const cli = localizarCli();
  const r = ejecutar(cli, ['stop', NOMBRE]);
  console.log(r.status === 0 ? 'Contenedor detenido (los datos se conservan).' : r.stderr.trim());
}

function eliminar() {
  const cli = localizarCli();
  const r = ejecutar(cli, ['rm', '-f', NOMBRE]);
  console.log(r.status === 0 ? 'Contenedor y datos eliminados.' : r.stderr.trim());
}

export function leerToken() {
  return existsSync(FICHERO_TOKEN) ? readFileSync(FICHERO_TOKEN, 'utf8').trim() : undefined;
}

const comando = process.argv[2];
const acciones = { iniciar, configurar, estado, parar, eliminar };
if (!acciones[comando]) {
  console.error('Uso: node scripts/sonar.mjs <iniciar|configurar|estado|parar|eliminar>');
  process.exit(2);
}
Promise.resolve().then(() => acciones[comando]()).catch((e) => { console.error(`ERROR: ${e.message}`); process.exit(1); });
