package es.curso.ejercicios.m03.resueltos;


import es.curso.tienda.dominio.EstadoPedido;
import es.curso.tienda.dominio.Pedido;
import es.curso.tienda.dominio.PedidoRepository;
import es.curso.tienda.dominio.TipoCliente;
import es.curso.tienda.dominio.Zona;
import es.curso.tienda.servicio.AccesoDenegadoException;
import es.curso.tienda.servicio.Actor;
import es.curso.tienda.servicio.Notificador;
import es.curso.tienda.servicio.PagoRechazadoException;
import es.curso.tienda.servicio.PasarelaNoDisponibleException;
import es.curso.tienda.servicio.PasarelaPago;
import es.curso.tienda.servicio.PedidoNoEncontradoException;
import es.curso.tienda.servicio.PedidoService;
import es.curso.tienda.servicio.ResultadoPago;
import es.curso.tienda.servicio.SolicitudPedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.AdditionalAnswers.returnsFirstArg;

/** Soluciones 03-A y 03-B: PedidoService con sus tres dependencias simuladas con Mockito. */
@ExtendWith(MockitoExtension.class)
class PedidoServiceMockitoTest {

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

    // ---------------- 03-A (basico) ----------------

    @Test
    @DisplayName("Pago aprobado: el pedido queda PAGADO y se notifica una vez")
    void pagoAprobado() {
        Pedido pedido = pedidoDeAna();
        when(repositorio.findById(1L)).thenReturn(Optional.of(pedido));
        when(repositorio.save(any(Pedido.class))).then(returnsFirstArg());
        when(pasarela.cobrar(1L, new BigDecimal("44.00"))).thenReturn(ResultadoPago.APROBADO);

        Pedido resultado = servicio.pagar(ana, 1L);

        assertEquals(EstadoPedido.PAGADO, resultado.getEstado());
        verify(notificador).pedidoPagado(pedido);
    }

    @Test
    @DisplayName("RN-04 pago rechazado: error, pedido sigue CREADO, no se guarda ni se notifica")
    void pagoRechazado() {
        Pedido pedido = pedidoDeAna();
        when(repositorio.findById(1L)).thenReturn(Optional.of(pedido));
        when(pasarela.cobrar(eq(1L), any())).thenReturn(ResultadoPago.RECHAZADO);

        assertThrows(PagoRechazadoException.class, () -> servicio.pagar(ana, 1L));

        assertEquals(EstadoPedido.CREADO, pedido.getEstado());
        verify(repositorio, never()).save(any());
        verifyNoInteractions(notificador);
    }

    // ---------------- 03-B (intermedio) ----------------

    @Test
    @DisplayName("RN-04 pasarela caida: error de disponibilidad y el pedido sigue CREADO")
    void pasarelaNoDisponible() {
        Pedido pedido = pedidoDeAna();
        when(repositorio.findById(1L)).thenReturn(Optional.of(pedido));
        when(pasarela.cobrar(eq(1L), any())).thenThrow(new PasarelaNoDisponibleException(new RuntimeException("timeout")));

        assertThrows(PasarelaNoDisponibleException.class, () -> servicio.pagar(ana, 1L));

        assertEquals(EstadoPedido.CREADO, pedido.getEstado());
        verifyNoInteractions(notificador);
    }

    @Test
    @DisplayName("RN-05 si falla la notificacion el pago se mantiene")
    void falloAlNotificarNoDeshaceElPago() {
        Pedido pedido = pedidoDeAna();
        when(repositorio.findById(1L)).thenReturn(Optional.of(pedido));
        when(repositorio.save(any(Pedido.class))).then(returnsFirstArg());
        when(pasarela.cobrar(eq(1L), any())).thenReturn(ResultadoPago.APROBADO);
        doThrow(new RuntimeException("smtp caido")).when(notificador).pedidoPagado(any());

        Pedido resultado = servicio.pagar(ana, 1L);

        assertEquals(EstadoPedido.PAGADO, resultado.getEstado());
    }

    @Test
    @DisplayName("RN-06 otro usuario no puede pagar: no se llama a la pasarela")
    void otroUsuarioNoPuedePagar() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(pedidoDeAna()));

        assertThrows(AccesoDenegadoException.class, () -> servicio.pagar(new Actor("luis", false), 1L));

        verifyNoInteractions(pasarela, notificador);
    }

    @Test
    @DisplayName("Pedido inexistente: 404 y no se cobra nada")
    void pedidoInexistente() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PedidoNoEncontradoException.class, () -> servicio.pagar(ana, 99L));

        verifyNoInteractions(pasarela, notificador);
    }

    @Test
    @DisplayName("A la pasarela se le cobra exactamente el total del pedido (ArgumentCaptor)")
    void seCobraElTotalExacto() {
        Pedido pedido = pedidoDeAna();
        when(repositorio.findById(1L)).thenReturn(Optional.of(pedido));
        when(repositorio.save(any(Pedido.class))).then(returnsFirstArg());
        when(pasarela.cobrar(eq(1L), any())).thenReturn(ResultadoPago.APROBADO);

        servicio.pagar(ana, 1L);

        ArgumentCaptor<BigDecimal> importe = ArgumentCaptor.forClass(BigDecimal.class);
        verify(pasarela).cobrar(eq(1L), importe.capture());
        assertEquals(new BigDecimal("44.00"), importe.getValue());
    }

    @Test
    @DisplayName("Crear: se guarda un pedido con descuento y envio calculados por las reglas")
    void crearAplicaReglas() {
        when(repositorio.save(any(Pedido.class))).then(returnsFirstArg());
        SolicitudPedido solicitud = new SolicitudPedido("Teclado", 12, new BigDecimal("20.00"),
                0.8, Zona.NACIONAL, false, TipoCliente.PREMIUM);

        servicio.crear(ana, solicitud);

        ArgumentCaptor<Pedido> guardado = ArgumentCaptor.forClass(Pedido.class);
        verify(repositorio).save(guardado.capture());
        Pedido p = guardado.getValue();
        assertEquals("ana", p.getCliente());
        assertEquals(new BigDecimal("24.00"), p.getDescuento());   // 10 % de 240,00
        assertEquals(0, BigDecimal.ZERO.compareTo(p.getEnvio()));   // gratis: 216,00 >= 100,00
        assertEquals(new BigDecimal("216.00"), p.getTotal());
    }
}
