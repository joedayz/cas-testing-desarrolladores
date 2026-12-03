package es.curso.ejercicios.m04;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import es.curso.tienda.servicio.PasarelaHttp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

/**
 * EJERCICIO 04-B (intermedio) - Un servicio externo simulado con WireMock.
 *
 * PasarelaHttp llama por HTTP a una pasarela. Contrato:
 *   POST /cobros  {"pedidoId":7,"importe":44.00}  ->  200 {"estado":"APROBADO" | "RECHAZADO"}
 * Cualquier fallo de red, timeout o error 5xx debe convertirse en PasarelaNoDisponibleException.
 *
 * Con un mock de la interfaz no veriamos serializacion, cabeceras ni timeouts. Con WireMock si.
 * Escribe las pruebas de estos escenarios:
 *   1. Respuesta APROBADO -> ResultadoPago.APROBADO
 *   2. Respuesta RECHAZADO -> ResultadoPago.RECHAZADO
 *   3. El cuerpo enviado cumple el contrato (wm.verify con equalToJson y cabecera Content-Type)
 *   4. HTTP 500 -> PasarelaNoDisponibleException
 *   5. Cuerpo que no es JSON -> PasarelaNoDisponibleException
 *   6. Estado desconocido ("QUIZAS") -> PasarelaNoDisponibleException
 *   7. Respuesta lenta (withFixedDelay) mayor que el timeout -> PasarelaNoDisponibleException
 *   8. Servicio caido (puerto sin escuchar) -> PasarelaNoDisponibleException
 *
 * Pista para el 8: reserva un puerto con new ServerSocket(0), anota el numero y cierralo. Asi nadie escucha ahi
 * y la prueba no depende de que un puerto fijo este libre.
 * Reflexion: por que dynamicPort() y no un puerto fijo como 8089?
 */
@Disabled("Ejercicio 04-B: quita esta anotacion cuando empieces")
class Ejercicio04B_PasarelaHttpTest {

    @RegisterExtension
    static WireMockExtension pasarelaExterna = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    PasarelaHttp cliente;

    @BeforeEach
    void preparar() {
        cliente = new PasarelaHttp(pasarelaExterna.baseUrl(), 300);
    }

    @Test
    void respuestaAprobada() {
        // TODO
    }

    @Test
    void respuestaRechazada() {
        // TODO
    }

    @Test
    void enviaElContratoEsperado() {
        // TODO
    }

    @Test
    void errorDelServidor() {
        // TODO
    }

    @Test
    void respuestaMalFormada() {
        // TODO
    }

    @Test
    void estadoDesconocido() {
        // TODO
    }

    @Test
    void respuestaLenta() {
        // TODO
    }

    @Test
    void servicioCaido() {
        // TODO
    }
}
