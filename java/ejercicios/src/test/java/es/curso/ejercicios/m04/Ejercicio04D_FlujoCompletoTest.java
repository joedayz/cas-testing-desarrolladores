package es.curso.ejercicios.m04;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import es.curso.tienda.TiendaApplication;
import es.curso.tienda.dominio.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

/**
 * EJERCICIO 04-D (avanzado) - Flujo completo: aplicacion arrancada + base de datos + pasarela simulada.
 *
 * La aplicacion corre en un puerto aleatorio con seguridad real y H2. La pasarela (WireMock) sustituye al
 * servicio externo. Compruebas la COHERENCIA entre lo que dice la API y lo que queda en la base de datos.
 *
 * Preparacion ya hecha: propiedades dinamicas que apuntan la aplicacion a WireMock (modo http, timeout 500 ms).
 * Usuarios: ana/ana123, luis/luis123, admin/admin123.  Cuerpo de crear pedido: ver el esquema SolicitudPedido.
 *
 * Escribe, con TestRestTemplate (http.withBasicAuth(...)), estas pruebas:
 *   1. Pago aprobado: 200, JSON estado=PAGADO y en la base de datos el pedido esta PAGADO.
 *   2. Pago rechazado (RN-04): 402, codigo PAGO_RECHAZADO y en la base de datos sigue CREADO.
 *   3. Pasarela devuelve 503: 503, codigo PASARELA_NO_DISPONIBLE y sigue CREADO.
 *   4. Pasarela lenta (2 s con timeout 500 ms): 503 y sigue CREADO. Cuanto tarda la prueba?
 *   5. Sin credenciales: 401. Luis consulta el pedido de ana: 403.
 *   6. Cada prueba empieza con la base de datos vacia (assert repositorio.count() == 0 al inicio).
 *
 * Preparacion y limpieza: @BeforeEach con repositorio.deleteAll() y pasarelaExterna.resetAll().
 * Reflexion: por que no se usa @Transactional para revertir aqui? (pista: el servidor corre en otro hilo)
 */
@Disabled("Ejercicio 04-D: quita esta anotacion cuando empieces")
@SpringBootTest(classes = TiendaApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class Ejercicio04D_FlujoCompletoTest {

    @RegisterExtension
    static WireMockExtension pasarelaExterna = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort()).build();

    @DynamicPropertySource
    static void propiedades(DynamicPropertyRegistry registro) {
        registro.add("tienda.pasarela.modo", () -> "http");
        registro.add("tienda.pasarela.url", pasarelaExterna::baseUrl);
        registro.add("tienda.pasarela.timeout-ms", () -> "500");
    }

    @Autowired TestRestTemplate http;
    @Autowired PedidoRepository repositorio;

    @BeforeEach
    void limpiar() {
        // TODO: dejar base de datos y WireMock en estado inicial
    }

    @Test
    void pagoAprobado() {
        // TODO
    }

    @Test
    void pagoRechazado() {
        // TODO
    }
}
