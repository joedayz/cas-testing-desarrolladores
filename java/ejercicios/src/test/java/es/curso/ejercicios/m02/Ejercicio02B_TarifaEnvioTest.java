package es.curso.ejercicios.m02;

import es.curso.tienda.dominio.TarifaEnvio;
import es.curso.tienda.dominio.Zona;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * EJERCICIO 02-B (intermedio) - Regla RN-02: tarifa de envio (tabla de decision).
 *
 *  1. Construye en papel la tabla de decision: peso (3 tramos) x zona x express x envio gratis.
 *  2. Convierte cada columna de la tabla en una fila de la prueba parametrizada.
 *  3. Descubre la trampa de BigDecimal: new BigDecimal("4.0") NO es igual (equals) a new BigDecimal("4.00").
 *     Decide si comparas con compareTo o con equals, y justificalo en un comentario.
 *  4. Prueba los limites de peso (0, 30, 30.01) y la zona nula.
 *
 * Objetivo: 15 o mas combinaciones con nombre legible.
 */
//@Disabled("Ejercicio 02-B: quita esta anotacion cuando empieces")
class Ejercicio02B_TarifaEnvioTest {

     
    @DisplayName("Tabla de tarifas de envio segun peso, zona, express y subtotal")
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
        assertEquals(0, esperado.compareTo(real));
    }

    @DisplayName("Rechaza pesos fuera del rango permitido")
    @ParameterizedTest(name = "peso={0} no es valido")
    @ValueSource(doubles = {
            0, -1, 30.01, 100})
    void rechazaPesosFueraDeRango(double peso) {
        assertThrows(IllegalArgumentException.class, () -> {
            TarifaEnvio.calcular(peso, Zona.NACIONAL, false, BigDecimal.valueOf(50.00));
        });
    }

    @Test 
    void rechazaZonaNula() {
        assertThrows(IllegalArgumentException.class, () -> {
            TarifaEnvio.calcular(1.0, null, false, BigDecimal.valueOf(50.00));
        });
    }

    @Test
    void elResultadoSiempreTieneDosDecimales(){
        assertEquals(new BigDecimal("0.00"), 
        TarifaEnvio.calcular(1.0, Zona.NACIONAL, false,
             new BigDecimal("100.00")));
        assertEquals(new BigDecimal("4.00"), 
        TarifaEnvio.calcular(1.0, Zona.NACIONAL, false,
             new BigDecimal("1.00")));
                          
    }
}
