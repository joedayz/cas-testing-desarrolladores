import { describe, expect, it } from 'vitest';
import { tarifaEnvio } from '../../src/dominio/tarifaEnvio';
import type { Zona } from '../../src/dominio/tipos';

/**
 * EJERCICIO 02-B (intermedio) - Regla RN-02: tarifa de envio (tabla de decision). Importes en CENTIMOS.
 *  1. Construye en papel la tabla de decision: peso (3 tramos) x zona x express x envio gratis.
 *  2. Convierte cada columna en una fila de it.each. Objetivo: 15 o mas combinaciones.
 *  3. Prueba limites de peso (0, 30, 30.01) y zona nula.
 *  4. Reflexiona: por que trabajar en centimos enteros evita errores que en Java se evitan con BigDecimal?
 */
describe.skip('02-B tarifa de envio', () => {
  it.each<[number, Zona, boolean, number, number]>([
    [1.0, 'NACIONAL', false, 5000, 400],
    // TODO: completa la tabla
  ])('peso=%f zona=%s express=%s subtotal=%i -> %i', (peso, zona, express, subtotal, esperado) => {
    expect(tarifaEnvio(peso, zona, express, subtotal)).toBe(esperado);
  });
});
