import { describe, expect, it } from 'vitest';
import { importeDescuento, porcentajeDescuento } from '../../src/dominio/descuento';
import type { TipoCliente } from '../../src/dominio/tipos';

/**
 * EJERCICIO 02-A (basico) - Regla RN-01: descuento por volumen. Lee src/dominio/descuento.ts.
 *  1. Dibuja las particiones de equivalencia por tipo de cliente y unidades.
 *  2. Elige los valores limite de cada particion.
 *  3. Completa la tabla it.each (ya tienes 2 filas de ejemplo).
 *  4. Anade las pruebas de error (0, negativos, decimales) y de redondeo del importe.
 * Cambia describe.skip por describe cuando empieces.  Ejecuta: npm run test:ejercicios
 */
describe.skip('02-A descuento por volumen', () => {
  it.each<[TipoCliente, number, number]>([
    ['ESTANDAR', 1, 0],
    ['ESTANDAR', 10, 5],
    // TODO: valores limite en 9/10, 49/50 y para PREMIUM
  ])('%s con %i unidades -> %i%%', (tipo, unidades, esperado) => {
    expect(porcentajeDescuento(tipo, unidades)).toBe(esperado);
  });

  it('rechaza unidades no validas', () => {
    // TODO: 0, -1, 1.5 -> toThrow
  });

  it('redondea el importe al centimo', () => {
    // TODO: usa importeDescuento con un subtotal que genere fraccion de centimo
    expect(importeDescuento).toBeDefined();
  });
});
