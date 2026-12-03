package es.curso.ejercicios.m05;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * EJERCICIO 05-A (basico) - Primeras pruebas de API con REST Assured.
 *
 * ApiBase arranca la aplicacion en un puerto aleatorio; TiendaApi (api) ya sabe autenticar y enviar JSON.
 * Contrato: contrato/openapi.yaml y esquemas contrato/pedido.schema.json y error.schema.json.
 * Usuarios: ana/ana123, luis/luis123, admin/admin123. Pedido valido: TiendaApi.pedidoValido() (total 44,00).
 *
 *  1. Crear un pedido: 201, Content-Type JSON, cabecera Location (/api/pedidos/{id}), cuerpo que cumple el
 *     esquema (matchesJsonSchemaInClasspath) y valores: cliente=ana, estado=CREADO, descuento 0,00, envio 4,00, total 44,00.
 *  2. Consultarlo: 200 y los mismos datos.
 *  3. Pedido inexistente: 404, cuerpo con el contrato de error y codigo PEDIDO_NO_ENCONTRADO.
 *  4. El listado de ana incluye el pedido creado y TODOS los elementos son de ana.
 *  5. Reglas de negocio por HTTP, en una prueba parametrizada (precio unitario 20,00):
 *       ESTANDAR 9 uds -> sin descuento; 10 uds -> 5 %; PREMIUM 10 uds -> 10 %; PREMIUM 50 uds -> 15 %;
 *       subtotal exacto de 100,00 -> envio gratis; 4 uds (80,00) -> envio 4,00.
 *
 * Importes: la configuracion usa BigDecimal. Compara con comparesEqualTo(new BigDecimal("44.00")).
 * Pregunta: por que no se debe comparar un importe con un float?
 */
@Disabled("Ejercicio 05-A: quita esta anotacion cuando empieces")
class Ejercicio05A_PedidosApiTest extends ApiBase {

    @Test
    void crearPedido() {
        // TODO: api.crear("ana", TiendaApi.pedidoValido()).then()....
    }

    @Test
    void consultarDevuelveLoCreado() {
        // TODO
    }

    @Test
    void pedidoInexistente() {
        // TODO
    }

    @Test
    void listadoDelUsuario() {
        // TODO
    }

    @Test
    void reglasDeNegocio() {
        // TODO: conviertela en @ParameterizedTest con @CsvSource
    }
}
