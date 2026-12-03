// Lanza el analisis de SonarQube de la pista TypeScript con el token del curso (curso/.sonar-token).
import { spawnSync } from 'node:child_process';
import { existsSync, readFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const ficheroToken = resolve(dirname(fileURLToPath(import.meta.url)), '../../.sonar-token');
const token = process.env.SONAR_TOKEN ?? (existsSync(ficheroToken) ? readFileSync(ficheroToken, 'utf8').trim() : undefined);
if (!token) {
  console.error('No hay token. Ejecuta antes (en curso/):  node scripts/sonar.mjs iniciar  y  node scripts/sonar.mjs configurar');
  process.exit(2);
}
const r = spawnSync('npx', ['--no-install', 'sonar-scanner-npm', `-Dsonar.token=${token}`], { stdio: 'inherit', shell: process.platform === 'win32' });
process.exit(r.status ?? 1);
