package es.curso.ejercicios.m03.resueltos;

import es.curso.didactico.RepositorioPedidosEnMemoria;
import es.curso.tienda.dominio.EstadoInvalidoException;
import es.curso.tienda.dominio.EstadoPedido;
import es.curso.tienda.dominio.Pedido;
import es.curso.tienda.dominio.PedidoRepository;
import es.curso.tienda.dominio.TipoCliente;
import es.curso.tienda.dominio.Zona;
import es.curso.tienda.servicio.AccesoDenegadoException;
import es.curso.tienda.servicio.Actor;
import es.curso.tienda.servicio.Notificador;
import es.curso.tienda.servicio.PagoRechazadoException;
import es.curso.tienda.servicio.PasarelaPago;
import es.curso.tienda.servicio.PedidoService;
import es.curso.tienda.servicio.ResultadoPago;
import es.curso.tienda.servicio.SolicitudPedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Solucion 03-C (intermedio): fakes escritos a mano en lugar de mocks. Se prueba el flujo, no las llamadas. */
class PedidoServiceFakesTest {

    /** Fake de la pasarela: respuesta configurable y registro de importes cobrados. */
    static class PasarelaFalsa implements PasarelaPago {
        ResultadoPago respuesta = ResultadoPago.APROBADO;
        final List<BigDecimal> cobros = new ArrayList<>();

        @Override
        public ResultadoPago cobrar(Long pedidoId, BigDecimal importe) {
            cobros.add(importe);
            return respuesta;
        }
    }

    /** Espia del notificador: registra pedidos notificados y puede fallar a demanda. */
    static class NotificadorEspia implements Notificador {
        boolean falla;
        final List<Long> notificados = new ArrayList<>();

        @Override
        public void pedidoPagado(Pedido pedido) {
            if (falla) {
                throw new IllegalStateException("smtp caido");
            }
            notificados.add(pedido.getId());
        }
    }

    PedidoRepository repositorio;
    PasarelaFalsa pasarela;
    NotificadorEspia notificador;
    PedidoService servicio;

    final Actor ana = new Actor("ana", false);
    final Actor luis = new Actor("luis", false);
    final Actor admin = new Actor("admin", true);

    @BeforeEach
    void preparar() {
        repositorio = RepositorioPedidosEnMemoria.crear();
        pasarela = new PasarelaFalsa();
        notificador = new NotificadorEspia();
        servicio = new PedidoService(repositorio, pasarela, notificador);
    }

    private Pedido crearPedido(Actor quien) {
        return servicio.crear(quien, new SolicitudPedido("Teclado", 2, new BigDecimal("20.00"),
                1.0, Zona.NACIONAL, false, TipoCliente.ESTANDAR));
    }

    @Test
    void cicloDeVidaCompleto() {
        Pedido p = crearPedido(ana);
        assertEquals(EstadoPedido.CREADO, p.getEstado());

        servicio.pagar(ana, p.getId());
        servicio.enviar(admin, p.getId());
        Pedido entregado = servicio.entregar(admin, p.getId());

        assertEquals(EstadoPedido.ENTREGADO, entregado.getEstado());
        assertEquals(List.of(new BigDecimal("44.00")), pasarela.cobros);
        assertEquals(List.of(p.getId()), notificador.notificados);
    }

    @Test
    void pagoRechazadoDejaElPedidoCreadoYSinNotificar() {
        Pedido p = crearPedido(ana);
        pasarela.respuesta = ResultadoPago.RECHAZADO;

        assertThrows(PagoRechazadoException.class, () -> servicio.pagar(ana, p.getId()));

        assertEquals(EstadoPedido.CREADO, servicio.obtener(ana, p.getId()).getEstado());
        assertTrue(notificador.notificados.isEmpty());
    }

    @Test
    void falloAlNotificarNoDeshaceElPago() {
        Pedido p = crearPedido(ana);
        notificador.falla = true;

        servicio.pagar(ana, p.getId());

        assertEquals(EstadoPedido.PAGADO, servicio.obtener(ana, p.getId()).getEstado());
    }

    @Test
    void cadaUsuarioVeSoloSusPedidosYElAdminTodos() {
        crearPedido(ana);
        crearPedido(ana);
        crearPedido(luis);

        assertEquals(2, servicio.listar(ana).size());
        assertEquals(1, servicio.listar(luis).size());
        assertEquals(3, servicio.listar(admin).size());
    }

    @Test
    void unUsuarioNoPuedeCancelarElPedidoDeOtro() {
        Pedido p = crearPedido(ana);

        assertThrows(AccesoDenegadoException.class, () -> servicio.cancelar(luis, p.getId()));
        assertEquals(EstadoPedido.CREADO, servicio.obtener(ana, p.getId()).getEstado());
    }

    @Test
    void noSePuedeEnviarUnPedidoSinPagar() {
        Pedido p = crearPedido(ana);

        assertThrows(EstadoInvalidoException.class, () -> servicio.enviar(admin, p.getId()));
    }
}
