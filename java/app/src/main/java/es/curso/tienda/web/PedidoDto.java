package es.curso.tienda.web;

import es.curso.tienda.dominio.EstadoPedido;
import es.curso.tienda.dominio.Pedido;

import java.math.BigDecimal;

public record PedidoDto(Long id, String cliente, String producto, int unidades,
                        BigDecimal precioUnitario, BigDecimal descuento, BigDecimal envio,
                        BigDecimal total, EstadoPedido estado) {

    public static PedidoDto de(Pedido p) {
        return new PedidoDto(p.getId(), p.getCliente(), p.getProducto(), p.getUnidades(),
                p.getPrecioUnitario(), p.getDescuento(), p.getEnvio(), p.getTotal(), p.getEstado());
    }
}
