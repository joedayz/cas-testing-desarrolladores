package es.curso.tienda.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Regla de negocio RN-03 (ciclo de vida del pedido):
 * <pre>
 * CREADO  -> PAGADO | CANCELADO
 * PAGADO  -> ENVIADO | CANCELADO
 * ENVIADO -> ENTREGADO
 * ENTREGADO y CANCELADO son estados finales.
 * </pre>
 */
@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cliente;
    private String producto;
    private int unidades;
    private BigDecimal precioUnitario;
    private BigDecimal descuento;
    private BigDecimal envio;
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    private EstadoPedido estado = EstadoPedido.CREADO;

    protected Pedido() {
    }

    public Pedido(String cliente, String producto, int unidades, BigDecimal precioUnitario,
                  BigDecimal descuento, BigDecimal envio) {
        this.cliente = cliente;
        this.producto = producto;
        this.unidades = unidades;
        this.precioUnitario = precioUnitario;
        this.descuento = descuento;
        this.envio = envio;
        this.total = precioUnitario.multiply(BigDecimal.valueOf(unidades))
                .subtract(descuento).add(envio);
    }

    public void pagar() {
        exigir(estado == EstadoPedido.CREADO, "pagar");
        estado = EstadoPedido.PAGADO;
    }

    public void enviar() {
        exigir(estado == EstadoPedido.PAGADO, "enviar");
        estado = EstadoPedido.ENVIADO;
    }

    public void entregar() {
        exigir(estado == EstadoPedido.ENVIADO, "entregar");
        estado = EstadoPedido.ENTREGADO;
    }

    public void cancelar() {
        exigir(estado == EstadoPedido.CREADO || estado == EstadoPedido.PAGADO, "cancelar");
        estado = EstadoPedido.CANCELADO;
    }

    private void exigir(boolean permitido, String accion) {
        if (!permitido) {
            throw new EstadoInvalidoException(estado, accion);
        }
    }

    public Long getId() { return id; }
    public String getCliente() { return cliente; }
    public String getProducto() { return producto; }
    public int getUnidades() { return unidades; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public BigDecimal getDescuento() { return descuento; }
    public BigDecimal getEnvio() { return envio; }
    public BigDecimal getTotal() { return total; }
    public EstadoPedido getEstado() { return estado; }
}
