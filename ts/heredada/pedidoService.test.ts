import { describe, expect, it, vi } from 'vitest';
import { Pedido } from '../src/dominio/pedido';
import { PedidoService } from '../src/servicio/pedidoService';

// Suite heredada: todo simulado y solo se verifican llamadas; nunca se mira el resultado ni el estado.
const ana = { nombre: 'ana', admin: false };

function montar() {
  const repo = {
    guardar: vi.fn(async (p: Pedido) => p),
    buscarPorId: vi.fn(),
    buscarTodos: vi.fn(async () => []),
    buscarPorCliente: vi.fn(async () => []),
  };
  const pasarela = { cobrar: vi.fn() };
  const notificador = { pedidoPagado: vi.fn(async () => undefined) };
  return { repo, pasarela, notificador, servicio: new PedidoService(repo, pasarela, notificador) };
}

describe('pedido service', () => {
  it('crear', async () => {
    const { servicio, repo } = montar();
    await servicio.crear(ana, { producto: 'Teclado', unidades: 12, precioUnitarioCentimos: 2000, pesoKg: 0.8, zona: 'NACIONAL', express: false, tipoCliente: 'PREMIUM' });
    await servicio.crear(ana, { producto: 'Raton', unidades: 1, precioUnitarioCentimos: 1000, pesoKg: 6, zona: 'INTERNACIONAL', express: true, tipoCliente: 'ESTANDAR' });
    await new Promise((r) => setTimeout(r, 100));
    expect(repo.guardar).toHaveBeenCalledTimes(2);
  });

  it('pagar', async () => {
    const { servicio, repo, pasarela, notificador } = montar();
    repo.buscarPorId.mockResolvedValue(Object.assign(new Pedido('ana', 2, 2000, 0, 400), { id: 1 }));
    pasarela.cobrar.mockResolvedValue('APROBADO');
    await servicio.pagar(ana, 1);
    expect(notificador.pedidoPagado).toHaveBeenCalled();
  });

  it('pagar rechazado', async () => {
    const { servicio, repo, pasarela } = montar();
    repo.buscarPorId.mockResolvedValue(Object.assign(new Pedido('ana', 2, 2000, 0, 400), { id: 1 }));
    pasarela.cobrar.mockResolvedValue('RECHAZADO');
    try {
      await servicio.pagar(ana, 1);
    } catch (e) {
      console.log((e as Error).message);
    }
    expect(pasarela.cobrar).toHaveBeenCalled();
  });

  it('otros metodos', async () => {
    const { servicio, repo } = montar();
    repo.buscarPorId.mockResolvedValue(Object.assign(new Pedido('ana', 2, 2000, 0, 400), { id: 1 }));
    await servicio.obtener(ana, 1);
    await servicio.listar(ana);
    await servicio.cancelar(ana, 1);
  });
});
