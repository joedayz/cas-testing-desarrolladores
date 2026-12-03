package es.curso.ejercicios.m03;

import es.curso.didactico.RepositorioPedidosEnMemoria;
import es.curso.tienda.dominio.Pedido;
import es.curso.tienda.dominio.PedidoRepository;
import es.curso.tienda.servicio.Notificador;
import es.curso.tienda.servicio.PasarelaPago;
import es.curso.tienda.servicio.ResultadoPago;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * EJERCICIO 03-C (intermedio) - Fakes en lugar de mocks.
 *
 * Un FAKE es una implementacion simple pero funcional. Aqui tienes un repositorio en memoria ya hecho
 * (RepositorioPedidosEnMemoria.crear()). Tu tarea:
 *  1. Completa PasarelaFalsa (respuesta configurable + lista de importes cobrados).
 *  2. Completa NotificadorEspia (registra pedidos notificados y puede fallar a demanda).
 *  3. Escribe 5 pruebas de FLUJO con PedidoService:
 *       a) ciclo completo crear -> pagar -> enviar (admin) -> entregar (admin)
 *       b) pago rechazado: el pedido sigue CREADO y no hay notificaciones
 *       c) fallo al notificar: el pago se mantiene
 *       d) un usuario ve solo sus pedidos y el admin ve todos (RN-06)
 *       e) no se puede enviar un pedido sin pagar
 *  4. Compara con el ejercicio 03-A/03-B: ?que prueba sobrevive mejor a un refactor del servicio?
 *     ?cuando eliges mock y cuando fake?
 */
@Disabled("Ejercicio 03-C: quita esta anotacion cuando empieces")
class Ejercicio03C_FakesTest {

    static class PasarelaFalsa implements PasarelaPago {
        ResultadoPago respuesta = ResultadoPago.APROBADO;
        final List<BigDecimal> cobros = new ArrayList<>();

        @Override
        public ResultadoPago cobrar(Long pedidoId, BigDecimal importe) {
            // TODO: registra el importe y devuelve la respuesta configurada
            return respuesta;
        }
    }

    static class NotificadorEspia implements Notificador {
        boolean falla;
        final List<Long> notificados = new ArrayList<>();

        @Override
        public void pedidoPagado(Pedido pedido) {
            // TODO: si falla lanza una excepcion; si no, registra el id
        }
    }

    PedidoRepository repositorio = RepositorioPedidosEnMemoria.crear();

    @Test
    void cicloDeVidaCompleto() {
        // TODO
    }
}
