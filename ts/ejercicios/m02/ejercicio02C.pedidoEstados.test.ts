import { describe, it } from 'vitest';

/**
 * EJERCICIO 02-C (intermedio) - Regla RN-03: transiciones de estado. Lee src/dominio/pedido.ts.
 *  1. Dibuja el diagrama de estados y la matriz estado x accion (5 estados x 4 acciones).
 *  2. Escribe una funcion enEstado(estado) que lleve un pedido nuevo al estado deseado.
 *  3. Prueba las 5 transiciones validas con it.each.
 *  4. Prueba las 15 invalidas: deben lanzar EstadoInvalidoError Y dejar el estado intacto.
 *     Pista: genera las invalidas por programa (flatMap + filter) en vez de escribirlas a mano.
 */
describe.skip('02-C estados del pedido', () => {
  it('transiciones validas', () => {
    // TODO
  });

  it('transiciones invalidas', () => {
    // TODO
  });
});
