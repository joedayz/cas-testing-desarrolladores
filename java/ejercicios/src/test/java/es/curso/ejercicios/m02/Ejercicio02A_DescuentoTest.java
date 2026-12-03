package es.curso.ejercicios.m02;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.assertThrows;
import es.curso.tienda.dominio.CalculadoraDescuento;
import es.curso.tienda.dominio.TipoCliente;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.math.BigDecimal;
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
//@Disabled("Ejercicio 02-A: quita esta anotacion cuando empieces")
class Ejercicio02A_DescuentoTest {

    @DisplayName("Porcentaje segun tipo de cliente y unidades (valores limite en 10 y 50)")
    @ParameterizedTest(name = "{0} con {1} unidades -> {2}%")
    @CsvSource({
            "ESTANDAR, 1, 0",
            "ESTANDAR, 9, 0",
            "ESTANDAR, 10, 5",
            "ESTANDAR, 11, 5",
            "ESTANDAR, 49, 5",
            "ESTANDAR, 50, 10",
            "ESTANDAR, 51, 10",
            "ESTANDAR, 1000, 10",
            // cliente premium: +5 puntos
            "PREMIUM, 1, 5",
            "PREMIUM, 9, 5",
            "PREMIUM, 10, 10",
            "PREMIUM, 11, 10",
            "PREMIUM, 49, 10",
            "PREMIUM, 50, 15",
            "PREMIUM, 51, 15",
            "PREMIUM, 1000, 15"
            
    })
    void porcentaje(TipoCliente tipo, int unidades, int esperado) {
        assertEquals(esperado, CalculadoraDescuento.porcentaje(tipo, unidades));
    }

    @DisplayName("Las unidades deben ser mayores que 0")
    @ParameterizedTest(name = "{0} unidades no es valido")
    @CsvSource({
            "0",
            "-1",
            "-100"
    })
    void rechazaUnidadesNoPositivas(int unidades) {
        assertThrows(IllegalArgumentException.class, () -> 
        CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, unidades));
    }

    @DisplayName("El tipo de cliente no puede ser nulo")
    @Test 
    void rechazaTipoClienteNulo(){
               assertThrows(IllegalArgumentException.class, () -> 
        CalculadoraDescuento.porcentaje(null, 10));
    }

    @DisplayName("El importe del descuento se redondea a dos decimales")
    @Test
    void importeDelDescuentoSeRedondeaADosDecimales() {
        // 33,33 * 5% = 1,6665 -> redondeado a 1,67
        BigDecimal importe = CalculadoraDescuento.importe(TipoCliente.ESTANDAR, 10, 
            new BigDecimal("33.33")); // ejemplo: 100 * 5% = 5.00, redondeado a 2 decimales
        assertEquals(new BigDecimal("1.67"), importe);
    }

    @DisplayName("El importe sin descuento es cero")
    @Test
    void importeSinDescuentoEsCero() {

        BigDecimal importe = CalculadoraDescuento.importe(TipoCliente.ESTANDAR, 3, 
            new BigDecimal("59.90"));
        assertEquals(0, importe.compareTo(BigDecimal.ZERO));
    }
}
