package es.curso.ejercicios.m03;

import es.curso.didactico.PromocionNavidad;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * EJERCICIO 03-E (extra) - Dependencia oculta del reloj.
 *
 * PromocionNavidad usa LocalDate.now(): su resultado depende del dia en que se ejecuta la prueba.
 * Regla RN-08: del 1 al 24 de diciembre (ambos incluidos) suma 5 puntos; el resto del ano, 0.
 *
 *  1. Intenta escribir una prueba determinista para el 24 y el 25 de diciembre. ?Es posible sin tocar la clase?
 *  2. Crea tu version PromocionNavidadTestable que reciba un java.time.Clock (constructor) y conserva un
 *     constructor sin argumentos para produccion.
 *  3. Prueba con Clock.fixed(...) las fechas: 30-nov, 1-dic, 15-dic, 24-dic, 25-dic, 1-ene y una de verano.
 *  4. Pregunta: ?hay que simular el reloj con Mockito? ?por que no?
 */
@Disabled("Ejercicio 03-E: quita esta anotacion cuando empieces")
class Ejercicio03E_RelojTest {

    @Test
    void sinControlDelRelojNoSePuedeProbar() {
        // Solo para observar: este valor cambia segun el dia en que se ejecute
        System.out.println("Hoy da " + new PromocionNavidad().puntosExtra() + " puntos extra");
    }

    // TODO: pruebas con Clock.fixed sobre tu PromocionNavidadTestable
}
