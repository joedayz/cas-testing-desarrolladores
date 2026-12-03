package es.curso.ejercicios.m07;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * EJERCICIO 07-F (avanzado, reto) - Encuentra los defectos de la interfaz.
 *
 * La pantalla tiene al menos DOS defectos reales. No hace falta leer el codigo: se descubren usandola.
 *
 *  Paso 1. Exploracion manual (arranca la tienda: mvn -pl app spring-boot:run y abre http://localhost:8080).
 *          Prueba, como lo haria un usuario o un atacante:
 *            a) un login con la clave incorrecta;
 *            b) nombres de producto "raros": con comillas, con simbolos < y >, con etiquetas HTML;
 *            c) abrir las herramientas del navegador (F12) y observar la consola y la pestana de red.
 *  Paso 2. Cuando encuentres algo raro, intenta reproducirlo y anota los pasos exactos.
 *  Paso 3. Escribe una prueba de navegador por defecto que exprese el comportamiento CORRECTO (fallara hoy).
 *          Nombrala DEF-UI-nn. Usa esperas por condicion con un limite razonable de tiempo.
 *  Paso 4. Clasifica: gravedad (que dano puede hacer a un usuario o a la organizacion) y prioridad de correccion.
 *  Paso 5. Redacta el informe del mas grave con plantillas/plantilla-defecto.md.
 *
 * Los dos defectos son de naturaleza distinta: uno afecta a la SEGURIDAD de los datos del usuario y otro a la
 * USABILIDAD y a la propia automatizacion. Piensa que tipo de prueba habria que escribir en cada caso.
 *
 * Ejecutar:  mvn -pl ejercicios test -Dexcluded.groups=contenedores -Dtest=Ejercicio07F*
 */
@Disabled("Ejercicio 07-F: quita esta anotacion cuando empieces")
@Tag("defecto-conocido")
class Ejercicio07F_AuditoriaUiTest extends UiBase {

    @Test
    void hallazgo1() {
        // TODO: DEF-UI-01
    }

    @Test
    void hallazgo2() {
        // TODO: DEF-UI-02
    }
}
