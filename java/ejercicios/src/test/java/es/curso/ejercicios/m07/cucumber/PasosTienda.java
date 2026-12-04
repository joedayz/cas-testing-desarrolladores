package es.curso.ejercicios.m07.cucumber;

import es.curso.ejercicios.m05.TiendaApi;
import es.curso.tienda.dominio.EstadoPedido;
import io.cucumber.java.ParameterType;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.restassured.response.Response;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Pasos en español. Cada paso es una frase del negocio que delega en el cliente TiendaApi del modulo 05:
 * los escenarios hablan el lenguaje del negocio y los detalles de HTTP viven aqui.
 * Cucumber crea un objeto nuevo por escenario, asi que los campos no se comparten entre escenarios.
 */
public class PasosTienda {
    @LocalServerPort int puerto;

    private TiendaApi api;
    private long idPedido;
    private String propietario;
    private Response ultimaRespuesta;

    private TiendaApi api() {
        if (api == null) {
            api = new TiendaApi(puerto);
        }
        return api;
    }

    /** Importes con coma decimal, como se escriben en los escenarios: 20,00 */
    @ParameterType("\\d+,\\d{2}")
    public BigDecimal importe(String texto) {
        return new BigDecimal(texto.replace(',', '.'));
    }

    // ---------- Dado ----------

    @Dado("que existe un pedido de ana en estado {word}")
    public void existeUnPedidoDeAnaEnEstado(String estado) {
        propietario = "ana";
        idPedido = api().pedidoEnEstado(EstadoPedido.valueOf(estado));
    }

    // ---------- Cuando ----------

    @Cuando("{string} crea un pedido de {int} unidades a {importe} para un cliente {word}")
    public void creaUnPedido(String usuario, int unidades, BigDecimal precio, String tipoCliente) {
        Map<String, Object> cuerpo = TiendaApi.pedidoValido();
        cuerpo.put("unidades", unidades);
        cuerpo.put("precioUnitario", precio);
        cuerpo.put("tipoCliente", tipoCliente);
        propietario = usuario;
        ultimaRespuesta = api().crear(usuario, cuerpo);
        idPedido = ultimaRespuesta.then().statusCode(201).extract().jsonPath().getLong("id");
    }

    @Cuando("{string} crea un pedido con los datos habituales")
    public void creaUnPedidoHabitual(String usuario) {
        propietario = usuario;
        idPedido = api().crearPedido(usuario);
    }

    /** Acciones del ciclo de vida: pagar, enviar, entregar, cancelar. */
    @Cuando("{string} intenta {word} el pedido")
    public void intentaUnaAccion(String usuario, String accion) {
        ultimaRespuesta = api().accion(usuario, idPedido, accion);
    }

    @Cuando("{string} consulta el pedido")
    public void consultaElPedido(String usuario) {
        ultimaRespuesta = api().obtener(usuario, idPedido);
    }

    // ---------- Entonces ----------

    @Entonces("la respuesta es {int}")
    public void laRespuestaEs(int codigo) {
        assertNotNull(ultimaRespuesta, "No se ha realizado ninguna operacion");
        assertEquals(codigo, ultimaRespuesta.statusCode());
    }

    @Entonces("el pedido está en estado {word}")
    public void elPedidoEstaEnEstado(String estado) {
        assertEquals(estado, pedidoActual().getString("estado"));
    }

    @Entonces("el descuento es {importe}")
    public void elDescuentoEs(BigDecimal esperado) {
        comparar(esperado, pedidoActual().getObject("descuento", BigDecimal.class));
    }

    // PARTE B: implementa estos dos pasos (mira como lo hace "el descuento es") y comprueba el escenario del pedido habitual.

    @Entonces("el envío es {importe}")
    public void elEnvioEs(BigDecimal esperado) {
        throw new io.cucumber.java.PendingException("TODO: comprobar el campo 'envio' del pedido");
    }

    @Entonces("el total es {importe}")
    public void elTotalEs(BigDecimal esperado) {
        throw new io.cucumber.java.PendingException("TODO: comprobar el campo 'total' del pedido");
    }

    // ---------- Auxiliares ----------

    private io.restassured.path.json.JsonPath pedidoActual() {
        return api().obtener(propietario, idPedido).then().statusCode(200).extract().jsonPath();
    }

    /** compareTo: 24 y 24,00 son el mismo importe (ver modulo 02, aserciones con BigDecimal). */
    private static void comparar(BigDecimal esperado, BigDecimal real) {
        assertEquals(0, esperado.compareTo(real), "esperado " + esperado + " pero fue " + real);
    }
}
