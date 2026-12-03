import { beforeAll, describe, inject, it } from 'vitest';
import { TiendaApi } from '../../soporte/tiendaApi';
// import { incumplimientos, pedidoValido } from '../../soporte/tiendaApi';

/**
 * EJERCICIO 05-A (basico) - Primeras pruebas de API.
 * La tienda Java se arranca sola (npm run test:api:ejercicios). TiendaApi (soporte/tiendaApi.ts) ya sabe autenticar y
 * enviar JSON. Contrato: contrato/openapi.yaml y esquemas contrato/*.schema.json (incumplimientos('pedido', json)).
 * Usuarios: ana/ana123, luis/luis123, admin/admin123. Pedido valido: pedidoValido() (total 44,00).
 *
 *  1. Crear un pedido: 201, cabecera content-type JSON, cabecera location (/api/pedidos/{id}), cuerpo que cumple el
 *     esquema y valores: cliente=ana, estado=CREADO, descuento 0, envio 4, total 44.
 *  2. Consultarlo: 200 y los mismos datos.
 *  3. Pedido inexistente: 404, cuerpo con el contrato de error y codigo PEDIDO_NO_ENCONTRADO.
 *  4. El listado de ana incluye el pedido creado y TODOS los elementos son de ana.
 *  5. Reglas de negocio por HTTP con it.each (precio unitario 20,00): ESTANDAR 9 uds sin descuento; 10 uds 5 %;
 *     PREMIUM 10 uds 10 %; PREMIUM 50 uds 15 %; subtotal exacto de 100 -> envio gratis; 4 uds (80) -> envio 4.
 * Pregunta: por que los importes JSON de JavaScript pueden dar sorpresas y como lo evita el contrato (2 decimales)?
 */
describe.skip('05-A pedidos', () => {
  let api: TiendaApi;
  beforeAll(() => { api = new TiendaApi(inject('tiendaUrl')); });

  it('crear un pedido', async () => {
    void api; // TODO
  });
  it('consultar devuelve lo creado', async () => { /* TODO */ });
  it('pedido inexistente', async () => { /* TODO */ });
  it('el listado incluye el pedido y solo propios', async () => { /* TODO */ });
  it('reglas de negocio por HTTP', async () => { /* TODO: it.each */ });
});
