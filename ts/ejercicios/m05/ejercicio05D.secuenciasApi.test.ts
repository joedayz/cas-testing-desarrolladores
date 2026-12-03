import { describe, it } from 'vitest';

/**
 * EJERCICIO 05-D (avanzado) - Secuencias y consistencia.
 * Una API se rompe a menudo en las COMBINACIONES de llamadas, no en una llamada aislada.
 *  1. Ciclo de vida completo: crear, pagar (ana), enviar y entregar (admin). Tras CADA paso, la respuesta de la
 *     operacion y una consulta posterior (GET) dicen el mismo estado.
 *  2. Pagar dos veces: la segunda devuelve 409 ESTADO_INVALIDO y el estado sigue PAGADO.
 *  3. RN-04: un pedido de 1500 es rechazado por la pasarela simulada (importe > 1000): 402 PAGO_RECHAZADO y sigue CREADO.
 *  4. Valor limite de la pasarela: 1000,00 se acepta y 1000,01 se rechaza (con subtotal >= 100 el envio es gratis).
 *  5. Independencia: tu prueba debe funcionar aunque otras hayan creado pedidos. Que NO puedes afirmar del listado?
 * Reflexion: si un paso intermedio falla, el mensaje debe indicar en que paso fue. Como lo consigues?
 */
describe.skip('05-D secuencias', () => {
  it('ciclo de vida completo', async () => { /* TODO */ });
  it('pagar dos veces', async () => { /* TODO */ });
  it('pago rechazado', async () => { /* TODO */ });
  it('importe limite de la pasarela', async () => { /* TODO */ });
});
