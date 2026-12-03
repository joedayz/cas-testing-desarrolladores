import { describe, expect, it } from 'vitest';
import { importeDescuento, porcentajeDescuento } from '../src/dominio/descuento';

// SUITE HEREDADA del proyecto (escrita "para subir la cobertura"). NO es un ejemplo a seguir: material del modulo 08.
describe('descuento', () => {
  it('test1', () => {
    porcentajeDescuento('ESTANDAR', 5);
    porcentajeDescuento('ESTANDAR', 10);
    porcentajeDescuento('ESTANDAR', 50);
    porcentajeDescuento('PREMIUM', 5);
    porcentajeDescuento('PREMIUM', 10);
    porcentajeDescuento('PREMIUM', 50);
  });

  it('test2', () => {
    expect(porcentajeDescuento('PREMIUM', 20)).toBeDefined();
  });

  it('test3', () => {
    console.log('descuento:', porcentajeDescuento('ESTANDAR', 60));
    expect(true).toBe(true);
  });

  it('descuento diez', () => {
    expect(porcentajeDescuento('ESTANDAR', 60)).toBeGreaterThanOrEqual(0);
  });

  it('descuento diez bis', () => {
    expect(porcentajeDescuento('ESTANDAR', 60)).toBeGreaterThanOrEqual(0);
  });

  it('descuento diez ter', () => {
    expect(porcentajeDescuento('ESTANDAR', 60)).toBeGreaterThanOrEqual(0);
  });

  it('importe', () => {
    // el "esperado" repite la formula de produccion
    const esperado = Math.round((20000 * porcentajeDescuento('ESTANDAR', 10)) / 100);
    expect(importeDescuento('ESTANDAR', 10, 20000)).toBe(esperado);
  });

  it('invalidas', () => {
    try {
      porcentajeDescuento('ESTANDAR', 0);
    } catch (e) {
      // ok
    }
    try {
      porcentajeDescuento(undefined as never, 5);
    } catch (e) {
      // ok
    }
  });

  it.skip('limites pendientes', () => {
    // TODO: probar los limites 9/10 y 49/50
  });
});
