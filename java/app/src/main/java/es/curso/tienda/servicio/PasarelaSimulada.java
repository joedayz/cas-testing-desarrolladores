package es.curso.tienda.servicio;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Pasarela local para desarrollo y demos: rechaza importes superiores a 1000. */
@Component
@ConditionalOnProperty(name = "tienda.pasarela.modo", havingValue = "simulada", matchIfMissing = true)
public class PasarelaSimulada implements PasarelaPago {
    @Override
    public ResultadoPago cobrar(Long pedidoId, BigDecimal importe) {
        return importe.compareTo(new BigDecimal("1000")) > 0
                ? ResultadoPago.RECHAZADO
                : ResultadoPago.APROBADO;
    }
}
