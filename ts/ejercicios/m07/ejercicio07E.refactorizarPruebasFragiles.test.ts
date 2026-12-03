import { By, type WebDriver } from 'selenium-webdriver';
import { afterEach, beforeEach, describe, expect, inject, it } from 'vitest';
import { abrirNavegador } from '../../soporte/paginaTienda';

/**
 * EJERCICIO 07-E (avanzado) - Reducir pruebas inestables y costosas de mantener.
 * Esta prueba funciona hoy... y se rompera con cualquier cambio: LOCALIZADORES, ESPERAS, DATOS y DUPLICACION.
 *  Paso 1. Ejecutala (describe en lugar de describe.skip). Pasa. Cambia la URL a "?lento=1" o ejecutala tras otra
 *          prueba que cree pedidos de ana. Que falla y por que?
 *  Paso 2. Tabla: cada problema, el riesgo y la correccion.
 *  Paso 3. Refactoriza con PaginaTienda: localizadores por data-testid (no posicion ni XPath absoluto), esperas por
 *          condicion, datos propios (producto unico, id creado, sin "la primera fila"), login reutilizable,
 *          comprobaciones fuera del Page Object.
 *  Paso 4. Anade una segunda prueba (cancelar un pedido) que reutilice todo. Cuantas lineas te cuesta?
 *  Paso 5. Ejecutala 10 veces seguidas, tambien con ?lento=1. Debe pasar siempre.
 */
const pausa = (ms: number) => new Promise((r) => setTimeout(r, ms));

describe.skip('07-E pruebas fragiles', () => {
  let driver: WebDriver;
  beforeEach(async () => { driver = await abrirNavegador(); }, 60_000);
  afterEach(async () => { await driver?.quit(); });

  it('compra fragil', async () => {
    await driver.get(`${inject('tiendaUrl')}/index.html`); // prueba con ?lento=1
    await driver.findElement(By.xpath('/html/body/fieldset[1]/label[1]/input')).sendKeys('ana');
    await driver.findElement(By.xpath('/html/body/fieldset[1]/label[2]/input')).sendKeys('ana123');
    await driver.findElement(By.id('btn-entrar')).click();
    await pausa(1000);

    await driver.findElement(By.xpath("//*[@id='panel-nuevo']/label[1]/input")).sendKeys('Teclado');
    await driver.findElement(By.xpath("//*[@id='panel-nuevo']/label[2]/input")).sendKeys('2');
    await driver.findElement(By.xpath("//*[@id='panel-nuevo']/label[3]/input")).sendKeys('20');
    await driver.findElement(By.xpath("//*[@id='panel-nuevo']/label[4]/input")).sendKeys('1');
    await driver.findElement(By.id('btn-crear')).click();
    await pausa(1000);

    // "la primera fila es la mia"
    expect(await driver.findElement(By.css('tbody tr:nth-child(1) td:nth-child(4)')).getText()).toBe('CREADO');
    await driver.findElement(By.css('tbody tr:nth-child(1) td:nth-child(5) button:nth-child(1)')).click();
    await pausa(1000);
    expect(await driver.findElement(By.css('tbody tr:nth-child(1) td:nth-child(4)')).getText()).toBe('PAGADO');
  }, 60_000);
});
