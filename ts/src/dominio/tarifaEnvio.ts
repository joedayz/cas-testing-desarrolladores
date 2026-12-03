import type { Zona } from './tipos';

/**
 * Regla RN-02 (tarifa de envio) en CENTIMOS.
 *  peso <= 1 -> 400 | <= 5 -> 750 | > 5 -> 1200 ; INTERNACIONAL x3 ; express +600 (despues de la zona)
 *  Gratis: NACIONAL, sin express y subtotal con descuento >= 10000 centimos.
 *  Peso <= 0 o > 30: error.
 */
export function tarifaEnvio(pesoKg: number, zona: Zona, express: boolean, subtotalConDescuentoCentimos: number): number {
  if (!zona) throw new Error('La zona es obligatoria');
  if (!(pesoKg > 0 && pesoKg <= 30)) throw new Error('El peso debe estar entre 0 (excluido) y 30 kg');
  if (zona === 'NACIONAL' && !express && subtotalConDescuentoCentimos >= 10000) return 0;
  let base = pesoKg <= 1 ? 400 : pesoKg <= 5 ? 750 : 1200;
  if (zona === 'INTERNACIONAL') base *= 3;
  if (express) base += 600;
  return base;
}
