package es.curso.ejercicios.resueltos;

/** Version refactorizada y corregida de PuntosFidelidadLegado (resuelto en clase, ejercicio 02-D). */
public class PuntosFidelidad {

    static final int PUNTOS_MAXIMOS = 1000;
    static final int BONUS_PRIMERA_COMPRA = 50;
    static final int BONUS_TOTAL_ALTO = 100;
    static final double UMBRAL_TOTAL_ALTO = 500;

    public int calcular(double total, String tipo, boolean primeraCompra) {
        if (total <= 0) {
            return 0;
        }
        int puntos = (int) (total / 10);
        if ("PREMIUM".equals(tipo)) {
            puntos *= 2;
        }
        if (primeraCompra) {
            puntos += BONUS_PRIMERA_COMPRA;
        }
        if (total >= UMBRAL_TOTAL_ALTO) {
            puntos += BONUS_TOTAL_ALTO;
        }
        return Math.min(puntos, PUNTOS_MAXIMOS);
    }
}
