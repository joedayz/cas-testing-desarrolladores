import { importeDescuento } from '../dominio/descuento';
import { Pedido } from '../dominio/pedido';
import { tarifaEnvio } from '../dominio/tarifaEnvio';
import type { TipoCliente, Zona } from '../dominio/tipos';
import { AccesoDenegadoError, PagoRechazadoError, PedidoNoEncontradoError } from './errores';
import type { Actor, Notificador, PasarelaPago, RepositorioPedidos } from './puertos';

export interface SolicitudPedido {
  producto: string;
  unidades: number;
  precioUnitarioCentimos: number;
  pesoKg: number;
  zona: Zona;
  express: boolean;
  tipoCliente: TipoCliente;
}

/**
 * RN-04: pago rechazado o pasarela caida -> el pedido sigue CREADO.
 * RN-05: un fallo al notificar NO deshace el pago.
 * RN-06: cada usuario ve y opera solo sus pedidos; el administrador ve todos.
 */
export class PedidoService {
  constructor(
    private readonly repositorio: RepositorioPedidos,
    private readonly pasarela: PasarelaPago,
    private readonly notificador: Notificador,
  ) {}

  async crear(actor: Actor, s: SolicitudPedido): Promise<Pedido> {
    const subtotal = s.precioUnitarioCentimos * s.unidades;
    const descuento = importeDescuento(s.tipoCliente, s.unidades, subtotal);
    const envio = tarifaEnvio(s.pesoKg, s.zona, s.express, subtotal - descuento);
    return this.repositorio.guardar(new Pedido(actor.nombre, s.unidades, s.precioUnitarioCentimos, descuento, envio));
  }

  async obtener(actor: Actor, id: number): Promise<Pedido> {
    const pedido = await this.repositorio.buscarPorId(id);
    if (!pedido) throw new PedidoNoEncontradoError(id);
    if (!actor.admin && pedido.cliente !== actor.nombre) throw new AccesoDenegadoError();
    return pedido;
  }

  async listar(actor: Actor): Promise<Pedido[]> {
    return actor.admin ? this.repositorio.buscarTodos() : this.repositorio.buscarPorCliente(actor.nombre);
  }

  async pagar(actor: Actor, id: number): Promise<Pedido> {
    const pedido = await this.obtener(actor, id);
    const resultado = await this.pasarela.cobrar(id, pedido.totalCentimos);
    if (resultado === 'RECHAZADO') throw new PagoRechazadoError(id);
    pedido.pagar();
    const guardado = await this.repositorio.guardar(pedido);
    try {
      await this.notificador.pedidoPagado(guardado);
    } catch {
      // RN-05: el pago ya esta hecho
    }
    return guardado;
  }

  async enviar(actor: Actor, id: number): Promise<Pedido> {
    return this.transicion(actor, id, (p) => p.enviar());
  }

  async entregar(actor: Actor, id: number): Promise<Pedido> {
    return this.transicion(actor, id, (p) => p.entregar());
  }

  async cancelar(actor: Actor, id: number): Promise<Pedido> {
    return this.transicion(actor, id, (p) => p.cancelar());
  }

  private async transicion(actor: Actor, id: number, accion: (p: Pedido) => void): Promise<Pedido> {
    const pedido = await this.obtener(actor, id);
    accion(pedido);
    return this.repositorio.guardar(pedido);
  }
}
