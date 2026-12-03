package es.curso.ejercicios.m02.resueltos;

import es.curso.tienda.dominio.CalculadoraDescuento;
import es.curso.tienda.dominio.TipoCliente;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Resuelto en clase: 02-A (basico): particiones de equivalencia y valores limite de RN-01. */
class DescuentoTest {

    @DisplayName("Porcentaje segun tipo de cliente y unidades (valores limite en 10 y 50)")
    @ParameterizedTest(name = "{0} con {1} unidades -> {2}%")
    @CsvSource({
            // cliente estandar
            "ESTANDAR, 1, 0", "ESTANDAR, 9, 0", "ESTANDAR, 10, 5", "ESTANDAR, 11, 5",
            "ESTANDAR, 49, 5", "ESTANDAR, 50, 10", "ESTANDAR, 51, 10", "ESTANDAR, 1000, 10",
            // cliente premium: +5 puntos
            "PREMIUM, 1, 5", "PREMIUM, 9, 5", "PREMIUM, 10, 10", "PREMIUM, 49, 10",
            "PREMIUM, 50, 15", "PREMIUM, 51, 15"
    })
    void porcentaje(TipoCliente tipo, int unidades, int esperado) {
        assertEquals(esperado, CalculadoraDescuento.porcentaje(tipo, unidades));
    }

    @ParameterizedTest(name = "{0} unidades no es valido")
    @CsvSource({"0", "-1", "-100"})
    void rechazaUnidadesNoPositivas(int unidades) {
        assertThrows(IllegalArgumentException.class,
                () -> CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, unidades));
    }

    @Test
    void rechazaTipoClienteNulo() {
        assertThrows(IllegalArgumentException.class, () -> CalculadoraDescuento.porcentaje(null, 10));
    }

    @Test
    void importeDelDescuentoSeRedondeaADosDecimales() {
        // 33,33 * 5 % = 1,6665 -> 1,67 (HALF_UP)
        BigDecimal importe = CalculadoraDescuento.importe(TipoCliente.ESTANDAR, 10, new BigDecimal("33.33"));
        assertEquals(new BigDecimal("1.67"), importe);
    }

    @Test
    void importeSinDescuentoEsCero() {
        BigDecimal importe = CalculadoraDescuento.importe(TipoCliente.ESTANDAR, 3, new BigDecimal("59.90"));
        assertEquals(0, importe.compareTo(BigDecimal.ZERO));
    }
}
