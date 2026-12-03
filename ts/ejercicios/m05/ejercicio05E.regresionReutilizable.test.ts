import { describe, it } from 'vitest';

/**
 * EJERCICIO 05-E (avanzado) - Regresion reutilizable: la matriz de estados (RN-03) por HTTP.
 * En el modulo 02 probaste la matriz 5 estados x 4 acciones sobre la clase Pedido. Ahora a traves de la API, con una
 * unica tabla it.each de 20 filas.
 *  1. Usa api.pedidoEnEstado(estado) para dejar un pedido en cada estado (solo con la API).
 *  2. Decide quien ejecuta cada accion (pagar y cancelar: ana; enviar y entregar: admin).
 *  3. Las 5 transiciones validas devuelven 200; las 15 invalidas, 409 ESTADO_INVALIDO.
 *  4. En ambos casos consulta despues y comprueba el estado final (no cambia en las invalidas).
 *  5. Comprueba que tus datos suman 20 combinaciones.
 * Preguntas: si se anade el estado DEVUELTO, que cambias? Por que sirve la misma matriz para la clase y para la API?
 */
describe.skip('05-E matriz de transiciones por HTTP', () => {
  it('20 combinaciones', async () => { /* TODO */ });
});
