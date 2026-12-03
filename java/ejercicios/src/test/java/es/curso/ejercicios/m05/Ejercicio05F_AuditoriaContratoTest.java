package es.curso.ejercicios.m05;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * EJERCICIO 05-F (avanzado, reto) - Auditoria del contrato: encuentra los defectos.
 *
 * La API tiene al menos 7 desviaciones respecto de contrato/openapi.yaml. Tu trabajo es encontrarlas.
 *
 *  Paso 1. Lee el contrato con atencion. Subraya cada afirmacion comprobable (codigos de estado, formato de
 *          errores, formato de importes, restricciones de campos).
 *  Paso 2. Sondea la aplicacion (curl, Postman o REST Assured). Para cada afirmacion, provoca el caso e
 *          intenta romperla: rutas inexistentes, metodos no previstos, tipos de contenido distintos, importes con
 *          muchos decimales, errores de seguridad.
 *          Arranca la tienda con:  mvn -pl app spring-boot:run   (ejemplo: curl -u ana:ana123 localhost:8080/api/nada)
 *  Paso 3. Por cada desviacion escribe una prueba que exprese el comportamiento CORRECTO segun el contrato
 *          (fallara hoy). Nombrala con DEF-API-nn y describe en el @DisplayName que dice el contrato.
 *  Paso 4. Clasifica cada hallazgo: defecto de la aplicacion, laguna del contrato o decision pendiente.
 *  Paso 5. Prioriza con severidad (impacto en el cliente) y escribe un informe con la plantilla
 *          plantillas/plantilla-defecto.md para los dos mas graves.
 *
 * El grupo "defecto-conocido" no se ejecuta por defecto. Para ejecutar tus pruebas:
 *   mvn -pl ejercicios test -Dexcluded.groups=ui,contenedores -Dtest=Ejercicio05F*
 *
 * Pista: no hace falta mirar el codigo; los defectos se encuentran observando el comportamiento.
 */
@Disabled("Ejercicio 05-F: quita esta anotacion cuando empieces")
@Tag("defecto-conocido")
class Ejercicio05F_AuditoriaContratoTest extends ApiBase {

    @Test
    void hallazgo1() {
        // TODO: DEF-API-01
    }
}
