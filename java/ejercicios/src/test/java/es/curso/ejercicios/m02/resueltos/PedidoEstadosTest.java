package es.curso.ejercicios.m02.resueltos;


import es.curso.tienda.dominio.EstadoInvalidoException;
import es.curso.tienda.dominio.EstadoPedido;
import es.curso.tienda.dominio.Pedido;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static es.curso.tienda.dominio.EstadoPedido.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Solucion 02-C (intermedio): transiciones de estado de RN-03 como matriz estado x accion. */
class PedidoEstadosTest {

    private static Pedido nuevo() {
        return new Pedido("ana", "Teclado", 2, new BigDecimal("20.00"), new BigDecimal("0.00"), new BigDecimal("4.00"));
    }

    /** Lleva un pedido nuevo al estado pedido recorriendo transiciones validas. */
    private static Pedido enEstado(EstadoPedido destino) {
        Pedido p = nuevo();
        switch (destino) {
            case CREADO -> { }
            case PAGADO -> p.pagar();
            case ENVIADO -> { p.pagar(); p.enviar(); }
            case ENTREGADO -> { p.pagar(); p.enviar(); p.entregar(); }
            case CANCELADO -> p.cancelar();
        }
        return p;
    }

    private static Arguments caso(String accion, EstadoPedido origen, EstadoPedido resultado) {
        return Arguments.of(accion, origen, resultado);
    }

    private static void ejecutar(String accion, Pedido p) {
        Consumer<Pedido> op = switch (accion) {
            case "pagar" -> Pedido::pagar;
            case "enviar" -> Pedido::enviar;
            case "entregar" -> Pedido::entregar;
            case "cancelar" -> Pedido::cancelar;
            default -> throw new IllegalArgumentException(accion);
        };
        op.accept(p);
    }

    static Stream<Arguments> transicionesValidas() {
        return Stream.of(
                caso("pagar", CREADO, PAGADO),
                caso("cancelar", CREADO, CANCELADO),
                caso("enviar", PAGADO, ENVIADO),
                caso("cancelar", PAGADO, CANCELADO),
                caso("entregar", ENVIADO, ENTREGADO));
    }

    static Stream<Arguments> transicionesInvalidas() {
        return Stream.of(
                Arguments.of("enviar", CREADO), Arguments.of("entregar", CREADO),
                Arguments.of("pagar", PAGADO), Arguments.of("entregar", PAGADO),
                Arguments.of("pagar", ENVIADO), Arguments.of("enviar", ENVIADO), Arguments.of("cancelar", ENVIADO),
                Arguments.of("pagar", ENTREGADO), Arguments.of("enviar", ENTREGADO),
                Arguments.of("entregar", ENTREGADO), Arguments.of("cancelar", ENTREGADO),
                Arguments.of("pagar", CANCELADO), Arguments.of("enviar", CANCELADO),
                Arguments.of("entregar", CANCELADO), Arguments.of("cancelar", CANCELADO));
    }

    @ParameterizedTest(name = "{0} desde {1} -> {2}")
    @MethodSource("transicionesValidas")
    void transicionPermitida(String accion, EstadoPedido origen, EstadoPedido esperado) {
        Pedido p = enEstado(origen);
        ejecutar(accion, p);
        assertEquals(esperado, p.getEstado());
    }

    @ParameterizedTest(name = "{0} desde {1} esta prohibido")
    @MethodSource("transicionesInvalidas")
    void transicionProhibidaNoCambiaElEstado(String accion, EstadoPedido origen) {
        Pedido p = enEstado(origen);
        assertThrows(EstadoInvalidoException.class, () -> ejecutar(accion, p));
        assertEquals(origen, p.getEstado(), "un intento fallido no debe alterar el estado");
    }

    @Test
    void laMatrizCubreTodasLasCombinaciones() {
        // 4 acciones x 5 estados = 20 combinaciones: 5 validas + 15 invalidas
        long validas = transicionesValidas().count();
        long invalidas = transicionesInvalidas().count();
        assertEquals(20, validas + invalidas);
    }

    @Test
    void totalEsPrecioPorUnidadesMenosDescuentoMasEnvio() {
        Pedido p = new Pedido("ana", "Ratón", 3, new BigDecimal("10.00"), new BigDecimal("3.00"), new BigDecimal("4.00"));
        assertEquals(new BigDecimal("31.00"), p.getTotal());
    }
}
