package es.curso.ejercicios.m02;

import es.curso.didactico.legado.PuntosFidelidadLegado;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * EJERCICIO 02-D (avanzado) - Rescatar codigo heredado: PuntosFidelidadLegado.
 *
 * Situacion real: llega la incidencia INC-212 ("con exactamente 500 EUR no se aplica el bonus").
 * El codigo no tiene pruebas, esta mal estructurado y nadie quiere tocarlo.
 *
 *  Paso 1. CARACTERIZACION: sin leer la especificacion, escribe pruebas que fijen lo que el codigo
 *          hace HOY (usa valores limite). Si una prueba falla, corrige la EXPECTATIVA, no el codigo.
 *  Paso 2. REPRODUCCION: escribe una prueba basada en la ESPECIFICACION (Javadoc) que falle por el defecto.
 *  Paso 3. CORRECCION: arregla el defecto con el cambio minimo. La prueba del paso 2 debe pasar.
 *  Paso 4. REFACTOR: simplifica el metodo (guard clauses, constantes con nombre, Math.min).
 *          Las pruebas del paso 1 deben seguir en verde.
 *  Paso 5. Entrega: tabla con 3 columnas -> caso / valor antes / valor despues, y que prueba lo cubre.
 *
 * Crea tu clase corregida en este mismo paquete de pruebas (o en src/main si lo prefieres).
 */
@Disabled("Ejercicio 02-D: quita esta anotacion cuando empieces")
class Ejercicio02D_PuntosFidelidadTest {

    private final PuntosFidelidadLegado legado = new PuntosFidelidadLegado();

    @Test
    void caracterizacion() {
        // TODO
    }

    @Test
    void reproduceInc212() {
        // TODO
    }
}
