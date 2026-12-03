import { describe, expect, it } from 'vitest';
import { Pedido } from '../src/dominio/pedido';

// Suite heredada: solo comprueba el final feliz y recorre las transiciones prohibidas sin exigir que fallen.
const crear = () => new Pedido('ana', 2, 2000, 0, 400);

describe('pedido', () => {
  it('ciclo completo', () => {
    const p = crear();
    p.pagar();
    p.enviar();
    p.entregar();
    expect(p.estado).toBe('ENTREGADO');
  });

  it('cancelar', () => {
    const p = crear();
    p.cancelar();
    expect(p.estado).toBeDefined();
  });

  it('transiciones invalidas', () => {
    const p = crear();
    try { p.enviar(); } catch (e) { /* nada */ }
    try { p.entregar(); } catch (e) { /* nada */ }
    p.pagar();
    try { p.pagar(); } catch (e) { /* nada */ }
    try { p.entregar(); } catch (e) { /* nada */ }
    p.enviar();
    try { p.cancelar(); } catch (e) { /* nada */ }
    p.entregar();
    try { p.cancelar(); } catch (e) { /* nada */ }
  });

  it('propiedades', () => {
    const p = crear();
    expect(p.cliente).toBeDefined();
    expect(p.totalCentimos).toBeDefined();
    expect(p.unidades).toBe(2);
  });
});
