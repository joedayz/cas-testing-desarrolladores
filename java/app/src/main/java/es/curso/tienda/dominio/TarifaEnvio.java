package es.curso.tienda.dominio;

import java.math.BigDecimal;

/**
 * Regla de negocio RN-02 (tarifa de envio), pensada como tabla de decision.
 *
 * <pre>
 * Tarifa base segun peso (kg):        Recargos:
 *   peso &lt;= 1   -> 4,00               zona INTERNACIONAL -> base x 3
 *   peso &lt;= 5   -> 7,50               express            -> +6,00 (despues de la zona)
 *   peso &gt;  5   -> 12,00
 *
 * Envio gratis: zona NACIONAL, sin express y subtotal (con descuento) &gt;= 100,00.
 * Peso &lt;= 0 o &gt; 30 kg: IllegalArgumentException.
 * </pre>
 */
public final class TarifaEnvio {

    public static final BigDecimal UMBRAL_GRATIS = new BigDecimal("100.00");

    private TarifaEnvio() {
    }

    public static BigDecimal calcular(double pesoKg, Zona zona, boolean express, BigDecimal subtotalConDescuento) {
        if (zona == null) {
            throw new IllegalArgumentException("La zona es obligatoria");
        }
        if (pesoKg <= 0 || pesoKg > 30) {
            throw new IllegalArgumentException("El peso debe estar entre 0 (excluido) y 30 kg");
        }
        boolean gratis = zona == Zona.NACIONAL
                && !express
                && subtotalConDescuento.compareTo(UMBRAL_GRATIS) >= 0;
        if (gratis) {
            return BigDecimal.ZERO.setScale(2);
        }
        BigDecimal base;
        if (pesoKg <= 1) {
            base = new BigDecimal("4.00");
        } else if (pesoKg <= 5) {
            base = new BigDecimal("7.50");
        } else {
            base = new BigDecimal("12.00");
        }
        if (zona == Zona.INTERNACIONAL) {
            base = base.multiply(BigDecimal.valueOf(3));
        }
        if (express) {
            base = base.add(new BigDecimal("6.00"));
        }
        return base.setScale(2);
    }
}
