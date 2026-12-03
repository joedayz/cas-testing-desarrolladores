// Lectura y análisis de resultados de JMeter (.jtl en formato CSV). Sin dependencias externas.
import { readFileSync } from 'node:fs';

/** Divide una línea CSV respetando comillas dobles (los mensajes de fallo pueden contener comas). */
function dividirLinea(linea) {
  const campos = [];
  let actual = '';
  let entreComillas = false;
  for (let i = 0; i < linea.length; i++) {
    const c = linea[i];
    if (entreComillas) {
      if (c === '"' && linea[i + 1] === '"') { actual += '"'; i++; }
      else if (c === '"') entreComillas = false;
      else actual += c;
    } else if (c === '"') entreComillas = true;
    else if (c === ',') { campos.push(actual); actual = ''; }
    else actual += c;
  }
  campos.push(actual);
  return campos;
}

/** Devuelve las muestras del .jtl como objetos. */
export function leerJtl(ruta) {
  const lineas = readFileSync(ruta, 'utf8').split(/\r?\n/).filter((l) => l.trim() !== '');
  if (lineas.length < 2) throw new Error(`El fichero ${ruta} no contiene muestras`);
  const cabecera = dividirLinea(lineas[0]);
  return lineas.slice(1).map((l) => {
    const v = dividirLinea(l);
    const fila = Object.fromEntries(cabecera.map((c, i) => [c, v[i]]));
    return {
      etiqueta: fila.label,
      marca: Number(fila.timeStamp),
      duracion: Number(fila.elapsed),
      exito: fila.success === 'true',
      codigo: fila.responseCode,
      // Las filas de "Transaction Controller" resumen a sus hijas; no son peticiones.
      esTransaccion: (fila.responseMessage ?? '').startsWith('Number of samples in transaction'),
    };
  });
}

/** Percentil por rango más cercano (p entre 0 y 100) sobre valores ya ordenados. */
export function percentil(ordenados, p) {
  if (ordenados.length === 0) return 0;
  const i = Math.max(0, Math.ceil((p / 100) * ordenados.length) - 1);
  return ordenados[i];
}

export function estadisticas(muestras) {
  const d = muestras.map((m) => m.duracion).sort((a, b) => a - b);
  const n = d.length;
  if (n === 0) return { muestras: 0, errores: 0, pctError: 0, media: 0, p50: 0, p90: 0, p95: 0, p99: 0, max: 0, rps: 0 };
  let inicio = Infinity;
  let fin = 0;
  for (const m of muestras) {
    if (m.marca < inicio) inicio = m.marca;
    if (m.marca + m.duracion > fin) fin = m.marca + m.duracion;
  }
  const segundos = Math.max((fin - inicio) / 1000, 0.001);
  const errores = muestras.filter((m) => !m.exito).length;
  return {
    muestras: n,
    errores,
    pctError: (errores / n) * 100,
    media: d.reduce((a, b) => a + b, 0) / n,
    p50: percentil(d, 50),
    p90: percentil(d, 90),
    p95: percentil(d, 95),
    p99: percentil(d, 99),
    max: d[n - 1],
    rps: n / segundos,
  };
}

/** Estadísticas globales (solo peticiones) y por etiqueta; las transacciones se informan aparte. */
export function analizar(muestras) {
  const peticiones = muestras.filter((m) => !m.esTransaccion);
  const transacciones = muestras.filter((m) => m.esTransaccion);
  const porEtiqueta = {};
  for (const m of peticiones) (porEtiqueta[m.etiqueta] ??= []).push(m);
  const porTransaccion = {};
  for (const m of transacciones) (porTransaccion[m.etiqueta] ??= []).push(m);
  return {
    global: estadisticas(peticiones),
    etiquetas: Object.fromEntries(Object.entries(porEtiqueta).map(([k, v]) => [k, estadisticas(v)])),
    transacciones: Object.fromEntries(Object.entries(porTransaccion).map(([k, v]) => [k, estadisticas(v)])),
  };
}

const METRICAS = { media: 'media', p50: 'p50', p90: 'p90', p95: 'p95', p99: 'p99', max: 'max', error: 'pctError', rps: 'rps' };

/** Interpreta "p95<=800,error<=1,rps>=20" en una lista de criterios. */
export function leerCriterios(texto) {
  if (!texto) return [];
  return texto.split(',').map((t) => t.trim()).filter(Boolean).map((t) => {
    const m = /^(\w+)\s*(<=|>=|<|>)\s*([\d.]+)$/.exec(t);
    if (!m || !(m[1] in METRICAS)) throw new Error(`Criterio no válido: "${t}". Ejemplo: p95<=800,error<=1,rps>=20`);
    return { nombre: m[1], metrica: METRICAS[m[1]], operador: m[2], umbral: Number(m[3]) };
  });
}

const OPERACIONES = { '<=': (a, b) => a <= b, '>=': (a, b) => a >= b, '<': (a, b) => a < b, '>': (a, b) => a > b };

/** Evalúa los criterios sobre las estadísticas globales. Devuelve el resultado de cada uno. */
export function evaluar(estadisticasGlobales, criterios) {
  return criterios.map((c) => {
    const real = estadisticasGlobales[c.metrica];
    return { ...c, real, cumple: OPERACIONES[c.operador](real, c.umbral) };
  });
}

const f = (n, d = 0) => Number(n).toFixed(d);

export function tabla(analisis) {
  const filas = [['Etiqueta', 'Muestras', 'Err %', 'Media', 'p50', 'p90', 'p95', 'p99', 'Max', 'Peticiones/s']];
  const linea = (nombre, s) => [nombre, s.muestras, f(s.pctError, 2), f(s.media), s.p50, s.p90, s.p95, s.p99, s.max, f(s.rps, 1)];
  for (const [k, s] of Object.entries(analisis.etiquetas)) filas.push(linea(k, s));
  filas.push(linea('TOTAL peticiones', analisis.global));
  for (const [k, s] of Object.entries(analisis.transacciones)) filas.push(linea(`(transacción) ${k}`, s));
  const anchos = filas[0].map((_, i) => Math.max(...filas.map((r) => String(r[i]).length)));
  return filas.map((r, n) => {
    const texto = r.map((c, i) => (i === 0 ? String(c).padEnd(anchos[i]) : String(c).padStart(anchos[i]))).join('  ');
    return n === 0 ? `${texto}\n${'-'.repeat(texto.length)}` : texto;
  }).join('\n');
}
