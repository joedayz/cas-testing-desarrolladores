package es.curso.ejercicios.m02.resueltos;

import es.curso.didactico.legado.PuntosFidelidadLegado;
import es.curso.ejercicios.resueltos.PuntosFidelidad;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * Solucion 02-D (avanzado): rescatar codigo heredado.
 * 1) Pruebas de caracterizacion sobre el codigo legado (fijan lo que hace hoy).
 * 2) Prueba que reproduce INC-212.
 * 3) Refactor + correccion, protegidos por las pruebas anteriores.
 */
class PuntosFidelidadTest {

    private final PuntosFidelidadLegado legado = new PuntosFidelidadLegado();
    private final PuntosFidelidad refactorizado = new PuntosFidelidad();

    private static final String CASOS = """
            0,      ESTANDAR, false, 0
            -5,     ESTANDAR, false, 0
            9.99,   ESTANDAR, false, 0
            10,     ESTANDAR, false, 1
            99.99,  ESTANDAR, false, 9
            100,    PREMIUM,  false, 20
            100,    ESTANDAR, true,  60
            100,    PREMIUM,  true,  70
            100,    ,         false, 10
            499.99, ESTANDAR, false, 49
            500.01, ESTANDAR, false, 150
            800,    ESTANDAR, false, 180
            5000,   PREMIUM,  true,  1000
            """;

    @DisplayName("Caracterizacion: el legado ya hace esto (excepto el caso del limite 500)")
    @ParameterizedTest(name = "total={0} tipo={1} primera={2} -> {3}")
    @CsvSource(textBlock = CASOS, ignoreLeadingAndTrailingWhitespace = true)
    void caracterizacionDelLegado(double total, String tipo, boolean primera, int esperado) {
        assertEquals(esperado, legado.calcular(total, tipo, primera));
    }

    @DisplayName("El refactor conserva el comportamiento en todos los casos anteriores")
    @ParameterizedTest(name = "total={0} tipo={1} primera={2} -> {3}")
    @CsvSource(textBlock = CASOS, ignoreLeadingAndTrailingWhitespace = true)
    void elRefactorConservaElComportamiento(double total, String tipo, boolean primera, int esperado) {
        assertEquals(esperado, refactorizado.calcular(total, tipo, primera));
    }

    @Test
    @DisplayName("INC-212: con exactamente 500 EUR el legado NO da el bonus (defecto reproducido)")
    void reproduceElDefecto() {
        // Segun la especificacion, 500 EUR -> 50 + 100 = 150 puntos
        assertNotEquals(150, legado.calcular(500, "ESTANDAR", false));
        assertEquals(50, legado.calcular(500, "ESTANDAR", false));
    }

    @Test
    @DisplayName("INC-212 corregido: con exactamente 500 EUR se concede el bonus")
    void defectoCorregido() {
        assertEquals(150, refactorizado.calcular(500, "ESTANDAR", false));
    }

    @Test
    void elMaximoSeAplicaDespuesDeLosBonus() {
        assertEquals(1000, refactorizado.calcular(5000, "PREMIUM", true));
    }
}
