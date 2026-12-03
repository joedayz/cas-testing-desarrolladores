package es.curso.tienda.servicio;

public class PagoRechazadoException extends RuntimeException {
    public PagoRechazadoException(Long pedidoId) {
        super("El pago del pedido " + pedidoId + " fue rechazado");
    }
}
