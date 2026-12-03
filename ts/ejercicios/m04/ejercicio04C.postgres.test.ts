import { describe, it } from 'vitest';

/**
 * EJERCICIO 04-C (intermedio) y 04-D (avanzado) - PostgreSQL real en contenedor (Podman o Docker).
 *
 * Requisitos: docs/contenedores-podman.md. Comprueba antes:  podman run --rm hello-world
 * Ejecuta con:  source scripts/podman-env.sh  y despues  CONTENEDORES=1 npx vitest run ejercicios/m04/ejercicio04C
 *               (en Windows PowerShell:  $env:CONTENEDORES=1; npx vitest run ejercicios/m04/ejercicio04C)
 *
 * 04-C: ejecuta el contrato del ejercicio 04-A contra PostgreSQL real.
 *   1. Arranca un PostgreSqlContainer('postgres:16-alpine') en beforeAll (timeout alto) y detenlo en afterAll.
 *   2. Crea un pg.Pool con contenedor.getConnectionUri() y un RepositorioPostgres (src/infra).
 *   3. Llama a crearEsquema() una vez y a vaciar() en beforeEach.
 *   4. Repite las 4 pruebas del 04-A. Pasan igual en ambos motores?
 *   5. Anota cuanto tarda la primera ejecucion y las siguientes. Por que?
 *
 * 04-D (avanzado): flujo completo. PedidoService + RepositorioPostgres + PasarelaHttp + ServidorHttpFalso.
 *   - Pago rechazado: PagoRechazadoError y en la BASE DE DATOS el pedido sigue CREADO (RN-04).
 *   - Pago aprobado: PAGADO en la base de datos.
 *   - Pasarela con 503: PasarelaNoDisponibleError y sigue CREADO.
 *
 * Si tu maquina no ejecuta contenedores, haz solo el 04-A: es el respaldo.
 */
describe.skip('04-C y 04-D PostgreSQL en contenedor', () => {
  it('contrato de persistencia', async () => {
    // TODO
  });
  it('flujo completo con pago rechazado', async () => {
    // TODO
  });
});
