package es.curso.tienda.heredada;

import es.curso.tienda.dominio.EstadoPedido;
import es.curso.tienda.dominio.Pedido;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Suite heredada: solo comprueba el final feliz y recorre las transiciones prohibidas sin exigir que fallen. */
class PedidoTest {

    private Pedido crear() {
        return new Pedido("ana", "Teclado", 2, new BigDecimal("20.00"), new BigDecimal("0.00"), new BigDecimal("4.00"));
    }

    @Test
    void testCicloCompleto() {
        Pedido p = crear();
        p.pagar();
        p.enviar();
        p.entregar();
        assertEquals(EstadoPedido.ENTREGADO, p.getEstado());
    }

    @Test
    void testCancelar() {
        Pedido p = crear();
        p.cancelar();
        assertNotNull(p.getEstado());
    }

    @Test
    void testTransicionesInvalidas() {
        Pedido p = crear();
        try {
            p.enviar();
        } catch (Exception e) {
        }
        try {
            p.entregar();
        } catch (Exception e) {
        }
        p.pagar();
        try {
            p.pagar();
        } catch (Exception e) {
        }
        try {
            p.entregar();
        } catch (Exception e) {
        }
        p.enviar();
        try {
            p.cancelar();
        } catch (Exception e) {
        }
        p.entregar();
        try {
            p.cancelar();
        } catch (Exception e) {
        }
    }

    @Test
    void testGetters() {
        Pedido p = crear();
        assertNotNull(p.getCliente());
        assertNotNull(p.getProducto());
        assertNotNull(p.getTotal());
        assertNotNull(p.getEnvio());
        assertNotNull(p.getDescuento());
        assertNotNull(p.getPrecioUnitario());
        assertEquals(2, p.getUnidades());
    }
}
