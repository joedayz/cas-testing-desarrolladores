package es.curso.ejercicios.m02.resueltos;

import es.curso.tienda.dominio.TarifaEnvio;
import es.curso.tienda.dominio.Zona;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Resuelto en clase: 02-B (intermedio): tabla de decision de RN-02 y comparacion correcta de BigDecimal. */
class TarifaEnvioTest {

    @ParameterizedTest(name = "peso={0} zona={1} express={2} subtotal={3} -> {4}")
    @CsvSource({
            // Nacional, sin express, por debajo del umbral de envio gratis: tramos de peso
            "1.0,  NACIONAL, false, 50.00, 4.00",
            "1.01, NACIONAL, false, 50.00, 7.50",
            "5.0,  NACIONAL, false, 50.00, 7.50",
            "5.01, NACIONAL, false, 50.00, 12.00",
            // Express suma 6,00
            "1.0,  NACIONAL, true,  50.00, 10.00",
            "5.0,  NACIONAL, true,  50.00, 13.50",
            "6.0,  NACIONAL, true,  50.00, 18.00",
            // Internacional multiplica la base por 3
            "1.0,  INTERNACIONAL, false, 50.00, 12.00",
            "5.0,  INTERNACIONAL, false, 50.00, 22.50",
            "6.0,  INTERNACIONAL, false, 50.00, 36.00",
            "1.0,  INTERNACIONAL, true,  50.00, 18.00",
            // Envio gratis solo nacional, sin express y subtotal >= 100,00
            "1.0,  NACIONAL, false, 99.99,  4.00",
            "1.0,  NACIONAL, false, 100.00, 0.00",
            "6.0,  NACIONAL, false, 500.00, 0.00",
            "1.0,  NACIONAL, true,  500.00, 10.00",
            "1.0,  INTERNACIONAL, false, 500.00, 12.00",
            // Peso maximo permitido
            "30.0, NACIONAL, false, 50.00, 12.00"
    })
    void tabla(double peso, Zona zona, boolean express, BigDecimal subtotal, BigDecimal esperado) {
        BigDecimal real = TarifaEnvio.calcular(peso, zona, express, subtotal);
        // compareTo ignora la escala (4.0 == 4.00); equals no. Aqui comparamos el valor.
        assertEquals(0, esperado.compareTo(real), "esperado " + esperado + " pero fue " + real);
    }

    @ParameterizedTest(name = "peso {0} no es valido")
    @ValueSource(doubles = {0, -1, 30.01, 100})
    void rechazaPesosFueraDeRango(double peso) {
        assertThrows(IllegalArgumentException.class,
                () -> TarifaEnvio.calcular(peso, Zona.NACIONAL, false, new BigDecimal("10.00")));
    }

    @Test
    void rechazaZonaNula() {
        assertThrows(IllegalArgumentException.class,
                () -> TarifaEnvio.calcular(1, null, false, new BigDecimal("10.00")));
    }

    @Test
    void elResultadoSiempreTieneDosDecimales() {
        // Importante para mostrar importes y para comparar con equals
        assertEquals(new BigDecimal("0.00"),
                TarifaEnvio.calcular(1, Zona.NACIONAL, false, new BigDecimal("100.00")));
        assertEquals(new BigDecimal("4.00"),
                TarifaEnvio.calcular(1, Zona.NACIONAL, false, new BigDecimal("1.00")));
    }
}
