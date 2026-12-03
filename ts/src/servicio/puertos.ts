import type { Pedido } from '../dominio/pedido';

export type ResultadoPago = 'APROBADO' | 'RECHAZADO';

/** Dependencia externa: pasarela de pagos. Lanza PasarelaNoDisponibleError si no responde. */
export interface PasarelaPago {
  cobrar(pedidoId: number, importeCentimos: number): Promise<ResultadoPago>;
}

/** Dependencia externa: notificaciones. */
export interface Notificador {
  pedidoPagado(pedido: Pedido): Promise<void>;
}

export interface RepositorioPedidos {
  guardar(pedido: Pedido): Promise<Pedido>;
  buscarPorId(id: number): Promise<Pedido | undefined>;
  buscarTodos(): Promise<Pedido[]>;
  buscarPorCliente(cliente: string): Promise<Pedido[]>;
}

export interface Actor {
  nombre: string;
  admin: boolean;
}
