package es.curso.ejercicios.m07;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Objeto de pagina (Page Object) de la tienda. Concentra los localizadores y las esperas:
 * si la interfaz cambia, se corrige aqui y no en cada prueba. Los metodos devuelven datos o realizan acciones;
 * las comprobaciones (assert) se quedan en las pruebas.
 */
public class PaginaTienda {

    private final WebDriver driver;
    private final WebDriverWait espera;

    public PaginaTienda(WebDriver driver) {
        this.driver = driver;
        this.espera = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ---------- Localizadores: por data-testid, estables ante cambios de estilo o estructura ----------

    private static By testid(String id) {
        return By.cssSelector("[data-testid='" + id + "']");
    }

    private WebElement elemento(String id) {
        return driver.findElement(testid(id));
    }

    // ---------- Acciones ----------

    public PaginaTienda abrir(String urlBase) {
        driver.get(urlBase + "/index.html");
        espera.until(ExpectedConditions.visibilityOfElementLocated(testid("entrar")));
        return this;
    }

    /** Abre la tienda con el modo "lento": los resultados tardan 800 ms en pintarse (para practicar esperas). */
    public PaginaTienda abrirLenta(String urlBase) {
        driver.get(urlBase + "/index.html?lento=1");
        espera.until(ExpectedConditions.visibilityOfElementLocated(testid("entrar")));
        return this;
    }

    public PaginaTienda entrar(String usuario, String clave) {
        escribir("usuario", usuario);
        escribir("clave", clave);
        elemento("entrar").click();
        return this;
    }

    public PaginaTienda rellenarPedido(String producto, int unidades, String precio, String peso, String tipo, String zona, boolean express) {
        escribir("producto", producto);
        escribir("unidades", String.valueOf(unidades));
        escribir("precio", precio);
        escribir("peso", peso);
        new Select(elemento("tipo")).selectByVisibleText(tipo);
        new Select(elemento("zona")).selectByVisibleText(zona);
        WebElement casilla = elemento("express");
        if (casilla.isSelected() != express) {
            casilla.click();
        }
        return this;
    }

    public PaginaTienda pulsarCrear() {
        elemento("crear").click();
        return this;
    }

    public PaginaTienda pagar(long id) {
        espera.until(ExpectedConditions.elementToBeClickable(testid("pagar-" + id))).click();
        return this;
    }

    public PaginaTienda cancelar(long id) {
        espera.until(ExpectedConditions.elementToBeClickable(testid("cancelar-" + id))).click();
        return this;
    }

    private void escribir(String id, String texto) {
        WebElement campo = elemento(id);
        campo.clear();
        campo.sendKeys(texto);
    }

    // ---------- Esperas explicitas: esperan una CONDICION, no un tiempo fijo ----------

    /** Espera a que el mensaje de estado contenga el texto y lo devuelve entero. */
    public String esperarMensaje(String fragmento) {
        espera.until(ExpectedConditions.textToBePresentInElementLocated(testid("mensaje"), fragmento));
        return mensaje();
    }

    public String esperarSesion(String fragmento) {
        espera.until(ExpectedConditions.textToBePresentInElementLocated(testid("sesion"), fragmento));
        return sesion();
    }

    public PaginaTienda esperarFila(long id) {
        espera.until(ExpectedConditions.visibilityOfElementLocated(testid("fila-" + id)));
        return this;
    }

    public PaginaTienda esperarEstado(long id, String estado) {
        espera.until(ExpectedConditions.textToBe(testid("estado-" + id), estado));
        return this;
    }

    public PaginaTienda esperarPanelDePedidos() {
        espera.until(ExpectedConditions.visibilityOfElementLocated(testid("producto")));
        return this;
    }

    // ---------- Lectura ----------

    public String mensaje() {
        return elemento("mensaje").getText();
    }

    public String sesion() {
        return elemento("sesion").getText();
    }

    public boolean panelNuevoVisible() {
        return elemento("producto").isDisplayed();
    }

    public String estado(long id) {
        return elemento("estado-" + id).getText();
    }

    public String total(long id) {
        return elemento("total-" + id).getText();
    }

    public int filasVisibles() {
        return driver.findElements(By.cssSelector("[data-testid^='fila-']")).size();
    }

    /** Extrae el id del mensaje "Pedido 12 creado". */
    public long idDelPedidoCreado() {
        Matcher m = Pattern.compile("Pedido (\\d+) creado").matcher(esperarMensaje("creado"));
        if (!m.find()) {
            throw new IllegalStateException("El mensaje no contiene un id de pedido: " + mensaje());
        }
        return Long.parseLong(m.group(1));
    }
}
