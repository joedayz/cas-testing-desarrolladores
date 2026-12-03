import { describe, expect, it } from 'vitest';
import { MUTANTES, ORIGINAL, type Descuento } from '../../src/didactico/descuentosDefectuosos';

/**
 * EJERCICIO 02-E (extra, reto) - Mata a los mutantes.
 * descuentosDefectuosos.ts contiene 5 variantes de RN-01, cada una con UN error realista.
 * Completa verificar() con el MENOR numero de expect que pase con ORIGINAL y falle con las 5 variantes.
 * Reto: 8 expect o menos.
 */
function verificar(_d: Descuento) {
  // TODO: expect(_d('ESTANDAR', 10)).toBe(5);
}

describe.skip('02-E mata a los mutantes', () => {
  // --- NO MODIFICAR: comprobador automatico ---
  it('la bateria pasa con la original', () => {
    expect(() => verificar(ORIGINAL)).not.toThrow();
  });

  it.each(Object.entries(MUTANTES))('debe detectar: %s', (_nombre, mutante) => {
    expect(() => verificar(mutante)).toThrow();
  });
});
