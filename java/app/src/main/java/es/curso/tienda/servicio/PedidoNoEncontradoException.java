package es.curso.tienda.servicio;

public class PedidoNoEncontradoException extends RuntimeException {
    public PedidoNoEncontradoException(Long id) {
        super("Pedido " + id + " no encontrado");
    }
}
