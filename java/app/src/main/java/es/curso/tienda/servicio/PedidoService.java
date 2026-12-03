package es.curso.tienda.servicio;

import es.curso.tienda.dominio.CalculadoraDescuento;
import es.curso.tienda.dominio.Pedido;
import es.curso.tienda.dominio.PedidoRepository;
import es.curso.tienda.dominio.TarifaEnvio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Reglas de servicio:
 * RN-04: si el pago es rechazado o la pasarela no esta disponible, el pedido sigue CREADO.
 * RN-05: un fallo al notificar NO deshace el pago.
 * RN-06: un usuario solo ve y opera sus propios pedidos; el administrador ve todos.
 */
@Service
public class PedidoService {

    private static final Logger LOG = LoggerFactory.getLogger(PedidoService.class);

    private final PedidoRepository repositorio;
    private final PasarelaPago pasarela;
    private final Notificador notificador;

    public PedidoService(PedidoRepository repositorio, PasarelaPago pasarela, Notificador notificador) {
        this.repositorio = repositorio;
        this.pasarela = pasarela;
        this.notificador = notificador;
    }

    @Transactional
    public Pedido crear(Actor actor, SolicitudPedido s) {
        BigDecimal subtotal = s.precioUnitario().multiply(BigDecimal.valueOf(s.unidades()));
        BigDecimal descuento = CalculadoraDescuento.importe(s.tipoCliente(), s.unidades(), subtotal);
        BigDecimal envio = TarifaEnvio.calcular(s.pesoKg(), s.zona(), s.express(), subtotal.subtract(descuento));
        return repositorio.save(new Pedido(actor.nombre(), s.producto(), s.unidades(),
                s.precioUnitario(), descuento, envio));
    }

    @Transactional(readOnly = true)
    public Pedido obtener(Actor actor, Long id) {
        Pedido pedido = repositorio.findById(id).orElseThrow(() -> new PedidoNoEncontradoException(id));
        if (!actor.admin() && !pedido.getCliente().equals(actor.nombre())) {
            throw new AccesoDenegadoException();
        }
        return pedido;
    }

    @Transactional(readOnly = true)
    public List<Pedido> listar(Actor actor) {
        return actor.admin() ? repositorio.findAll() : repositorio.findByCliente(actor.nombre());
    }

    @Transactional(noRollbackFor = {PagoRechazadoException.class})
    public Pedido pagar(Actor actor, Long id) {
        Pedido pedido = obtener(actor, id);
        ResultadoPago resultado = pasarela.cobrar(pedido.getId(), pedido.getTotal());
        if (resultado == ResultadoPago.RECHAZADO) {
            throw new PagoRechazadoException(id);
        }
        pedido.pagar();
        Pedido guardado = repositorio.save(pedido);
        try {
            notificador.pedidoPagado(guardado);
        } catch (RuntimeException e) {
            LOG.warn("No se pudo notificar el pago del pedido {}", id, e);
        }
        return guardado;
    }

    @Transactional
    public Pedido enviar(Actor actor, Long id) {
        Pedido pedido = obtener(actor, id);
        pedido.enviar();
        return repositorio.save(pedido);
    }

    @Transactional
    public Pedido entregar(Actor actor, Long id) {
        Pedido pedido = obtener(actor, id);
        pedido.entregar();
        return repositorio.save(pedido);
    }

    @Transactional
    public Pedido cancelar(Actor actor, Long id) {
        Pedido pedido = obtener(actor, id);
        pedido.cancelar();
        return repositorio.save(pedido);
    }
}
