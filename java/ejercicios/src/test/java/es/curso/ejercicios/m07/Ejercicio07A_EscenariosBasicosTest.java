package es.curso.ejercicios.m07;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * EJERCICIO 07-A (basico) - Primeros escenarios de usuario con Selenium.
 *
 * UiBase abre un Chrome (sin pantalla) y arranca la tienda. PaginaTienda (el Page Object) ya tiene las acciones y las
 * esperas. Ejecuta con:  mvn -pl ejercicios test -Dexcluded.groups=contenedores,defecto-conocido -Dtest=Ejercicio07A*
 * Para ver el navegador: anade -Dnavegador.visible=true
 *
 * Criterios de aceptacion (escribelos primero en formato Dado/Cuando/Entonces en plantillas/criterios-aceptacion.feature):
 *   CA-UI-01  Un usuario con credenciales correctas entra y ve el panel de pedidos (sesion "Sesion: ana").
 *   CA-UI-02  Crear un pedido valido (2 uds, 20,00, 1 kg, estandar, nacional) lo muestra en la tabla con estado CREADO
 *             y total 44.00.
 *   CA-UI-03  Un pedido con 0 unidades muestra "Error: datos de pedido no validos" y no anade filas.
 *
 * Reglas: nada de Thread.sleep. Cada prueba aislada: crea sus propios datos (nombre de producto unico).
 * Pregunta: por que la prueba CA-UI-03 comprueba que no aparecen filas nuevas y no solo el mensaje?
 */
@Disabled("Ejercicio 07-A: quita esta anotacion cuando empieces")
class Ejercicio07A_EscenariosBasicosTest extends UiBase {

    @Test
    void loginCorrecto() {
        // TODO: new PaginaTienda(driver).abrir(urlBase).entrar(...)
    }

    @Test
    void crearPedidoValido() {
        // TODO
    }

    @Test
    void datosInvalidos() {
        // TODO
    }
}
