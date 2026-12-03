import { spawn, type ChildProcess } from 'node:child_process';
import { existsSync } from 'node:fs';
import { createServer } from 'node:net';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import type { GlobalSetupContext } from 'vitest/node';

/**
 * Arranca la tienda Java para las pruebas de API y de navegador (un solo comando: npm run test:api).
 *  - Si defines TIENDA_URL (por ejemplo http://localhost:8080) se usa esa instancia y no se arranca nada.
 *  - Si no, arranca el jar de curso/java/app/target en un puerto libre y lo detiene al terminar.
 * Requisito: haber compilado antes:  cd curso/java && mvn -q -DskipTests install
 */
const JAR = resolve(dirname(fileURLToPath(import.meta.url)), '../../java/app/target/tienda-app-1.0.0-exec.jar');

function puertoLibre(): Promise<number> {
  return new Promise((ok, fallo) => {
    const s = createServer();
    s.once('error', fallo);
    s.listen(0, '127.0.0.1', () => {
      const { port } = s.address() as { port: number };
      s.close(() => ok(port));
    });
  });
}

async function esperarHasta(url: string, ms: number, proceso?: ChildProcess, salida?: () => string): Promise<void> {
  const limite = Date.now() + ms;
  while (Date.now() < limite) {
    if (proceso && proceso.exitCode !== null) {
      throw new Error(`La tienda terminó antes de arrancar (código ${proceso.exitCode}).\n--- últimas líneas de su salida ---\n${salida?.() ?? '(sin salida)'}`);
    }
    try {
      const r = await fetch(`${url}/index.html`, { signal: AbortSignal.timeout(1000) });
      if (r.ok) return;
    } catch { /* todavía no responde */ }
    await new Promise((r) => setTimeout(r, 500));
  }
  throw new Error(`La tienda no respondió en ${url} tras ${ms / 1000} s.`);
}

/** Arranca el jar en un puerto libre. Guarda el final de su salida para poder explicar un fallo de arranque. */
async function arrancar(): Promise<{ url: string; proceso: ChildProcess }> {
  const puerto = await puertoLibre();
  const url = `http://127.0.0.1:${puerto}`;
  let cola = '';
  const proceso = spawn('java', ['-jar', JAR, `--server.port=${puerto}`], { stdio: ['ignore', 'pipe', 'pipe'] });
  const guardar = (t: Buffer) => { cola = (cola + t.toString()).slice(-3000); };
  proceso.stdout?.on('data', guardar);
  proceso.stderr?.on('data', guardar);
  await esperarHasta(url, 90_000, proceso, () => cola).catch((e) => { proceso.kill(); throw e; });
  return { url, proceso };
}

export default async function setup({ provide }: GlobalSetupContext) {
  const externa = process.env.TIENDA_URL;
  if (externa) {
    await esperarHasta(externa, 15_000);
    provide('tiendaUrl', externa);
    return;
  }
  if (!existsSync(JAR)) {
    throw new Error(`No existe ${JAR}\nCompila antes la tienda:  cd curso/java && mvn -q -DskipTests install`);
  }
  let arrancada;
  try {
    arrancada = await arrancar();
  } catch (primerFallo) {
    // Un arranque puede fallar de forma puntual (por ejemplo, otro programa tomó el puerto elegido): se reintenta una vez
    console.warn(`Primer intento de arranque fallido; se reintenta una vez.\n${(primerFallo as Error).message}`);
    arrancada = await arrancar();
  }
  provide('tiendaUrl', arrancada.url);
  return () => { arrancada.proceso.kill(); };
}

declare module 'vitest' {
  export interface ProvidedContext {
    tiendaUrl: string;
  }
}
