package es.curso.tienda.web;

import es.curso.tienda.servicio.Actor;
import es.curso.tienda.servicio.PedidoService;
import es.curso.tienda.servicio.SolicitudPedido;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService servicio;

    public PedidoController(PedidoService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    public ResponseEntity<PedidoDto> crear(Authentication auth, @Valid @RequestBody SolicitudPedido solicitud) {
        PedidoDto dto = PedidoDto.de(servicio.crear(actor(auth), solicitud));
        return ResponseEntity.created(URI.create("/api/pedidos/" + dto.id())).body(dto);
    }

    @GetMapping
    public List<PedidoDto> listar(Authentication auth) {
        return servicio.listar(actor(auth)).stream().map(PedidoDto::de).toList();
    }

    @GetMapping("/{id}")
    public PedidoDto obtener(Authentication auth, @PathVariable Long id) {
        return PedidoDto.de(servicio.obtener(actor(auth), id));
    }

    @PostMapping("/{id}/pagar")
    public PedidoDto pagar(Authentication auth, @PathVariable Long id) {
        return PedidoDto.de(servicio.pagar(actor(auth), id));
    }

    @PostMapping("/{id}/cancelar")
    public PedidoDto cancelar(Authentication auth, @PathVariable Long id) {
        return PedidoDto.de(servicio.cancelar(actor(auth), id));
    }

    @PostMapping("/{id}/enviar")
    public PedidoDto enviar(Authentication auth, @PathVariable Long id) {
        return PedidoDto.de(servicio.enviar(actor(auth), id));
    }

    @PostMapping("/{id}/entregar")
    public PedidoDto entregar(Authentication auth, @PathVariable Long id) {
        return PedidoDto.de(servicio.entregar(actor(auth), id));
    }

    private static Actor actor(Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return new Actor(auth.getName(), admin);
    }
}
