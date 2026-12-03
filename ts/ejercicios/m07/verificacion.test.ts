import type { WebDriver } from 'selenium-webdriver';
import { afterEach, beforeEach, expect, inject, it } from 'vitest';
import { abrirNavegador } from '../../soporte/paginaTienda';

// VERIFICACION DEL ENTORNO (no es un ejercicio): Chrome y su controlador funcionan y abren la tienda.
// Ejecuta:  npm run test:ui:ejercicios
let driver: WebDriver;
beforeEach(async () => { driver = await abrirNavegador(); }, 60_000);
afterEach(async () => { await driver?.quit(); });

it('el navegador abre la tienda', async () => {
  await driver.get(`${inject('tiendaUrl')}/index.html`);
  expect(await driver.getTitle()).toBe('Tienda - Pedidos');
}, 60_000);
