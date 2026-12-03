import type { EstadoPedido } from './tipos';

export class EstadoInvalidoError extends Error {
  constructor(actual: EstadoPedido, accion: string) {
    super(`No se puede ${accion} un pedido en estado ${actual}`);
    this.name = 'EstadoInvalidoError';
  }
}

/**
 * Regla RN-03: CREADO -> PAGADO | CANCELADO ; PAGADO -> ENVIADO | CANCELADO ; ENVIADO -> ENTREGADO.
 * ENTREGADO y CANCELADO son finales.
 */
export class Pedido {
  id: number | undefined;
  estado: EstadoPedido = 'CREADO';
  readonly totalCentimos: number;

  constructor(
    readonly cliente: string,
    readonly unidades: number,
    readonly precioUnitarioCentimos: number,
    readonly descuentoCentimos: number,
    readonly envioCentimos: number,
  ) {
    this.totalCentimos = this.precioUnitarioCentimos * unidades - this.descuentoCentimos + this.envioCentimos;
  }

  pagar() { this.mover(['CREADO'], 'PAGADO', 'pagar'); }
  enviar() { this.mover(['PAGADO'], 'ENVIADO', 'enviar'); }
  entregar() { this.mover(['ENVIADO'], 'ENTREGADO', 'entregar'); }
  cancelar() { this.mover(['CREADO', 'PAGADO'], 'CANCELADO', 'cancelar'); }

  private mover(permitidos: EstadoPedido[], destino: EstadoPedido, accion: string) {
    if (!permitidos.includes(this.estado)) throw new EstadoInvalidoError(this.estado, accion);
    this.estado = destino;
  }
}
