package es.curso.ejercicios.m07;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * EJERCICIO 07-E (avanzado) - Reducir pruebas inestables y costosas de mantener.
 *
 * Esta prueba de navegador funciona hoy... y se rompera con cualquier cambio. Tiene problemas de
 * LOCALIZADORES, ESPERAS, DATOS y DUPLICACION.
 *
 *  Paso 1. Ejecutala (quita @Disabled). Pasa. Ejecutala despues de otra clase de pruebas que cree pedidos de ana, o
 *          cambia la linea de abrir a "?lento=1". Que falla y por que?
 *  Paso 2. Haz una tabla: cada problema, el riesgo que supone y la correccion.
 *  Paso 3. Refactoriza con el Page Object PaginaTienda:
 *            - localizadores por data-testid, no por posicion (XPath absoluto, nth-child) ni por texto visible;
 *            - esperas por condicion, sin Thread.sleep;
 *            - datos propios de la prueba (producto unico, id del pedido creado), sin asumir "la primera fila";
 *            - sin duplicar el login: un metodo reutilizable;
 *            - comprobaciones fuera del Page Object, acciones dentro.
 *  Paso 4. Anade una segunda prueba (cancelar un pedido) que reutilice todo lo anterior. Cuantas lineas te cuesta?
 *  Paso 5. Ejecutala 10 veces seguidas, tambien con ?lento=1. Debe pasar siempre.
 */
@Disabled("Ejercicio 07-E: quita esta anotacion cuando empieces")
class Ejercicio07E_RefactorizarPruebasFragilesTest extends UiBase {

    @Test
    void compraFragil() throws Exception {
        driver.get(urlBase + "/index.html");                                                 // prueba con ?lento=1
        driver.findElement(By.xpath("/html/body/fieldset[1]/label[1]/input")).sendKeys("ana");
        driver.findElement(By.xpath("/html/body/fieldset[1]/label[2]/input")).sendKeys("ana123");
        driver.findElement(By.id("btn-entrar")).click();
        Thread.sleep(1000);

        driver.findElement(By.xpath("//*[@id='panel-nuevo']/label[1]/input")).sendKeys("Teclado");
        driver.findElement(By.xpath("//*[@id='panel-nuevo']/label[2]/input")).sendKeys("2");
        driver.findElement(By.xpath("//*[@id='panel-nuevo']/label[3]/input")).sendKeys("20");
        driver.findElement(By.xpath("//*[@id='panel-nuevo']/label[4]/input")).sendKeys("1");
        driver.findElement(By.id("btn-crear")).click();
        Thread.sleep(1000);

        // "la primera fila es la mia"
        String estado = driver.findElement(By.cssSelector("tbody tr:nth-child(1) td:nth-child(4)")).getText();
        assertEquals("CREADO", estado);

        driver.findElement(By.cssSelector("tbody tr:nth-child(1) td:nth-child(5) button:nth-child(1)")).click();
        Thread.sleep(1000);

        String estadoFinal = driver.findElement(By.cssSelector("tbody tr:nth-child(1) td:nth-child(4)")).getText();
        assertEquals("PAGADO", estadoFinal);
    }
}
