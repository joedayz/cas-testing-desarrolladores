package es.curso.tienda.servicio;

import es.curso.tienda.dominio.Pedido;

/** Dependencia externa: envio de notificaciones (correo, SMS...). */
public interface Notificador {
    void pedidoPagado(Pedido pedido);
}
