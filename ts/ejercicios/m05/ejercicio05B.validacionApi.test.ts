import { describe, it } from 'vitest';

/**
 * EJERCICIO 05-B (intermedio) - Entradas incorrectas y valores limite.
 * Parte de pedidoValido() y modifica UN solo campo cada vez. Estructura sugerida: it.each([nombre, cuerpo]).
 *  1. 400 con el contrato de error y codigo SOLICITUD_INVALIDA: producto vacio / solo espacios / ausente;
 *     0 y -1 unidades; unidades como texto; precio 0, negativo y como texto; peso 0 y 30,01;
 *     zona ausente y desconocida; tipo de cliente ausente y desconocido.
 *  2. Tambien 400: JSON mal formado (api.llamar con cuerpo string), cuerpo vacio y id no numerico (/api/pedidos/abc).
 *  3. Se aceptan (201) en el limite: 1 unidad, precio 0,01, peso 0,01, peso 30, sin el campo "express".
 * Pregunta: por que son importantes las pruebas de los valores que SI se aceptan en el limite?
 */
describe.skip('05-B validacion', () => {
  it('rechaza entradas invalidas', async () => { /* TODO */ });
  it('acepta valores limite', async () => { /* TODO */ });
});
