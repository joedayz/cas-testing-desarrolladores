package es.curso.ejercicios.m02;

import es.curso.tienda.dominio.CalculadoraDescuento;
import es.curso.tienda.dominio.TipoCliente;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * EJERCICIO 02-A (basico) - Regla RN-01: descuento por volumen.
 *
 * Lee la regla en CalculadoraDescuento (Javadoc). Despues:
 *  1. Dibuja las particiones de equivalencia por tipo de cliente y unidades.
 *  2. Elige los valores limite de cada particion.
 *  3. Completa la prueba parametrizada (ya tienes 2 filas de ejemplo).
 *  4. Anade las pruebas de error (unidades <= 0, tipo nulo).
 *
 * Quita @Disabled cuando empieces. Ejecuta: mvn -pl ejercicios test -Dtest=Ejercicio02A*
 */
@Disabled("Ejercicio 02-A: quita esta anotacion cuando empieces")
class Ejercicio02A_DescuentoTest {

    @ParameterizedTest(name = "{0} con {1} unidades -> {2}%")
    @CsvSource({
            "ESTANDAR, 1, 0",
            "ESTANDAR, 10, 5"
            // TODO: anade las filas que faltan (valores limite en 9/10, 49/50 y para PREMIUM)
    })
    void porcentaje(TipoCliente tipo, int unidades, int esperado) {
        assertEquals(esperado, CalculadoraDescuento.porcentaje(tipo, unidades));
    }

    @Test
    void rechazaUnidadesNoPositivas() {
        // TODO: comprueba que 0 y -1 lanzan IllegalArgumentException (assertThrows)
    }

    @Test
    void importeSeRedondeaADosDecimales() {
        // TODO: busca un subtotal cuyo descuento tenga mas de 2 decimales y comprueba el redondeo
    }
}
