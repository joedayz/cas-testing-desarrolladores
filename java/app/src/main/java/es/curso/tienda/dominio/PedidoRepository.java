package es.curso.tienda.dominio;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByCliente(String cliente);

    List<Pedido> findByEstado(EstadoPedido estado);
}
