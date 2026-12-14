package es.curso.ejercicios.m03.resueltos;

import es.curso.didactico.CobradorCorrecto;
import es.curso.didactico.CobradorDePedidos;
import es.curso.didactico.CobradorDefectuoso;
import es.curso.tienda.dominio.EstadoPedido;
import es.curso.tienda.dominio.Pedido;
import es.curso.tienda.servicio.Notificador;
import es.curso.tienda.servicio.PagoRechazadoException;
import es.curso.tienda.servicio.PasarelaPago;
import es.curso.tienda.servicio.ResultadoPago;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

/**
 * Solucion 03-D (avanzado): detectar la sobre-simulacion.
 * La "mala prueba" simula hasta la entidad y solo verifica llamadas: pasa con el codigo correcto
 * y TAMBIEN con el defectuoso. La "buena prueba" usa un Pedido real y comprueba resultados.
 */
class SobreSimulacionTest {

    private static final BiFunction<PasarelaPago, Notificador, CobradorDePedidos> CORRECTO = CobradorCorrecto::new;
    private static final BiFunction<PasarelaPago, Notificador, CobradorDePedidos> DEFECTUOSO = CobradorDefectuoso::new;

    /** ANTI-EJEMPLO: no hacer esto. */
    static void malaPrueba(BiFunction<PasarelaPago, Notificador, CobradorDePedidos> fabrica) {
        PasarelaPago pasarela = mock(PasarelaPago.class);
        Notificador notificador = mock(Notificador.class);
        Pedido pedido = mock(Pedido.class);                       // olor 1: simular la entidad
        when(pedido.getId()).thenReturn(1L);
        when(pedido.getTotal()).thenReturn(BigDecimal.TEN);
        when(pasarela.cobrar(1L, BigDecimal.TEN)).thenReturn(ResultadoPago.RECHAZADO);

        try {
            fabrica.apply(pasarela, notificador).cobrar(pedido);
        } catch (PagoRechazadoException e) {
            // olor 2: se traga la excepcion y no se comprueba nada del resultado
        }

        verify(pasarela).cobrar(1L, BigDecimal.TEN);              // olor 3: solo se verifica la interaccion
    }

    private static Pedido pedidoReal() {
        Pedido p = new Pedido("ana", "Teclado", 1, new BigDecimal("6.00"), BigDecimal.ZERO.setScale(2), new BigDecimal("4.00"));
        ReflectionTestUtils.setField(p, "id", 1L);
        return p;
    }

    /** Prueba basada en comportamiento observable de RN-04 y RN-05. */
    static void buenaPrueba(BiFunction<PasarelaPago, Notificador, CobradorDePedidos> fabrica) {
        // RN-04: un pago rechazado deja el pedido sin pagar
        PasarelaPago rechaza = mock(PasarelaPago.class);
        when(rechaza.cobrar(any(), any())).thenReturn(ResultadoPago.RECHAZADO);
        Pedido p1 = pedidoReal();
        assertThrows(PagoRechazadoException.class, () -> fabrica.apply(rechaza, mock(Notificador.class)).cobrar(p1));
        assertEquals(EstadoPedido.CREADO, p1.getEstado());

        // RN-05: si la notificacion falla, el pago sigue siendo valido
        PasarelaPago aprueba = mock(PasarelaPago.class);
        when(aprueba.cobrar(any(), any())).thenReturn(ResultadoPago.APROBADO);
        Notificador cae = mock(Notificador.class);
        doThrow(new RuntimeException("smtp")).when(cae).pedidoPagado(any());
        Pedido p2 = pedidoReal();
        assertDoesNotThrow(() -> fabrica.apply(aprueba, cae).cobrar(p2));
        assertEquals(EstadoPedido.PAGADO, p2.getEstado());
    }

    @Test
    void laMalaPruebaPasaConElCodigoCorrecto() {
        assertDoesNotThrow(() -> malaPrueba(CORRECTO));
    }

    @Test
    void laMalaPruebaTambienPasaConElCodigoDefectuoso_falsaConfianza() {
        assertDoesNotThrow(() -> malaPrueba(DEFECTUOSO));
    }

    @Test
    void laBuenaPruebaPasaConElCodigoCorrecto() {
        assertDoesNotThrow(() -> buenaPrueba(CORRECTO));
    }

    @Test
    void laBuenaPruebaDetectaElCodigoDefectuoso() {
        assertThrows(AssertionError.class, () -> buenaPrueba(DEFECTUOSO));
    }
}
