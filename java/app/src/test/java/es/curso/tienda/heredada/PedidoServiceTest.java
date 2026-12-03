package es.curso.tienda.heredada;

import es.curso.tienda.dominio.Pedido;
import es.curso.tienda.dominio.PedidoRepository;
import es.curso.tienda.dominio.TipoCliente;
import es.curso.tienda.dominio.Zona;
import es.curso.tienda.servicio.Actor;
import es.curso.tienda.servicio.Notificador;
import es.curso.tienda.servicio.PasarelaPago;
import es.curso.tienda.servicio.PedidoService;
import es.curso.tienda.servicio.ResultadoPago;
import es.curso.tienda.servicio.SolicitudPedido;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Suite heredada: todo simulado y solo se verifican llamadas; nunca se mira el resultado ni el estado. */
class PedidoServiceTest {

    private final PedidoRepository repositorio = mock(PedidoRepository.class);
    private final PasarelaPago pasarela = mock(PasarelaPago.class);
    private final Notificador notificador = mock(Notificador.class);
    private final PedidoService servicio = new PedidoService(repositorio, pasarela, notificador);
    private final Actor ana = new Actor("ana", false);

    @Test
    void testCrear() throws Exception {
        when(repositorio.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));
        servicio.crear(ana, new SolicitudPedido("Teclado", 12, new BigDecimal("20.00"), 0.8, Zona.NACIONAL, false, TipoCliente.PREMIUM));
        servicio.crear(ana, new SolicitudPedido("Raton", 1, new BigDecimal("10.00"), 6, Zona.INTERNACIONAL, true, TipoCliente.ESTANDAR));
        Thread.sleep(100);
        verify(repositorio, Mockito.times(2)).save(any(Pedido.class));
    }

    @Test
    void testPagar() {
        Pedido p = new Pedido("ana", "Teclado", 2, new BigDecimal("20.00"), BigDecimal.ZERO, new BigDecimal("4.00"));
        when(repositorio.findById(1L)).thenReturn(Optional.of(p));
        when(repositorio.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));
        when(pasarela.cobrar(any(), any())).thenReturn(ResultadoPago.APROBADO);
        servicio.pagar(ana, 1L);
        verify(notificador).pedidoPagado(any());
    }

    @Test
    void testPagarRechazado() {
        Pedido p = new Pedido("ana", "Teclado", 2, new BigDecimal("20.00"), BigDecimal.ZERO, new BigDecimal("4.00"));
        when(repositorio.findById(1L)).thenReturn(Optional.of(p));
        when(pasarela.cobrar(any(), any())).thenReturn(ResultadoPago.RECHAZADO);
        try {
            servicio.pagar(ana, 1L);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        verify(pasarela).cobrar(any(), any());
    }

    @Test
    void testOtrosMetodos() {
        Pedido p = new Pedido("ana", "Teclado", 2, new BigDecimal("20.00"), BigDecimal.ZERO, new BigDecimal("4.00"));
        when(repositorio.findById(1L)).thenReturn(Optional.of(p));
        when(repositorio.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));
        servicio.obtener(ana, 1L);
        servicio.listar(ana);
        servicio.cancelar(ana, 1L);
    }
}
