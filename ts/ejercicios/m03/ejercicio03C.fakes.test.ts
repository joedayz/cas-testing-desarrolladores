import { describe, it } from 'vitest';
// import { RepositorioEnMemoria } from '../../src/didactico/repositorioEnMemoria';

/**
 * EJERCICIO 03-C (intermedio) - Fakes en lugar de mocks.
 * RepositorioEnMemoria ya esta hecho. Tu tarea:
 *  1. Escribe la clase PasarelaFalsa (respuesta configurable + lista de importes cobrados).
 *  2. Escribe la clase NotificadorEspia (registra ids notificados y puede fallar a demanda).
 *  3. Cinco pruebas de FLUJO con PedidoService:
 *       a) ciclo completo crear -> pagar -> enviar (admin) -> entregar (admin)
 *       b) pago rechazado: sigue CREADO y sin notificaciones
 *       c) fallo al notificar: el pago se mantiene
 *       d) cada usuario ve solo sus pedidos; el admin ve todos (RN-06)
 *       e) no se puede enviar un pedido sin pagar
 *  4. Compara con 03-A/03-B: que prueba sobrevive mejor a un refactor del servicio? cuando eliges mock y cuando fake?
 */
describe.skip('03-C fakes', () => {
  it('ciclo de vida completo', async () => {
    // TODO
  });
});
