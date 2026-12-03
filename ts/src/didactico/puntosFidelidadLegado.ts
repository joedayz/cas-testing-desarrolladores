/**
 * CODIGO HEREDADO (a proposito poco limpio). No se modifica hasta tener pruebas.
 *
 * Regla RN-07 segun la especificacion funcional:
 *  - 1 punto por cada 10 EUR completos del total (se descartan decimales).
 *  - PREMIUM: puntos x2.   - Primera compra: +50.
 *  - Total mayor o IGUAL a 500 EUR: +100.   - Maximo 1000.   - Total <= 0: 0 puntos.
 * Incidencia INC-212: "los clientes que compran exactamente 500 EUR no reciben el bonus".
 */
export function puntosFidelidadLegado(total: number, tipo: string | null, primeraCompra: boolean): number {
  let p = 0;
  if (total > 0) {
    p = Math.floor(total / 10);
    if (tipo != null) {
      if (tipo === 'PREMIUM') {
        p = p * 2;
      }
    }
    if (primeraCompra == true) {
      p = p + 50;
    }
    if (total > 500) {
      p = p + 100;
    }
    if (p > 1000) {
      p = 1000;
    }
  } else {
    p = 0;
  }
  return p;
}
