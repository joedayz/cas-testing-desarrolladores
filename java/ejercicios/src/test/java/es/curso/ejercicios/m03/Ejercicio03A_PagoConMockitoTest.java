package es.curso.ejercicios.m03;

import es.curso.tienda.dominio.Pedido;
import es.curso.tienda.dominio.PedidoRepository;
import es.curso.tienda.servicio.Actor;
import es.curso.tienda.servicio.Notificador;
import es.curso.tienda.servicio.PasarelaPago;
import es.curso.tienda.servicio.PedidoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

/**
 * EJERCICIO 03-A (basico) - Aislar PedidoService con Mockito.
 *
 * PedidoService depende de tres colaboradores: PedidoRepository, PasarelaPago y Notificador.
 * Lee el metodo pagar(...) y las reglas RN-04, RN-05 y RN-06 en su Javadoc.
 *
 *  1. Pago aprobado: el pedido queda PAGADO y el notificador se llama UNA vez con ese pedido.
 *     (stub: when(...).thenReturn(...), verificacion: verify(...))
 *  2. Pago rechazado (RN-04): se lanza PagoRechazadoException, el pedido sigue CREADO,
 *     no se guarda (verify never) y no se notifica (verifyNoInteractions).
 *
 * Pregunta: ?por que comprobar tambien que NO se llamo a algo?
 */
@Disabled("Ejercicio 03-A: quita esta anotacion cuando empieces")
@ExtendWith(MockitoExtension.class)
class Ejercicio03A_PagoConMockitoTest {

    @Mock PedidoRepository repositorio;
    @Mock PasarelaPago pasarela;
    @Mock Notificador notificador;

    PedidoService servicio;
    final Actor ana = new Actor("ana", false);

    @BeforeEach
    void preparar() {
        servicio = new PedidoService(repositorio, pasarela, notificador);
    }

    /** Pedido de ana con id 1 y total 44,00 (2 x 20,00 + 4,00 de envio). */
    private Pedido pedidoDeAna() {
        Pedido p = new Pedido("ana", "Teclado", 2, new BigDecimal("20.00"),
                new BigDecimal("0.00"), new BigDecimal("4.00"));
        ReflectionTestUtils.setField(p, "id", 1L);
        return p;
    }

    @Test
    void pagoAprobado() {
        // TODO: stub de repositorio.findById, repositorio.save y pasarela.cobrar(1L, 44.00)
        // TODO: act: servicio.pagar(ana, 1L)
        // TODO: assert del estado + verify(notificador).pedidoPagado(...)
    }

    @Test
    void pagoRechazado() {
        // TODO
    }
}
