import type { Pedido } from '../dominio/pedido';
import { PagoRechazadoError } from '../servicio/errores';
import type { Notificador, PasarelaPago } from '../servicio/puertos';

export interface CobradorDePedidos {
  cobrar(pedido: Pedido): Promise<Pedido>;
}

export type FabricaCobrador = (pasarela: PasarelaPago, notificador: Notificador) => CobradorDePedidos;

/** Cumple RN-04 y RN-05. */
export const cobradorCorrecto: FabricaCobrador = (pasarela, notificador) => ({
  async cobrar(pedido) {
    const r = await pasarela.cobrar(pedido.id as number, pedido.totalCentimos);
    if (r === 'RECHAZADO') throw new PagoRechazadoError(pedido.id);
    pedido.pagar();
    try { await notificador.pedidoPagado(pedido); } catch { /* RN-05 */ }
    return pedido;
  },
});

/**
 * Version con DOS defectos de negocio (ejercicio de sobre-simulacion):
 * 1) marca el pedido PAGADO antes de mirar el rechazo (viola RN-04);
 * 2) un fallo al notificar rompe la operacion (viola RN-05).
 */
export const cobradorDefectuoso: FabricaCobrador = (pasarela, notificador) => ({
  async cobrar(pedido) {
    const r = await pasarela.cobrar(pedido.id as number, pedido.totalCentimos);
    pedido.pagar();
    if (r === 'RECHAZADO') throw new PagoRechazadoError(pedido.id);
    await notificador.pedidoPagado(pedido);
    return pedido;
  },
});
