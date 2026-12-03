package es.curso.tienda.dominio;

public class EstadoInvalidoException extends RuntimeException {
    public EstadoInvalidoException(EstadoPedido actual, String accion) {
        super("No se puede " + accion + " un pedido en estado " + actual);
    }
}
