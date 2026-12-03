package es.curso.ejercicios.m07;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * EJERCICIO 07-B (intermedio) - Gestion de datos, estado y condiciones previas.
 *
 * Un escenario de interfaz debe probar la interfaz, no repetir pasos que ya funcionan. Las PRECONDICIONES se preparan
 * por la API (api.crearPedido("ana"), api.crear(...), api.pedidoEnEstado(...)): es mas rapido y un fallo en la
 * preparacion no se confunde con un fallo de la pantalla.
 *
 *   CA-UI-04  Pagar un pedido creado lo pasa a PAGADO y el mensaje indica "pagar correcto".
 *   CA-UI-05  Un pago rechazado (pedido de 1500,00) muestra el motivo ("rechazado") y el pedido sigue CREADO (RN-04).
 *   CA-UI-06  Cancelar un pedido lo pasa a CANCELADO; cancelarlo otra vez muestra "No se puede cancelar" y sigue CANCELADO.
 *   CA-UI-07  Un usuario solo ve sus pedidos (RN-06): luis no ve el pedido que ha creado ana.
 *
 * Preguntas:
 *   - Mide cuanto tardaria CA-UI-06 si prepararas el pedido recorriendo la interfaz. Que ganas con la API?
 *   - Que riesgo hay en preparar los datos por la API? (pista: si la API tuviera un defecto...)
 *   - Por que CA-UI-07 no afirma "la tabla tiene N filas"?
 */
@Disabled("Ejercicio 07-B: quita esta anotacion cuando empieces")
class Ejercicio07B_PrecondicionesPorApiTest extends UiBase {

    @Test
    void pagarPedido() {
        // TODO
    }

    @Test
    void pagoRechazado() {
        // TODO
    }

    @Test
    void cancelarPedido() {
        // TODO
    }

    @Test
    void soloVeSusPedidos() {
        // TODO
    }
}
