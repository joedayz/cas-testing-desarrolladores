package es.curso.didactico;

import java.time.LocalDate;

/**
 * CODIGO CON DEPENDENCIA OCULTA DEL RELOJ.
 * Regla RN-08: del 1 al 24 de diciembre (ambos incluidos) se suman 5 puntos de descuento. Resto del ano: 0.
 * Problema: usa LocalDate.now(); la prueba pasa o falla segun el dia en que se ejecute.
 */
public class PromocionNavidad {

    public int puntosExtra() {
        LocalDate hoy = LocalDate.now();
        boolean diciembre = hoy.getMonthValue() == 12;
        return diciembre && hoy.getDayOfMonth() <= 24 ? 5 : 0;
    }
}
