package es.curso.ejercicios.m07;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * EJERCICIO 07-C (intermedio) - Que flujos merecen ser extremo a extremo.
 *
 * PARTE 1 (en papel, 15 min). Para cada comportamiento decide el nivel MAS BAJO que lo detecta y justificalo:
 *
 *   1. Un cliente PREMIUM con 50 unidades recibe un 15 % de descuento.
 *   2. Entrar, crear un pedido, pagarlo y verlo pagado.
 *   3. Un pedido enviado no se puede cancelar.
 *   4. El boton "Pagar" de cada fila llama al endpoint correcto.
 *   5. La tarifa de envio internacional con express.
 *   6. Luis no puede pagar el pedido de ana.
 *   7. Un nombre de producto con HTML se muestra como texto.
 *   8. Tras un pago rechazado la pantalla muestra el motivo.
 *
 *   Niveles: unitaria / servicio con dobles / integracion / API / navegador (E2E).
 *   Pista: un E2E solo aporta valor cuando lo que se comprueba ES la conexion entre capas o lo que ve el usuario.
 *
 * PARTE 2 (codigo). Escribe UN recorrido E2E representativo: entrar, crear un pedido, pagarlo y comprobar que se ve
 * PAGADO. La comprobacion final debe hacerse ademas por una via independiente de la pantalla (api.obtener).
 *
 * Preguntas:
 *   - Cuantas pruebas de navegador necesitas para cubrir los 8 comportamientos? Y de que otro nivel salen el resto?
 *   - Que ocurre con el coste de mantenimiento si conviertes los 8 en E2E?
 */
@Disabled("Ejercicio 07-C: quita esta anotacion cuando empieces")
class Ejercicio07C_FlujoExtremoAExtremoTest extends UiBase {

    @Test
    void compraCompleta() {
        // TODO
    }
}
