package es.curso.tienda.servicio;

import es.curso.tienda.dominio.Pedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NotificadorLog implements Notificador {
    private static final Logger LOG = LoggerFactory.getLogger(NotificadorLog.class);

    @Override
    public void pedidoPagado(Pedido pedido) {
        LOG.info("Notificacion: pedido {} pagado por {}", pedido.getId(), pedido.getCliente());
    }
}
