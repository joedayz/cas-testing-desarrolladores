package es.curso.ejercicios.m07;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * EJERCICIO 07-D (intermedio) - Esperas: la causa numero uno de pruebas inestables.
 *
 * La tienda tiene un "modo lento": con ?lento=1 las filas se pintan 800 ms despues de recibir los datos
 * (PaginaTienda.abrirLenta). Simula una interfaz que tarda, como en un entorno cargado.
 *
 *  1. DIAGNOSTICO. Crea un pedido en modo lento y, en cuanto aparezca el mensaje "Pedido N creado", lee la fila
 *     con driver.findElements(...) SIN esperar. Comprueba que aun no esta (0 elementos). Esa prueba "a veces pasa".
 *  2. PRIMERA "SOLUCION" (mala). Anade Thread.sleep(500) antes de leer. Ejecuta 5 veces: que ocurre en modo lento? Y si
 *     lo subes a 5000: que ocurre con el tiempo total de tu bateria si tienes 200 pruebas?
 *  3. SOLUCION. Usa esperas explicitas por condicion (PaginaTienda.esperarFila / esperarEstado). Mide cuanto tarda
 *     realmente la condicion (System.currentTimeMillis antes y despues).
 *  4. REFLEXION. Hay tres tipos de espera en Selenium: implicita, explicita y fluida. Cual has usado? Por que no se
 *     recomienda mezclar la implicita con la explicita?
 *  5. Extiende PaginaTienda con un metodo esperarSinFilas() o similar y usalo en una prueba.
 */
@Disabled("Ejercicio 07-D: quita esta anotacion cuando empieces")
class Ejercicio07D_EsperasTest extends UiBase {

    @Test
    void lecturaInmediataFalla() {
        // TODO
    }

    @Test
    void esperaExplicita() {
        // TODO
    }
}
