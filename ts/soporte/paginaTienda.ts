import { Builder, By, until, type WebDriver, type WebElement } from 'selenium-webdriver';
import chrome from 'selenium-webdriver/chrome.js';

/** Abre un Chrome nuevo. Sin pantalla salvo que defina NAVEGADOR_VISIBLE=1. */
export async function abrirNavegador(): Promise<WebDriver> {
  const opciones = new chrome.Options();
  opciones.addArguments('--window-size=1280,900', '--disable-gpu');
  if (!process.env.NAVEGADOR_VISIBLE) opciones.addArguments('--headless=new');
  return new Builder().forBrowser('chrome').setChromeOptions(opciones).build();
}

const ESPERA_MS = 10_000;
const testid = (id: string) => By.css(`[data-testid='${id}']`);

/**
 * Objeto de pagina (Page Object) de la tienda. Concentra los localizadores y las esperas: si la interfaz cambia, se
 * corrige aqui y no en cada prueba. Los metodos hacen acciones o devuelven datos; las comprobaciones viven en las pruebas.
 */
export class PaginaTienda {
  constructor(private readonly driver: WebDriver) {}

  private elemento(id: string): Promise<WebElement> {
    return this.driver.findElement(testid(id));
  }

  // ---- Acciones ----
  async abrir(urlBase: string): Promise<this> {
    await this.driver.get(`${urlBase}/index.html`);
    await this.driver.wait(until.elementIsVisible(await this.elemento('entrar')), ESPERA_MS);
    return this;
  }

  /** Modo "lento": las filas se pintan 800 ms despues de recibir los datos (para practicar esperas). */
  async abrirLenta(urlBase: string): Promise<this> {
    await this.driver.get(`${urlBase}/index.html?lento=1`);
    await this.driver.wait(until.elementIsVisible(await this.elemento('entrar')), ESPERA_MS);
    return this;
  }

  async entrar(usuario: string, clave: string): Promise<this> {
    await this.escribir('usuario', usuario);
    await this.escribir('clave', clave);
    await (await this.elemento('entrar')).click();
    return this;
  }

  async rellenarPedido(p: { producto: string; unidades: number; precio: string; peso: string; tipo?: string; zona?: string; express?: boolean }): Promise<this> {
    await this.escribir('producto', p.producto);
    await this.escribir('unidades', String(p.unidades));
    await this.escribir('precio', p.precio);
    await this.escribir('peso', p.peso);
    if (p.tipo) await (await this.elemento('tipo')).sendKeys(p.tipo);
    if (p.zona) await (await this.elemento('zona')).sendKeys(p.zona);
    const casilla = await this.elemento('express');
    if ((await casilla.isSelected()) !== (p.express ?? false)) await casilla.click();
    return this;
  }

  async pulsarCrear(): Promise<this> {
    await (await this.elemento('crear')).click();
    return this;
  }

  async pagar(id: number): Promise<this> {
    await this.driver.wait(until.elementIsEnabled(await this.driver.wait(until.elementLocated(testid(`pagar-${id}`)), ESPERA_MS)), ESPERA_MS);
    await (await this.elemento(`pagar-${id}`)).click();
    return this;
  }

  async cancelar(id: number): Promise<this> {
    await this.driver.wait(until.elementLocated(testid(`cancelar-${id}`)), ESPERA_MS);
    await (await this.elemento(`cancelar-${id}`)).click();
    return this;
  }

  private async escribir(id: string, texto: string): Promise<void> {
    const campo = await this.elemento(id);
    await campo.clear();
    await campo.sendKeys(texto);
  }

  // ---- Esperas explicitas: esperan una CONDICION, no un tiempo fijo ----
  async esperarMensaje(fragmento: string): Promise<string> {
    await this.driver.wait(until.elementTextContains(await this.elemento('mensaje'), fragmento), ESPERA_MS);
    return this.mensaje();
  }

  async esperarSesion(fragmento: string): Promise<string> {
    await this.driver.wait(until.elementTextContains(await this.elemento('sesion'), fragmento), ESPERA_MS);
    return this.sesion();
  }

  async esperarFila(id: number): Promise<this> {
    await this.driver.wait(until.elementIsVisible(await this.driver.wait(until.elementLocated(testid(`fila-${id}`)), ESPERA_MS)), ESPERA_MS);
    return this;
  }

  async esperarEstado(id: number, estado: string): Promise<this> {
    await this.driver.wait(async () => (await this.estado(id).catch(() => '')) === estado, ESPERA_MS, `El pedido ${id} no llego a ${estado}`);
    return this;
  }

  async esperarPanelDePedidos(): Promise<this> {
    await this.driver.wait(until.elementIsVisible(await this.elemento('producto')), ESPERA_MS);
    return this;
  }

  // ---- Lectura ----
  async mensaje() { return (await this.elemento('mensaje')).getText(); }
  async sesion() { return (await this.elemento('sesion')).getText(); }
  async estado(id: number) { return (await this.elemento(`estado-${id}`)).getText(); }
  async total(id: number) { return (await this.elemento(`total-${id}`)).getText(); }
  async panelNuevoVisible() { return (await this.elemento('producto')).isDisplayed(); }
  async filasVisibles() { return (await this.driver.findElements(By.css("[data-testid^='fila-']"))).length; }
  async existeFila(id: number) { return (await this.driver.findElements(testid(`fila-${id}`))).length > 0; }

  /** Extrae el id del mensaje "Pedido 12 creado". */
  async idDelPedidoCreado(): Promise<number> {
    const m = /Pedido (\d+) creado/.exec(await this.esperarMensaje('creado'));
    if (!m) throw new Error(`El mensaje no contiene un id de pedido: ${await this.mensaje()}`);
    return Number(m[1]);
  }
}
