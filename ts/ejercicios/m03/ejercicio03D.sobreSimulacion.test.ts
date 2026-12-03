import { describe, expect, it, vi } from 'vitest';
import { cobradorCorrecto, cobradorDefectuoso, type FabricaCobrador } from '../../src/didactico/cobrador';
import { Pedido } from '../../src/dominio/pedido';
import type { Notificador, PasarelaPago } from '../../src/servicio/puertos';

/**
 * EJERCICIO 03-D (avanzado) - Detecta la sobre-simulacion.
 * cobradorCorrecto y cobradorDefectuoso: el segundo tiene DOS defectos de negocio (mira su comentario
 * solo DESPUES del paso 2).
 *  Paso 1. malaPrueba pasa con las dos implementaciones. Compruebalo.
 *  Paso 2. Explica por que. Lista 3 "olores" (doble de la entidad, excepcion tragada, solo se verifican llamadas).
 *  Paso 3. Completa buenaPrueba: usa un Pedido REAL y comprueba el ESTADO (RN-04 rechazo -> CREADO;
 *          RN-05 notificacion falla -> PAGADO). Pasa con el correcto y FALLA con el defectuoso.
 *  Paso 4. Reflexiona: cuantos dobles usa tu buenaPrueba? por que sobrevive a un refactor del cobrador?
 */
async function malaPrueba(fabrica: FabricaCobrador) {
  const pasarela = { cobrar: vi.fn().mockResolvedValue('RECHAZADO') };
  const notificador = { pedidoPagado: vi.fn() };
  const pedido = { id: 1, totalCentimos: 1000, pagar: vi.fn() };
  try {
    await fabrica(pasarela as PasarelaPago, notificador as unknown as Notificador).cobrar(pedido as unknown as Pedido);
  } catch { /* ignorada */ }
  expect(pasarela.cobrar).toHaveBeenCalledWith(1, 1000);
}

async function buenaPrueba(_fabrica: FabricaCobrador) {
  // TODO
}

describe.skip('03-D sobre-simulacion', () => {
  it('la mala prueba pasa con ambas', async () => {
    await expect(malaPrueba(cobradorCorrecto)).resolves.toBeUndefined();
    await expect(malaPrueba(cobradorDefectuoso)).resolves.toBeUndefined();
  });

  it('la buena prueba pasa con la correcta y detecta la defectuosa', async () => {
    await expect(buenaPrueba(cobradorCorrecto)).resolves.toBeUndefined();
    await expect(buenaPrueba(cobradorDefectuoso)).rejects.toThrow();
  });
});
