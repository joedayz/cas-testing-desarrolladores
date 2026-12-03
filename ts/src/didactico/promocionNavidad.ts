/**
 * CODIGO CON DEPENDENCIA OCULTA DEL RELOJ.
 * RN-08: del 1 al 24 de diciembre (ambos incluidos) se suman 5 puntos de descuento. Resto del ano: 0.
 * Problema: usa new Date(); el resultado depende del dia en que se ejecuta la prueba.
 */
export function puntosExtraNavidad(): number {
  const hoy = new Date();
  return hoy.getMonth() === 11 && hoy.getDate() <= 24 ? 5 : 0;
}

/** Version testable: recibe la fecha como parametro (solucion por inyeccion). */
export function puntosExtraNavidadEn(fecha: Date): number {
  return fecha.getMonth() === 11 && fecha.getDate() <= 24 ? 5 : 0;
}
