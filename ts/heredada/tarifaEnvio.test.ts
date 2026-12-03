import { describe, expect, it } from 'vitest';
import { tarifaEnvio } from '../src/dominio/tarifaEnvio';

// Suite heredada: recorre todas las ramas pero solo comprueba que el resultado "no es negativo".
describe('tarifa de envio', () => {
  it('nacional', () => {
    expect(tarifaEnvio(0.5, 'NACIONAL', false, 5000)).toBeGreaterThanOrEqual(0);
    expect(tarifaEnvio(3, 'NACIONAL', false, 5000)).toBeGreaterThanOrEqual(0);
    expect(tarifaEnvio(10, 'NACIONAL', false, 5000)).toBeGreaterThanOrEqual(0);
  });

  it('internacional', () => {
    expect(tarifaEnvio(0.5, 'INTERNACIONAL', false, 5000)).toBeGreaterThanOrEqual(0);
    expect(tarifaEnvio(3, 'INTERNACIONAL', true, 5000)).toBeGreaterThanOrEqual(0);
  });

  it('gratis', () => {
    expect(tarifaEnvio(1, 'NACIONAL', false, 50000)).toBeGreaterThanOrEqual(0);
  });

  it('express y pesos', () => {
    const r = [tarifaEnvio(1, 'NACIONAL', true, 5000), tarifaEnvio(5, 'NACIONAL', true, 5000), tarifaEnvio(30, 'NACIONAL', true, 5000)];
    expect(r.every((x) => x >= 0)).toBe(true);
  });

  it('errores', () => {
    try {
      tarifaEnvio(0, 'NACIONAL', false, 5000);
      tarifaEnvio(31, 'NACIONAL', false, 5000);
      tarifaEnvio(1, undefined as never, false, 5000);
    } catch (e) {
      console.log('error esperado');
    }
  });
});
