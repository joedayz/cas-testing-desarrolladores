package es.curso.ejercicios.m04;

import es.curso.tienda.TiendaApplication;
import es.curso.tienda.dominio.Pedido;
import es.curso.tienda.dominio.PedidoRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ContextConfiguration;

import java.math.BigDecimal;

/**
 * EJERCICIO 04-A (basico) - Probar la persistencia con una base de datos REAL embebida (H2).
 *
 * Aqui no hay mocks: se ejecuta SQL de verdad. @DataJpaTest arranca solo la capa JPA y revierte
 * la transaccion al terminar cada prueba, asi que cada prueba empieza con la base vacia.
 *
 *  1. guardaYRecuperaTodosLosCampos: guarda un pedido, llama a em.flush() y em.clear() (para que la lectura
 *     vaya a la base de datos y no a la cache de JPA) y comprueba TODOS los campos, incluidos importes.
 *     Pista: compara BigDecimal con compareTo.
 *  2. findByClienteDevuelveSoloLosDeEseCliente: 2 pedidos de ana y 1 de luis.
 *  3. findByEstadoFiltraPorEstado: un pedido PAGADO y otro CREADO.
 *  4. elCambioDeEstadoSePersiste: pagar, guardar, limpiar la cache y releer.
 *
 * Pregunta: por que sin em.clear() una prueba de lectura puede pasar aunque la base de datos este mal?
 */
@Disabled("Ejercicio 04-A: quita esta anotacion cuando empieces")
@DataJpaTest
@ContextConfiguration(classes = TiendaApplication.class)
class Ejercicio04A_PersistenciaTest {

    @Autowired PedidoRepository repositorio;
    @Autowired TestEntityManager em;

    private Pedido nuevo(String cliente, String producto) {
        return new Pedido(cliente, producto, 3, new BigDecimal("19.99"),
                new BigDecimal("2.50"), new BigDecimal("4.00"));
    }

    @Test
    void guardaYRecuperaTodosLosCampos() {
        // TODO
    }

    @Test
    void findByClienteDevuelveSoloLosDeEseCliente() {
        // TODO
    }

    @Test
    void findByEstadoFiltraPorEstado() {
        // TODO
    }

    @Test
    void elCambioDeEstadoSePersiste() {
        // TODO
    }
}
