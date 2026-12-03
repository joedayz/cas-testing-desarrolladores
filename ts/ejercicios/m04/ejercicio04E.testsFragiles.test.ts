import { describe, expect, it } from 'vitest';
import { RepositorioEnMemoria } from '../../src/didactico/repositorioEnMemoria';
import { Pedido } from '../../src/dominio/pedido';

/**
 * EJERCICIO 04-E (avanzado) - Pruebas "que funcionan en mi maquina": repetibilidad.
 * Estas pruebas pasan en el orden del archivo y fallan en otro, porque comparten estado.
 *  1. Cambia describe.skip por describe y ejecutalas: pasan.
 *  2. Ejecuta con orden aleatorio, varias veces:
 *        npx vitest run ejercicios/m04/ejercicio04E --sequence.shuffle
 *     Cuales fallan y por que?
 *  3. Diagnostico: es un DEFECTO DE LA APLICACION o un PROBLEMA DE LAS PRUEBAS? Justificalo.
 *  4. Corrige las pruebas para que sean independientes y pasen siempre. No toques el codigo de la aplicacion.
 *  5. Anota las 3 reglas que aplicaste.
 */
const repositorio = new RepositorioEnMemoria(); // estado compartido entre pruebas
const nuevo = (cliente: string) => new Pedido(cliente, 1, 1000, 0, 0);

describe.skip('04-E pruebas fragiles', () => {
  it('guarda un pedido', async () => {
    await repositorio.guardar(nuevo('ana'));
    expect(await repositorio.buscarTodos()).toHaveLength(1);
  });

  it('ya hay un pedido de la prueba anterior', async () => {
    expect(await repositorio.buscarPorCliente('ana')).toHaveLength(1);
  });

  it('guarda otro pedido', async () => {
    await repositorio.guardar(nuevo('luis'));
    expect(await repositorio.buscarTodos()).toHaveLength(2);
  });
});
