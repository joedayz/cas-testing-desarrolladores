package es.curso.ejercicios.m02;

import es.curso.tienda.dominio.TarifaEnvio;
import es.curso.tienda.dominio.Zona;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
@Disabled("Ejercicio 02-B: quita esta anotacion cuando empieces")
class Ejercicio02B_TarifaEnvioTest {

    @ParameterizedTest(name = "peso={0} zona={1} express={2} subtotal={3} -> {4}")
    @CsvSource({
            "1.0, NACIONAL, false, 50.00, 4.00"
            // TODO: completa la tabla de decision
    })
    void tabla(double peso, Zona zona, boolean express, BigDecimal subtotal, BigDecimal esperado) {
        BigDecimal real = TarifaEnvio.calcular(peso, zona, express, subtotal);
        // TODO: elige la comparacion correcta
        assertEquals(esperado, real);
    }

    @Test
    void rechazaPesosYZonasInvalidos() {
        // TODO
    }
}
