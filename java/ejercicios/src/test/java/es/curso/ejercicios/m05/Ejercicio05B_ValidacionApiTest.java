package es.curso.ejercicios.m05;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * EJERCICIO 05-B (intermedio) - Entradas incorrectas y valores limite.
 *
 * Parte de TiendaApi.pedidoValido() y modifica UN solo campo cada vez (asi sabes que causa el fallo).
 * Estructura sugerida: @ParameterizedTest con @MethodSource que devuelve (nombre, Consumer<Map> cambio).
 *
 *  1. Debe devolver 400 con el contrato de error y codigo SOLICITUD_INVALIDA:
 *       producto vacio / solo espacios / ausente; 0 y -1 unidades; unidades como texto;
 *       precio 0, negativo y como texto; peso 0 y 30,01; zona ausente y desconocida;
 *       tipo de cliente ausente y desconocido.
 *  2. Tambien 400: JSON mal formado, cuerpo vacio y un id no numerico en la ruta (/api/pedidos/abc).
 *  3. Debe aceptarse (201) en el limite: 1 unidad, precio 0,01, peso 0,01, peso 30, sin el campo "express".
 *
 * Pregunta: por que son importantes las pruebas de los valores que SI se aceptan en el limite?
 * Pista de diseno: si una prueba tiene 15 casos, el nombre del caso debe aparecer en el informe.
 */
@Disabled("Ejercicio 05-B: quita esta anotacion cuando empieces")
class Ejercicio05B_ValidacionApiTest extends ApiBase {

    @Test
    void rechazaEntradasInvalidas() {
        // TODO
    }

    @Test
    void aceptaValoresLimite() {
        // TODO
    }
}
