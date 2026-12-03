package es.curso.tienda.servicio;

import java.math.BigDecimal;

/** Dependencia externa: pasarela de pagos. */
public interface PasarelaPago {
    /** @throws PasarelaNoDisponibleException si el servicio externo no responde o falla. */
    ResultadoPago cobrar(Long pedidoId, BigDecimal importe);
}
