package es.curso.didactico;

import es.curso.tienda.dominio.Pedido;
import es.curso.tienda.servicio.Notificador;
import es.curso.tienda.servicio.PagoRechazadoException;
import es.curso.tienda.servicio.PasarelaPago;
import es.curso.tienda.servicio.ResultadoPago;

/** Cumple RN-04 (rechazo: el pedido sigue CREADO) y RN-05 (un fallo al notificar no deshace el pago). */
public class CobradorCorrecto implements CobradorDePedidos {

    private final PasarelaPago pasarela;
    private final Notificador notificador;

    public CobradorCorrecto(PasarelaPago pasarela, Notificador notificador) {
        this.pasarela = pasarela;
        this.notificador = notificador;
    }

    @Override
    public Pedido cobrar(Pedido pedido) {
        ResultadoPago resultado = pasarela.cobrar(pedido.getId(), pedido.getTotal());
        if (resultado == ResultadoPago.RECHAZADO) {
            throw new PagoRechazadoException(pedido.getId());
        }
        pedido.pagar();
        try {
            notificador.pedidoPagado(pedido);
        } catch (RuntimeException e) {
            // RN-05: el pago ya esta hecho; se ignora el fallo de notificacion
        }
        return pedido;
    }
}
