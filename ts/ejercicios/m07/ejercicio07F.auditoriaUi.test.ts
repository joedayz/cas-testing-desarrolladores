import { describe, it } from 'vitest';

/**
 * EJERCICIO 07-F (avanzado, reto) - Encuentra los defectos de la interfaz.
 * La pantalla tiene al menos DOS defectos reales. No hace falta leer el codigo: se descubren usandola.
 *  Paso 1. Exploracion manual (arranca la tienda y abre la pagina). Prueba, como un usuario o un atacante:
 *            a) un login con la clave incorrecta;
 *            b) nombres de producto "raros": comillas, simbolos < y >, etiquetas HTML;
 *            c) las herramientas del navegador (F12): consola y pestana de red.
 *  Paso 2. Reproduce lo raro y anota los pasos exactos.
 *  Paso 3. Escribe una prueba por defecto que exprese el comportamiento CORRECTO (fallara hoy). Nombrala DEF-UI-nn.
 *          Usa esperas por condicion con un limite razonable.
 *  Paso 4. Clasifica gravedad y prioridad. Paso 5. Informe del mas grave con plantillas/plantilla-defecto.md.
 * Son de naturaleza distinta: uno afecta a la SEGURIDAD de los datos del usuario y otro a la USABILIDAD y a la propia
 * automatizacion. Que tipo de prueba habria que escribir en cada caso?
 * Para ejecutar tus pruebas:  DEFECTOS=1  y  describe.skipIf(!process.env.DEFECTOS)
 */
describe.skip('07-F auditoria de la interfaz', () => {
  it('DEF-UI-01', async () => { /* TODO */ });
  it('DEF-UI-02', async () => { /* TODO */ });
});
