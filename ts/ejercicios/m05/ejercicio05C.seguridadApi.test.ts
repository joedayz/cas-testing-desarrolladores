import { describe, it } from 'vitest';

/**
 * EJERCICIO 05-C (intermedio) - Autenticacion, autorizacion y operaciones no permitidas.
 *   Autenticacion: quien eres      -> 401
 *   Autorizacion por rol: puedes?  -> 403
 *   Autorizacion por recurso: es tuyo? -> 403 ACCESO_DENEGADO (RN-06)
 *  1. Sin credenciales, los 7 endpoints protegidos responden 401 (tabla con it.each: metodo y ruta; api.llamar(null, ...)).
 *  2. Clave incorrecta (opcion clave) y usuario inexistente: 401.
 *  3. Ana no puede enviar ni entregar (403); el admin si puede enviar un pedido PAGADO.
 *  4. Luis no puede obtener, pagar ni cancelar el pedido de ana (403 ACCESO_DENEGADO) y el pedido NO cambia.
 *  5. El admin puede ver el pedido de cualquiera. El listado de luis no contiene pedidos de ana.
 *  6. Asignacion masiva: envia "cliente":"admin", "descuento":99, "estado":"PAGADO", "total":0.01. Todos se ignoran.
 *  7. Datos hostiles: un producto con SQL ('; DROP TABLE pedidos; --) y HTML (<script>) se guarda tal cual y la API sigue.
 * Pregunta: por que es peligroso que la API acepte el campo "cliente" del cuerpo?
 */
describe.skip('05-C seguridad', () => {
  it('sin credenciales', async () => { /* TODO */ });
  it('autorizacion por rol', async () => { /* TODO */ });
  it('autorizacion por propiedad del recurso', async () => { /* TODO */ });
  it('asignacion masiva ignorada', async () => { /* TODO */ });
});
