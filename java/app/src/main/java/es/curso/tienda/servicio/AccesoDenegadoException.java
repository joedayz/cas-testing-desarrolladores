package es.curso.tienda.servicio;

public class AccesoDenegadoException extends RuntimeException {
    public AccesoDenegadoException() {
        super("No tiene permiso sobre este pedido");
    }
}
