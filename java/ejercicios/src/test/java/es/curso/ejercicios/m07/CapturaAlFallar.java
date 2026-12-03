package es.curso.ejercicios.m07;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

/** Guarda una captura de pantalla en target/capturas cuando una prueba de navegador falla (diagnostico de pruebas inestables). */
public class CapturaAlFallar implements AfterTestExecutionCallback {

    private final Supplier<WebDriver> navegador;

    public CapturaAlFallar(Supplier<WebDriver> navegador) {
        this.navegador = navegador;
    }

    @Override
    public void afterTestExecution(ExtensionContext contexto) throws Exception {
        WebDriver driver = navegador.get();
        if (contexto.getExecutionException().isPresent() && driver instanceof TakesScreenshot camara) {
            Path carpeta = Path.of("target", "capturas");
            Files.createDirectories(carpeta);
            String nombre = contexto.getRequiredTestClass().getSimpleName() + "-" + contexto.getRequiredTestMethod().getName() + ".png";
            Files.write(carpeta.resolve(nombre), camara.getScreenshotAs(OutputType.BYTES));
        }
    }
}
