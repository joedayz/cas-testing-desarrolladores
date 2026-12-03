package es.curso.tienda.heredada;

import es.curso.tienda.dominio.TarifaEnvio;
import es.curso.tienda.dominio.Zona;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Suite heredada: recorre todas las ramas pero solo comprueba que el resultado "no es negativo". */
class TarifaEnvioTest {

    private static final BigDecimal SUBTOTAL_BAJO = new BigDecimal("50.00");
    private static final BigDecimal SUBTOTAL_ALTO = new BigDecimal("500.00");

    @Test
    void testNacional() {
        BigDecimal r1 = TarifaEnvio.calcular(0.5, Zona.NACIONAL, false, SUBTOTAL_BAJO);
        BigDecimal r2 = TarifaEnvio.calcular(3, Zona.NACIONAL, false, SUBTOTAL_BAJO);
        BigDecimal r3 = TarifaEnvio.calcular(10, Zona.NACIONAL, false, SUBTOTAL_BAJO);
        assertTrue(r1.compareTo(BigDecimal.ZERO) >= 0);
        assertTrue(r2.compareTo(BigDecimal.ZERO) >= 0);
        assertTrue(r3.compareTo(BigDecimal.ZERO) >= 0);
    }

    @Test
    void testInternacional() {
        BigDecimal r1 = TarifaEnvio.calcular(0.5, Zona.INTERNACIONAL, false, SUBTOTAL_BAJO);
        BigDecimal r2 = TarifaEnvio.calcular(3, Zona.INTERNACIONAL, true, SUBTOTAL_BAJO);
        assertTrue(r1.compareTo(BigDecimal.ZERO) >= 0);
        assertTrue(r2.compareTo(BigDecimal.ZERO) >= 0);
    }

    @Test
    void testGratis() {
        BigDecimal r = TarifaEnvio.calcular(1, Zona.NACIONAL, false, SUBTOTAL_ALTO);
        assertTrue(r.compareTo(BigDecimal.ZERO) >= 0);
    }

    @Test
    void testExpressYPesos() {
        BigDecimal r1 = TarifaEnvio.calcular(1, Zona.NACIONAL, true, SUBTOTAL_BAJO);
        BigDecimal r2 = TarifaEnvio.calcular(5, Zona.NACIONAL, true, SUBTOTAL_BAJO);
        BigDecimal r3 = TarifaEnvio.calcular(30, Zona.NACIONAL, true, SUBTOTAL_BAJO);
        assertTrue(r1.signum() >= 0 && r2.signum() >= 0 && r3.signum() >= 0);
    }

    @Test
    void testErrores() {
        try {
            TarifaEnvio.calcular(0, Zona.NACIONAL, false, SUBTOTAL_BAJO);
            TarifaEnvio.calcular(31, Zona.NACIONAL, false, SUBTOTAL_BAJO);
            TarifaEnvio.calcular(1, null, false, SUBTOTAL_BAJO);
        } catch (IllegalArgumentException e) {
            System.out.println("error esperado");
        }
    }
}
