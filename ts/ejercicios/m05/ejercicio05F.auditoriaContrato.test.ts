import { describe, it } from 'vitest';

/**
 * EJERCICIO 05-F (avanzado, reto) - Auditoria del contrato: encuentra los defectos.
 * La API tiene al menos 7 desviaciones respecto de contrato/openapi.yaml.
 *  Paso 1. Lee el contrato y subraya cada afirmacion comprobable (codigos de estado, formato de errores,
 *          formato de importes, restricciones de campos).
 *  Paso 2. Sondea la aplicacion (curl, Postman o api.llamar). Intenta romper cada afirmacion: rutas inexistentes,
 *          metodos no previstos, tipos de contenido distintos, importes con muchos decimales, errores de seguridad.
 *  Paso 3. Por cada desviacion escribe una prueba que exprese el comportamiento CORRECTO segun el contrato (fallara hoy).
 *          Nombrala DEF-API-nn y describe en el titulo lo que dice el contrato.
 *  Paso 4. Clasifica: defecto de la aplicacion, laguna del contrato o decision pendiente.
 *  Paso 5. Prioriza con severidad e informa los dos mas graves con plantillas/plantilla-defecto.md.
 * Para que tus pruebas se ejecuten cuando fallan, usa  describe.skipIf(!process.env.DEFECTOS)  y lanza
 *   npx cross-env DEFECTOS=1 vitest run --config vitest.api.config.ts ejercicios/m05/ejercicio05F
 */
describe.skip('05-F auditoria del contrato', () => {
  it('DEF-API-01', async () => { /* TODO */ });
});
