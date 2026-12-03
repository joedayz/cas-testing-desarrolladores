package es.curso.ejercicios.m05;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * EJERCICIO 05-E (avanzado) - Regresion reutilizable: la matriz de estados (RN-03) por HTTP.
 *
 * En el modulo 02 probaste la matriz 5 estados x 4 acciones sobre la clase Pedido. Ahora la pruebas a traves de
 * la API, con una unica prueba parametrizada de 20 filas.
 *
 *  1. Usa api.pedidoEnEstado(EstadoPedido) para dejar un pedido en cada estado (usando solo la API).
 *  2. Decide quien ejecuta cada accion (pagar y cancelar: ana; enviar y entregar: admin).
 *  3. Las 5 transiciones validas devuelven 200; las 15 invalidas, 409 ESTADO_INVALIDO.
 *  4. En ambos casos, consulta el pedido despues y comprueba el estado final (que no cambia en las invalidas).
 *  5. Comprueba que tus datos suman 20 combinaciones.
 *
 * Preguntas:
 *   - Si manana se anade el estado DEVUELTO, que cambias? Cuantas lineas?
 *   - Por que esta bateria sirve igual para la API que para la clase del modulo 02? (el oraculo es el mismo)
 *   - Que parte de TiendaApi hace posible que la prueba sea corta?
 */
@Disabled("Ejercicio 05-E: quita esta anotacion cuando empieces")
class Ejercicio05E_RegresionReutilizableTest extends ApiBase {

    @Test
    void matrizDeTransicionesPorHttp() {
        // TODO: @ParameterizedTest + @MethodSource con 20 casos
    }
}
