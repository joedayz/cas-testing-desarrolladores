package es.curso.tienda.servicio;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Cliente HTTP de la pasarela real.
 * Contrato: POST {url}/cobros  {"pedidoId":1,"importe":10.50}  ->  200 {"estado":"APROBADO"|"RECHAZADO"}
 * Cualquier fallo de red, timeout o 5xx se traduce en PasarelaNoDisponibleException.
 */
@Component
@ConditionalOnProperty(name = "tienda.pasarela.modo", havingValue = "http")
public class PasarelaHttp implements PasarelaPago {

    private final RestClient cliente;

    public PasarelaHttp(@Value("${tienda.pasarela.url}") String url,
                        @Value("${tienda.pasarela.timeout-ms:1000}") int timeoutMs) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(timeoutMs);
        fabrica.setReadTimeout(timeoutMs);
        this.cliente = RestClient.builder().baseUrl(url).requestFactory(fabrica).build();
    }

    @Override
    @SuppressWarnings("unchecked")
    public ResultadoPago cobrar(Long pedidoId, BigDecimal importe) {
        try {
            Map<String, Object> respuesta = cliente.post()
                    .uri("/cobros")
                    .body(Map.of("pedidoId", pedidoId, "importe", importe))
                    .retrieve()
                    .body(Map.class);
            return ResultadoPago.valueOf(String.valueOf(respuesta.get("estado")));
        } catch (RestClientException | IllegalArgumentException | NullPointerException e) {
            throw new PasarelaNoDisponibleException(e);
        }
    }
}
