package es.curso.ejercicios.m07;

import es.curso.ejercicios.m05.TiendaApi;
import es.curso.tienda.TiendaApplication;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Base de las pruebas de navegador. Arranca la tienda en un puerto aleatorio y un Chrome nuevo por prueba
 * (aislamiento total: sin cookies ni estado entre pruebas).
 *
 * Grupo "ui": no se ejecutan por defecto. Ejecutar con:  mvn -pl ejercicios test -Dexcluded.groups=contenedores,defecto-conocido
 * Para ver el navegador:  -Dnavegador.visible=true
 */
@Tag("ui")
@SpringBootTest(classes = TiendaApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
abstract class UiBase {

    @LocalServerPort int puerto;

    protected WebDriver driver;
    /** Para preparar datos por la API (rapido y fiable) en lugar de recorrer la interfaz. */
    protected TiendaApi api;
    protected String urlBase;

    @RegisterExtension
    final CapturaAlFallar captura = new CapturaAlFallar(() -> driver);

    @BeforeEach
    void abrirNavegador() {
        ChromeOptions opciones = new ChromeOptions();
        if (!Boolean.getBoolean("navegador.visible")) {
            opciones.addArguments("--headless=new");
        }
        opciones.addArguments("--window-size=1280,900", "--disable-gpu");
        driver = new ChromeDriver(opciones);
        api = new TiendaApi(puerto);
        urlBase = "http://localhost:" + puerto;
    }

    @AfterEach
    void cerrarNavegador() {
        if (driver != null) {
            driver.quit();
        }
    }
}
