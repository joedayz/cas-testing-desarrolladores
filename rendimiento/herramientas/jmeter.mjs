#!/usr/bin/env node
// Ejecuta un plan de JMeter en modo consola, genera el informe HTML y evalúa criterios de aceptación.
//
// Uso (desde la carpeta curso/):
//   node rendimiento/herramientas/jmeter.mjs rendimiento/planes/06A-lectura.jmx --hilos 10 --duracion 30
//   node rendimiento/herramientas/jmeter.mjs <plan> --hilos 20 --criterios "p95<=800,error<=1,rps>=30"
//   node rendimiento/herramientas/jmeter.mjs <plan> --barrido 5,10,20,40 --duracion 20
//
// Opciones: --host --puerto --hilos --subida --duracion --nombre --criterios --barrido --sin-informe --datos
// JMeter se localiza con la variable JMETER_HOME (o con "jmeter" en el PATH).
// Código de salida: 0 todo correcto, 1 criterios incumplidos, 2 error de ejecución.
import { spawnSync } from 'node:child_process';
import { existsSync, mkdirSync, rmSync } from 'node:fs';
import { basename, dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { analizar, evaluar, leerCriterios, leerJtl, tabla } from './jtl.mjs';

const RAIZ = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const windows = process.platform === 'win32';

function leerArgumentos(argv) {
  const a = { _: [] };
  for (let i = 0; i < argv.length; i++) {
    const t = argv[i];
    if (t === '--sin-informe') a.sinInforme = true;
    else if (t.startsWith('--')) a[t.slice(2)] = argv[++i];
    else a._.push(t);
  }
  return a;
}

function localizarJMeter() {
  const casa = process.env.JMETER_HOME;
  if (casa) {
    const ejecutable = join(casa, 'bin', windows ? 'jmeter.bat' : 'jmeter');
    if (!existsSync(ejecutable)) throw new Error(`JMETER_HOME apunta a ${casa} pero no existe ${ejecutable}`);
    return ejecutable;
  }
  return 'jmeter';
}

function ejecutar(plan, opciones, nombre, conInforme) {
  const salida = join(RAIZ, 'resultados', nombre);
  rmSync(salida, { recursive: true, force: true });
  mkdirSync(salida, { recursive: true });
  const jtl = join(salida, 'resultados.jtl');
  // El registro de JMeter se guarda junto a los resultados, no en la carpeta de trabajo
  const args = ['-n', '-t', plan, '-l', jtl, '-j', join(salida, 'jmeter.log')];
  if (conInforme) args.push('-e', '-o', join(salida, 'informe'));
  for (const [clave, valor] of Object.entries(opciones)) if (valor !== undefined) args.push(`-J${clave}=${valor}`);
  const r = spawnSync(localizarJMeter(), args, {
    stdio: ['ignore', 'pipe', 'inherit'], encoding: 'utf8', shell: windows, cwd: RAIZ,
    env: { ...process.env, JVM_ARGS: process.env.JVM_ARGS ?? '-Xms256m -Xmx512m' },
  });
  if (r.error) throw new Error(`No se pudo ejecutar JMeter: ${r.error.message}. Define JMETER_HOME o añade jmeter al PATH.`);
  const resumen = (r.stdout ?? '').split('\n').filter((l) => /summary \+|summary =/.test(l)).slice(-1)[0];
  if (resumen) console.log(`  ${resumen.trim()}`);
  if (r.status !== 0) throw new Error(`JMeter terminó con código ${r.status}`);
  return { salida, analisis: analizar(leerJtl(jtl)) };
}

function main() {
  const a = leerArgumentos(process.argv.slice(2));
  const plan = a._[0];
  if (!plan) {
    console.error('Uso: node rendimiento/herramientas/jmeter.mjs <plan.jmx> [--hilos N] [--duracion s] [--criterios "p95<=800,error<=1"] [--barrido 5,10,20]');
    process.exit(2);
  }
  const planAbs = resolve(plan);
  if (!existsSync(planAbs)) { console.error(`No existe el plan ${planAbs}`); process.exit(2); }
  const base = basename(planAbs, '.jmx');
  const comunes = { host: a.host, puerto: a.puerto, subida: a.subida, duracion: a.duracion, datos: a.datos ? resolve(a.datos) : undefined };
  const criterios = leerCriterios(a.criterios);
  const conInforme = !a.sinInforme;

  try {
    if (a.barrido) {
      const niveles = a.barrido.split(',').map((x) => Number(x.trim()));
      const filas = [];
      for (const hilos of niveles) {
        console.log(`\n== ${hilos} usuarios virtuales ==`);
        const { analisis } = ejecutar(planAbs, { ...comunes, hilos }, `${a.nombre ?? base}-${hilos}hilos`, false);
        if (analisis.global.muestras > 0 && analisis.global.errores === analisis.global.muestras) {
          throw new Error('todas las peticiones fallaron. ¿Está arrancada la aplicación y son correctos --host y --puerto?');
        }
        filas.push({ hilos, ...analisis.global });
      }
      console.log('\nBARRIDO DE CARGA');
      console.log('Usuarios  Peticiones/s   Media     p95     p99   Err %');
      for (const s of filas) {
        console.log(`${String(s.hilos).padStart(8)}  ${s.rps.toFixed(1).padStart(12)}  ${s.media.toFixed(0).padStart(6)}  ${String(s.p95).padStart(6)}  ${String(s.p99).padStart(6)}  ${s.pctError.toFixed(2).padStart(6)}`);
      }
      return;
    }

    const nombre = a.nombre ?? `${base}-${new Date().toISOString().replace(/[:.]/g, '-').slice(0, 19)}`;
    const { salida, analisis } = ejecutar(planAbs, { ...comunes, hilos: a.hilos }, nombre, conInforme);
    console.log(`\n${tabla(analisis)}\n`);
    if (analisis.global.muestras > 0 && analisis.global.errores === analisis.global.muestras) {
      // Sin esto, una prueba contra un servidor apagado saldría "verde" al no haber criterios que incumplir
      console.error('ERROR: todas las peticiones fallaron. ¿Está arrancada la aplicación y son correctos --host y --puerto?');
      process.exit(2);
    }
    console.log(`Resultados: ${join(salida, 'resultados.jtl')}`);
    if (conInforme) console.log(`Informe HTML: ${join(salida, 'informe', 'index.html')}`);

    if (criterios.length) {
      console.log('\nCRITERIOS DE ACEPTACIÓN');
      const resultados = evaluar(analisis.global, criterios);
      for (const c of resultados) {
        console.log(`  ${c.cumple ? 'CUMPLE   ' : 'INCUMPLE '} ${c.nombre} ${c.operador} ${c.umbral}   (real: ${Number(c.real).toFixed(2)})`);
      }
      if (resultados.some((c) => !c.cumple)) { console.log('\nResultado: NO SUPERA los criterios'); process.exit(1); }
      console.log('\nResultado: SUPERA los criterios');
    }
  } catch (e) {
    console.error(`ERROR: ${e.message}`);
    process.exit(2);
  }
}

main();
