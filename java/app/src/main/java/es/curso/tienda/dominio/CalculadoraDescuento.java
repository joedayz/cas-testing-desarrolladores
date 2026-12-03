package es.curso.tienda.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Regla de negocio RN-01 (descuento):
 * <ul>
 *   <li>Menos de 10 unidades: 0 %.</li>
 *   <li>De 10 a 49 unidades: 5 %.</li>
 *   <li>50 o mas unidades: 10 %.</li>
 *   <li>Cliente PREMIUM: +5 puntos porcentuales sobre lo anterior.</li>
 *   <li>El descuento total nunca supera el 15 %.</li>
 *   <li>Unidades menores o iguales a 0: error (IllegalArgumentException).</li>
 * </ul>
 */
public final class CalculadoraDescuento {

    public static final int UMBRAL_MEDIO = 10;
    public static final int UMBRAL_ALTO = 50;

    private CalculadoraDescuento() {
    }

    /** Devuelve el porcentaje de descuento (0, 5, 10 o 15). */
    public static int porcentaje(TipoCliente tipo, int unidades) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de cliente es obligatorio");
        }
        if (unidades <= 0) {
            throw new IllegalArgumentException("Las unidades deben ser mayores que 0");
        }
        int base;
        if (unidades >= UMBRAL_ALTO) {
            base = 10;
        } else if (unidades >= UMBRAL_MEDIO) {
            base = 5;
        } else {
            base = 0;
        }
        int extra = tipo == TipoCliente.PREMIUM ? 5 : 0;
        return Math.min(base + extra, 15);
    }

    /** Importe del descuento sobre el subtotal, redondeado a 2 decimales. */
    public static BigDecimal importe(TipoCliente tipo, int unidades, BigDecimal subtotal) {
        int pct = porcentaje(tipo, unidades);
        return subtotal.multiply(BigDecimal.valueOf(pct))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
