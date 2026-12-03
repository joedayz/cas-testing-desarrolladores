import { describe, it } from 'vitest';

/**
 * EJERCICIOS 03-A (basico) y 03-B (intermedio) - Aislar PedidoService con vi.fn().
 * Lee src/servicio/pedidoService.ts y las reglas RN-04, RN-05, RN-06.
 *
 * Preparacion: crea dobles { cobrar: vi.fn() } y { pedidoPagado: vi.fn() } y un repositorio con
 * { guardar: vi.fn(async p => p), buscarPorId: vi.fn() }. Pedido de ana con id 1 y total 4400 centimos.
 *
 * 03-A
 *  1. Pago aprobado: PAGADO y notificador llamado UNA vez con ese pedido.
 *  2. Pago rechazado (RN-04): rechaza con PagoRechazadoError, sigue CREADO, no se guarda ni se notifica.
 * 03-B
 *  3. Pasarela caida (mockRejectedValue): sigue CREADO y no se notifica.
 *  4. Notificador falla: el pago SE MANTIENE (RN-05).
 *  5. Otro usuario (luis): AccesoDenegadoError y NO se llama a la pasarela (RN-06).
 *  6. Pedido inexistente: PedidoNoEncontradoError y no se cobra.
 *  7. crear(): captura lo que se guarda (repositorio.guardar.mock.calls[0][0]) y comprueba el total.
 *     12 unidades a 2000 centimos, PREMIUM, 0,8 kg, NACIONAL -> total 21600.
 */
describe.skip('03-A y 03-B PedidoService con mocks', () => {
  it('pago aprobado', async () => {
    // TODO
  });
  it('pago rechazado', async () => {
    // TODO
  });
  it('pasarela no disponible', async () => {
    // TODO
  });
  it('fallo al notificar', async () => {
    // TODO
  });
  it('otro usuario no puede pagar', async () => {
    // TODO
  });
  it('pedido inexistente', async () => {
    // TODO
  });
  it('crear aplica las reglas', async () => {
    // TODO
  });
});
