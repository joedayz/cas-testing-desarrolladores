import type { Pedido } from '../dominio/pedido';
import type { RepositorioPedidos } from '../servicio/puertos';

/** FAKE: repositorio funcional en memoria. No sustituye a probar contra una base de datos real (modulo 04). */
export class RepositorioEnMemoria implements RepositorioPedidos {
  private readonly datos = new Map<number, Pedido>();
  private secuencia = 0;

  async guardar(pedido: Pedido): Promise<Pedido> {
    if (pedido.id === undefined) pedido.id = ++this.secuencia;
    this.datos.set(pedido.id, pedido);
    return pedido;
  }
  async buscarPorId(id: number) { return this.datos.get(id); }
  async buscarTodos() { return [...this.datos.values()]; }
  async buscarPorCliente(cliente: string) { return [...this.datos.values()].filter((p) => p.cliente === cliente); }
}
