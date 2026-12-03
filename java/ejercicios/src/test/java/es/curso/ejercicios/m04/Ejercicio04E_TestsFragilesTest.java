package es.curso.ejercicios.m04;

import es.curso.tienda.TiendaApplication;
import es.curso.tienda.dominio.Pedido;
import es.curso.tienda.dominio.PedidoRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * EJERCICIO 04-E (avanzado) - Pruebas "que funcionan en mi maquina": repetibilidad.
 *
 * Esta clase tiene pruebas que pasan en un orden y fallan en otro, porque comparten estado.
 *
 *  1. Ejecutala tal cual (quita @Disabled): pasan, porque el orden esta fijado con @Order.
 *  2. Quita @TestMethodOrder y ejecuta con orden aleatorio:
 *       mvn -pl ejercicios test -Dtest=Ejercicio04E* -Djunit.jupiter.testmethod.order.default=org.junit.jupiter.api.MethodOrderer\$Random
 *     Repitelo 5 veces. Cuales fallan y por que?
 *  3. Diagnostico: es un DEFECTO DE LA APLICACION o un PROBLEMA DE LAS PRUEBAS? Justificalo.
 *  4. Corrige las pruebas para que cada una sea independiente (preparacion y limpieza propias) y pasen
 *     siempre, en cualquier orden. No cambies el codigo de la aplicacion.
 *  5. Anota las 3 reglas que aplicaste.
 */
@Disabled("Ejercicio 04-E: quita esta anotacion cuando empieces")
@SpringBootTest(classes = TiendaApplication.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class Ejercicio04E_TestsFragilesTest {

    @Autowired PedidoRepository repositorio;

    private Pedido nuevo(String cliente) {
        return new Pedido(cliente, "Teclado", 1, new BigDecimal("10.00"), BigDecimal.ZERO, BigDecimal.ZERO);
    }

    @Test
    @Order(1)
    void guardaUnPedido() {
        repositorio.save(nuevo("ana"));
        assertEquals(1, repositorio.count());
    }

    @Test
    @Order(2)
    void yaHayUnPedidoDeLaPruebaAnterior() {
        // Depende de la prueba anterior: asume que ya existe un pedido
        assertEquals(1, repositorio.findByCliente("ana").size());
    }

    @Test
    @Order(3)
    void guardaOtroPedido() {
        repositorio.save(nuevo("luis"));
        assertEquals(2, repositorio.count());
    }
}
