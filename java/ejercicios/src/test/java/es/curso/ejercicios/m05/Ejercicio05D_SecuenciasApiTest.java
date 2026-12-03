package es.curso.ejercicios.m05;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * EJERCICIO 05-D (avanzado) - Secuencias y consistencia.
 *
 * Una API se rompe a menudo en las COMBINACIONES de llamadas, no en una llamada aislada.
 *
 *  1. Ciclo de vida completo: crear, pagar (ana), enviar y entregar (admin). Tras CADA paso, la respuesta de la
 *     operacion y una consulta posterior (GET) deben decir el mismo estado.
 *  2. Pagar dos veces: la segunda devuelve 409 ESTADO_INVALIDO y el estado sigue PAGADO.
 *  3. RN-04: un pedido de 1500,00 es rechazado por la pasarela simulada (importe > 1000): 402 PAGO_RECHAZADO
 *     y el pedido sigue CREADO.
 *  4. Valor limite de la pasarela: 1000,00 se acepta y 1000,01 se rechaza (con subtotal >= 100 el envio es gratis).
 *  5. Independencia: tu prueba debe funcionar aunque otras hayan creado pedidos. Que NO puedes comprobar
 *     en el listado? (pista: el total de elementos)
 *
 * Reflexion: si un paso intermedio falla, el mensaje debe indicar en que paso fue. Como lo consigues?
 */
@Disabled("Ejercicio 05-D: quita esta anotacion cuando empieces")
class Ejercicio05D_SecuenciasApiTest extends ApiBase {

    @Test
    void cicloDeVidaCompleto() {
        // TODO
    }

    @Test
    void pagarDosVeces() {
        // TODO
    }

    @Test
    void pagoRechazado() {
        // TODO
    }

    @Test
    void importeLimiteDeLaPasarela() {
        // TODO
    }
}
