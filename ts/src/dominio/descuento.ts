import type { TipoCliente } from './tipos';

/**
 * Regla RN-01 (descuento):
 *  - < 10 unidades: 0 %   - 10 a 49: 5 %   - >= 50: 10 %
 *  - Cliente PREMIUM: +5 puntos.   - Maximo 15 %.
 *  - unidades <= 0 (o no entero): error.
 */
export function porcentajeDescuento(tipo: TipoCliente, unidades: number): number {
  if (!tipo) throw new Error('El tipo de cliente es obligatorio');
  if (!Number.isInteger(unidades) || unidades <= 0) throw new Error('Las unidades deben ser un entero mayor que 0');
  const base = unidades >= 50 ? 10 : unidades >= 10 ? 5 : 0;
  const extra = tipo === 'PREMIUM' ? 5 : 0;
  return Math.min(base + extra, 15);
}

/** Importe del descuento en CENTIMOS (enteros: evita errores de coma flotante), redondeo half-up. */
export function importeDescuento(tipo: TipoCliente, unidades: number, subtotalCentimos: number): number {
  return Math.round((subtotalCentimos * porcentajeDescuento(tipo, unidades)) / 100);
}
