import { describe, it } from 'vitest';
// import { abrirNavegador, PaginaTienda } from '../../soporte/paginaTienda';
// import { pedidoValido, TiendaApi } from '../../soporte/tiendaApi';

/**
 * EJERCICIOS 07-A (basico) y 07-B (intermedio) - Escenarios de usuario con Selenium.
 * abrirNavegador() abre un Chrome sin pantalla (con NAVEGADOR_VISIBLE=1 lo veras). PaginaTienda (soporte/paginaTienda.ts)
 * ya tiene las acciones y las esperas. La tienda Java se arranca sola.
 * Ejecuta:  npm run test:ui:ejercicios      (antes, una vez: cd java && mvn -q -DskipTests install)
 *
 * Escribe antes cada criterio en formato Dado/Cuando/Entonces (plantillas/criterios-aceptacion.feature).
 *
 * 07-A  Escenarios basicos, todo por la interfaz:
 *   CA-UI-01  Credenciales correctas: entra y ve el panel de pedidos (sesion "Sesion: ana").
 *   CA-UI-02  Pedido valido (2 uds, 20,00, 1 kg): fila con estado CREADO y total 44.00.
 *   CA-UI-03  0 unidades: muestra "Error: datos de pedido no validos" y no anade filas.
 *
 * 07-B  Condiciones previas por la API (api.crearPedido('ana'), api.crearPedido('ana', {...}), ...):
 *   CA-UI-04  Pagar un pedido creado lo pasa a PAGADO y el mensaje indica "pagar correcto".
 *   CA-UI-05  Pago rechazado (pedido de 1500,00): muestra "rechazado" y el pedido sigue CREADO (RN-04).
 *   CA-UI-06  Cancelar lo pasa a CANCELADO; cancelarlo otra vez muestra "No se puede cancelar" y sigue CANCELADO.
 *   CA-UI-07  Un usuario solo ve sus pedidos (RN-06): luis no ve el pedido de ana.
 *
 * Estructura: beforeEach abre el navegador (timeout alto) y afterEach lo cierra con driver.quit().
 * Reglas: nada de esperas fijas; datos propios de cada prueba (producto unico con Date.now()).
 *
 * Preguntas:
 *   - Por que CA-UI-03 comprueba que no aparecen filas nuevas y no solo el mensaje?
 *   - Cuanto tardaria CA-UI-06 si prepararas el pedido recorriendo la interfaz? Que ganas con la API?
 *   - Que riesgo hay en preparar los datos por la API?
 *   - Por que CA-UI-07 no afirma "la tabla tiene N filas"?
 */
describe.skip('07-A y 07-B escenarios de usuario', () => {
  it('CA-UI-01 login correcto', async () => { /* TODO */ });
  it('CA-UI-02 crear un pedido valido', async () => { /* TODO */ });
  it('CA-UI-03 datos invalidos', async () => { /* TODO */ });
  it('CA-UI-04 pagar un pedido', async () => { /* TODO */ });
  it('CA-UI-05 pago rechazado', async () => { /* TODO */ });
  it('CA-UI-06 cancelar un pedido', async () => { /* TODO */ });
  it('CA-UI-07 solo ve sus pedidos', async () => { /* TODO */ });
});
