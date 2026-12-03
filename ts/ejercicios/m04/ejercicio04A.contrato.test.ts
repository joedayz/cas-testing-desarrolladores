import { describe, it } from 'vitest';
// import { RepositorioEnMemoria } from '../../src/didactico/repositorioEnMemoria';
// import { Pedido } from '../../src/dominio/pedido';

/**
 * EJERCICIO 04-A (basico) - Contrato de persistencia.
 * Un "contrato" es el conjunto de pruebas que cualquier implementacion de RepositorioPedidos debe cumplir.
 * Hoy lo ejecutas contra el repositorio en memoria; en el 04-C contra PostgreSQL real.
 *  1. Guarda y recupera: comprueba TODOS los campos, incluido el total.
 *  2. Dos guardados generan identificadores distintos.
 *  3. buscarPorCliente devuelve solo los del cliente (2 de ana y 1 de luis) y [] si no hay.
 *  4. El cambio de estado se persiste (pagar, guardar, releer).
 * Importante: crea el repositorio en beforeEach para que cada prueba empiece limpia.
 * Pregunta: que defectos NO detecta un repositorio en memoria que si detectaria una base de datos real?
 */
describe.skip('04-A contrato de repositorio', () => {
  it('guarda y recupera todos los campos', async () => {
    // TODO
  });
  it('genera identificadores distintos', async () => {
    // TODO
  });
  it('buscarPorCliente filtra por cliente', async () => {
    // TODO
  });
  it('el cambio de estado se persiste', async () => {
    // TODO
  });
});
