package es.curso.ejercicios.m05;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * EJERCICIO 05-C (intermedio) - Autenticacion, autorizacion y operaciones no permitidas.
 *
 * Tres preguntas distintas, tres tipos de prueba:
 *   Autenticacion: ?quien eres?      -> 401
 *   Autorizacion por rol: ?puedes?   -> 403
 *   Autorizacion por recurso: ?es tuyo? -> 403 ACCESO_DENEGADO (RN-06)
 *
 *  1. Sin credenciales, los 7 endpoints protegidos responden 401 (tabla con @CsvSource: metodo y ruta).
 *  2. Clave incorrecta y usuario inexistente: 401.
 *  3. Ana no puede enviar ni entregar (403); el admin si puede enviar un pedido PAGADO.
 *  4. Luis no puede obtener, pagar ni cancelar el pedido de ana (403 ACCESO_DENEGADO) y el pedido de ana NO cambia.
 *  5. El admin puede ver el pedido de cualquiera. El listado de luis no contiene pedidos de ana.
 *  6. Asignacion masiva: envia en el cuerpo "cliente":"admin", "descuento":99, "estado":"PAGADO", "total":0.01.
 *     Todos deben ignorarse (cliente=ana, estado=CREADO, descuento 0,00, total 44,00).
 *  7. Datos hostiles: un producto con SQL ('; DROP TABLE pedidos; --) y HTML (<script>) se guarda tal cual
 *     y la API sigue funcionando.
 *
 * Pregunta: por que es peligroso que la API acepte el campo "cliente" del cuerpo?
 */
@Disabled("Ejercicio 05-C: quita esta anotacion cuando empieces")
class Ejercicio05C_SeguridadApiTest extends ApiBase {

    @Test
    void sinCredenciales() {
        // TODO
    }

    @Test
    void autorizacionPorRol() {
        // TODO
    }

    @Test
    void autorizacionPorPropiedadDelRecurso() {
        // TODO
    }

    @Test
    void asignacionMasivaIgnorada() {
        // TODO
    }
}
