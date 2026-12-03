import { porcentajeDescuento } from '../dominio/descuento';
import type { TipoCliente } from '../dominio/tipos';

export type Descuento = (tipo: TipoCliente, unidades: number) => number;

export const ORIGINAL: Descuento = porcentajeDescuento;

function base(t: TipoCliente, u: number, medioExclusivo: boolean, altoExclusivo: boolean): number {
  if (u <= 0) throw new Error('unidades');
  const b = (altoExclusivo ? u > 50 : u >= 50) ? 10 : (medioExclusivo ? u > 10 : u >= 10) ? 5 : 0;
  return Math.min(b + (t === 'PREMIUM' ? 5 : 0), 15);
}

/** Variantes defectuosas de RN-01 con UN error realista cada una (ejercicio "mata a los mutantes"). */
export const MUTANTES: Record<string, Descuento> = {
  'M1 umbral medio exclusivo (> 10)': (t, u) => base(t, u, true, false),
  'M2 umbral alto exclusivo (> 50)': (t, u) => base(t, u, false, true),
  'M3 premium sin bonus en tramo bajo': (t, u) => {
    const b = porcentajeDescuento('ESTANDAR', u);
    return t === 'PREMIUM' && b > 0 ? b + 5 : b;
  },
  'M4 acepta 0 unidades': (t, u) => (u === 0 ? 0 : porcentajeDescuento(t, u)),
  'M5 premium sin bonus en tramo alto': (t, u) => (t === 'PREMIUM' && u >= 50 ? 10 : porcentajeDescuento(t, u)),
};
