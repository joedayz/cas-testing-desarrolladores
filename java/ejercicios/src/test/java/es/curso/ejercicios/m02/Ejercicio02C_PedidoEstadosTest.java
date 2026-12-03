package es.curso.ejercicios.m02;

import es.curso.tienda.dominio.EstadoPedido;
import es.curso.tienda.dominio.Pedido;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

/**
 * EJERCICIO 02-C (intermedio) - Regla RN-03: transiciones de estado del pedido.
 *
 *  1. Dibuja el diagrama de estados y la matriz estado x accion (5 estados x 4 acciones).
 *  2. Escribe un metodo auxiliar enEstado(EstadoPedido) que lleve un pedido nuevo al estado deseado.
 *  3. Prueba las 5 transiciones validas con una prueba parametrizada (@MethodSource).
 *  4. Prueba las 15 invalidas: deben lanzar EstadoInvalidoException Y dejar el estado intacto.
 *
 * Pregunta de reflexion: por que comprobar que el estado no cambia tras el error?
 */
@Disabled("Ejercicio 02-C: quita esta anotacion cuando empieces")
class Ejercicio02C_PedidoEstadosTest {

    private static Pedido nuevo() {
        return new Pedido("ana", "Teclado", 2, new BigDecimal("20.00"), new BigDecimal("0.00"), new BigDecimal("4.00"));
    }

    // TODO: private static Pedido enEstado(EstadoPedido destino) { ... }

    @Test
    void transicionesValidas() {
        // TODO
    }

    @Test
    void transicionesInvalidas() {
        // TODO
    }
}
