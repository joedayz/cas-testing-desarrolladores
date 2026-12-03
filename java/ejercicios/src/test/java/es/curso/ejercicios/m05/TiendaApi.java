package es.curso.ejercicios.m05;

import es.curso.tienda.dominio.EstadoPedido;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.JsonConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.path.json.config.JsonPathConfig;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cliente reutilizable de la API de la tienda. Concentra puerto, formato JSON, autenticacion y las operaciones
 * habituales para que las pruebas lean como escenarios y no repitan detalles de HTTP (ayuda a la regresion reutilizable).
 */
public class TiendaApi {

    private static final Map<String, String> CLAVES = Map.of("ana", "ana123", "luis", "luis123", "admin", "admin123");

    private final RequestSpecification base;

    public TiendaApi(int puerto) {
        // BigDecimal en lugar de float: los importes se comparan exactamente
        RestAssuredConfig config = RestAssuredConfig.config().jsonConfig(
                JsonConfig.jsonConfig().numberReturnType(JsonPathConfig.NumberReturnType.BIG_DECIMAL));
        this.base = new RequestSpecBuilder()
                .setPort(puerto)
                .setConfig(config)
                .setContentType(ContentType.JSON)
                .build();
    }

    /** Cuerpo de un pedido valido: 2 x 20,00, 1 kg, nacional, cliente estandar -> total 44,00. */
    public static Map<String, Object> pedidoValido() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("producto", "Teclado");
        m.put("unidades", 2);
        m.put("precioUnitario", 20.00);
        m.put("pesoKg", 1.0);
        m.put("zona", "NACIONAL");
        m.put("express", false);
        m.put("tipoCliente", "ESTANDAR");
        return m;
    }

    public RequestSpecification anonimo() {
        return RestAssured.given().spec(base);
    }

    public RequestSpecification como(String usuario) {
        return RestAssured.given().spec(base).auth().preemptive().basic(usuario, CLAVES.get(usuario));
    }

    public RequestSpecification como(String usuario, String clave) {
        return RestAssured.given().spec(base).auth().preemptive().basic(usuario, clave);
    }

    public Response crear(String usuario, Map<String, Object> cuerpo) {
        return como(usuario).body(cuerpo).post("/api/pedidos");
    }

    /** Crea un pedido valido y devuelve su id (comprobando que el servidor responde 201). */
    public long crearPedido(String usuario) {
        return crear(usuario, pedidoValido()).then().statusCode(201).extract().jsonPath().getLong("id");
    }

    public Response obtener(String usuario, long id) {
        return como(usuario).get("/api/pedidos/{id}", id);
    }

    public Response accion(String usuario, long id, String accion) {
        return como(usuario).post("/api/pedidos/{id}/" + accion, id);
    }

    /** Lleva un pedido nuevo de ana al estado indicado usando solo la API (quien puede, en cada paso). */
    public long pedidoEnEstado(EstadoPedido estado) {
        long id = crearPedido("ana");
        switch (estado) {
            case CREADO -> { }
            case PAGADO -> accion("ana", id, "pagar").then().statusCode(200);
            case ENVIADO -> {
                accion("ana", id, "pagar").then().statusCode(200);
                accion("admin", id, "enviar").then().statusCode(200);
            }
            case ENTREGADO -> {
                accion("ana", id, "pagar").then().statusCode(200);
                accion("admin", id, "enviar").then().statusCode(200);
                accion("admin", id, "entregar").then().statusCode(200);
            }
            case CANCELADO -> accion("ana", id, "cancelar").then().statusCode(200);
        }
        return id;
    }
}
