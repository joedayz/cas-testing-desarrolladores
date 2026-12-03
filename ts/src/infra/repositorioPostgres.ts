import pg from 'pg';
import { Pedido } from '../dominio/pedido';
import type { EstadoPedido } from '../dominio/tipos';
import type { RepositorioPedidos } from '../servicio/puertos';

interface Fila {
  id: number; cliente: string; unidades: number; precio_unitario: number;
  descuento: number; envio: number; estado: EstadoPedido;
}

/** Repositorio sobre PostgreSQL. Importes en centimos (enteros). */
export class RepositorioPostgres implements RepositorioPedidos {
  constructor(private readonly pool: pg.Pool) {}

  async crearEsquema(): Promise<void> {
    await this.pool.query(`
      CREATE TABLE IF NOT EXISTS pedidos (
        id SERIAL PRIMARY KEY,
        cliente TEXT NOT NULL,
        unidades INTEGER NOT NULL,
        precio_unitario INTEGER NOT NULL,
        descuento INTEGER NOT NULL,
        envio INTEGER NOT NULL,
        estado TEXT NOT NULL
      )`);
  }

  async vaciar(): Promise<void> {
    await this.pool.query('TRUNCATE pedidos RESTART IDENTITY');
  }

  async guardar(p: Pedido): Promise<Pedido> {
    if (p.id === undefined) {
      const r = await this.pool.query(
        `INSERT INTO pedidos (cliente, unidades, precio_unitario, descuento, envio, estado)
         VALUES ($1,$2,$3,$4,$5,$6) RETURNING id`,
        [p.cliente, p.unidades, p.precioUnitarioCentimos, p.descuentoCentimos, p.envioCentimos, p.estado]);
      p.id = r.rows[0].id;
    } else {
      await this.pool.query('UPDATE pedidos SET estado = $1 WHERE id = $2', [p.estado, p.id]);
    }
    return p;
  }

  async buscarPorId(id: number) {
    const r = await this.pool.query<Fila>('SELECT * FROM pedidos WHERE id = $1', [id]);
    return r.rows[0] ? this.aPedido(r.rows[0]) : undefined;
  }

  async buscarTodos() {
    const r = await this.pool.query<Fila>('SELECT * FROM pedidos ORDER BY id');
    return r.rows.map((f) => this.aPedido(f));
  }

  async buscarPorCliente(cliente: string) {
    const r = await this.pool.query<Fila>('SELECT * FROM pedidos WHERE cliente = $1 ORDER BY id', [cliente]);
    return r.rows.map((f) => this.aPedido(f));
  }

  private aPedido(f: Fila): Pedido {
    const p = new Pedido(f.cliente, f.unidades, f.precio_unitario, f.descuento, f.envio);
    p.id = f.id;
    p.estado = f.estado;
    return p;
  }
}
