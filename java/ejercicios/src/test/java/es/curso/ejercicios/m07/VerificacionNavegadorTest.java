package es.curso.ejercicios.m07;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * VERIFICACION DEL ENTORNO (no es un ejercicio). Comprueba que Chrome y su controlador funcionan y abren la tienda.
 * Ejecutar con:  mvn -pl ejercicios test -Dexcluded.groups=contenedores,defecto-conocido -Dtest=VerificacionNavegadorTest
 * Si falla, revisa docs/instalacion-vm.md (Chrome instalado y acceso a red la primera vez).
 */
class VerificacionNavegadorTest extends UiBase {

    @Test
    void elNavegadorAbreLaTienda() {
        driver.get(urlBase + "/index.html");
        assertEquals("Tienda - Pedidos", driver.getTitle());
    }
}
