package es.curso.didactico;

import es.curso.tienda.dominio.Pedido;
import es.curso.tienda.servicio.Notificador;
import es.curso.tienda.servicio.PagoRechazadoException;
import es.curso.tienda.servicio.PasarelaPago;
import es.curso.tienda.servicio.ResultadoPago;

/**
 * Version con DOS defectos de logica de negocio, escrita para el ejercicio de sobre-simulacion:
 * 1) Marca el pedido como PAGADO antes de mirar si la pasarela lo rechazo (viola RN-04).
 * 2) Un fallo al notificar rompe la operacion (viola RN-05).
 */
public class CobradorDefectuoso implements CobradorDePedidos {

    private final PasarelaPago pasarela;
    private final Notificador notificador;

    public CobradorDefectuoso(PasarelaPago pasarela, Notificador notificador) {
        this.pasarela = pasarela;
        this.notificador = notificador;
    }

    @Override
    public Pedido cobrar(Pedido pedido) {
        ResultadoPago resultado = pasarela.cobrar(pedido.getId(), pedido.getTotal());
        pedido.pagar();
        if (resultado == ResultadoPago.RECHAZADO) {
            throw new PagoRechazadoException(pedido.getId());
        }
        notificador.pedidoPagado(pedido);
        return pedido;
    }
}
