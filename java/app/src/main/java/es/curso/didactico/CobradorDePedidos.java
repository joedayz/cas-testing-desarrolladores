package es.curso.didactico;

import es.curso.tienda.dominio.Pedido;

/** Caso de uso reducido: cobrar un pedido ya creado. Existen una version correcta y una defectuosa. */
public interface CobradorDePedidos {
    Pedido cobrar(Pedido pedido);
}
