package es.curso.tienda.servicio;

public class PasarelaNoDisponibleException extends RuntimeException {
    public PasarelaNoDisponibleException(Throwable causa) {
        super("La pasarela de pagos no esta disponible", causa);
    }
}
