import { describe, it } from 'vitest';

/**
 * EJERCICIO 07-D (intermedio) - Esperas: la causa numero uno de pruebas inestables.
 * Modo lento: con ?lento=1 las filas se pintan 800 ms despues de recibir los datos (PaginaTienda.abrirLenta).
 *  1. DIAGNOSTICO. Crea un pedido en modo lento y, en cuanto aparezca "Pedido N creado", comprueba SIN esperar que la
 *     fila aun no existe (existeFila). Esa lectura "a veces pasa".
 *  2. PRIMERA "SOLUCION" (mala). Anade una espera fija de 500 ms. Ejecuta 5 veces. Y si la subes a 5000: que pasa con el
 *     tiempo total si tienes 200 pruebas?
 *  3. SOLUCION. Usa esperas explicitas por condicion (esperarFila / esperarEstado). Mide cuanto tarda realmente la condicion.
 *  4. REFLEXION. Esperas implicita, explicita y fluida. Cual has usado? Por que no se recomienda mezclar la implicita
 *     con la explicita?
 *  5. Extiende PaginaTienda con un metodo nuevo de espera y usalo en una prueba.
 */
describe.skip('07-D esperas', () => {
  it('lectura inmediata falla', async () => { /* TODO */ });
  it('espera explicita', async () => { /* TODO */ });
});
