package es.curso.ejercicios.m05;

import org.junit.jupiter.api.Test;

/**
 * VERIFICACION DEL ENTORNO (no es un ejercicio). Comprueba que la tienda arranca y responde en tu maquina.
 * Si falla, revisa docs/instalacion-vm.md antes de empezar los ejercicios del modulo 05.
 */
class VerificacionApiTest extends ApiBase {

    @Test
    void sinCredencialesLaApiResponde401() {
        api.anonimo().get("/api/pedidos").then().statusCode(401);
    }

    @Test
    void conCredencialesLaApiResponde200() {
        api.como("ana").get("/api/pedidos").then().statusCode(200);
    }
}
