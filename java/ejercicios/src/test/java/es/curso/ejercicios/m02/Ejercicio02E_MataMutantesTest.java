package es.curso.ejercicios.m02;

import es.curso.didactico.Descuento;
import es.curso.didactico.DescuentosDefectuosos;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * EJERCICIO 02-E (extra, reto) - Mata a los mutantes.
 *
 * DescuentosDefectuosos contiene 5 variantes de la regla RN-01, cada una con UN error realista.
 * Completa verificar(...) con el MENOR numero de aserciones que:
 *   - pase con la implementacion ORIGINAL, y
 *   - FALLE con cada una de las 5 variantes.
 * Reto: consigue matarlas a todas con 8 aserciones o menos.
 * Leccion: no importa cuantas pruebas tienes, sino si detectan cambios de comportamiento.
 */
@Disabled("Ejercicio 02-E: quita esta anotacion cuando empieces")
class Ejercicio02E_MataMutantesTest {

    static void verificar(Descuento d) {
        // TODO: escribe aqui tus aserciones, por ejemplo
        // assertEquals(5, d.porcentaje(TipoCliente.ESTANDAR, 10));
    }

    // --- NO MODIFICAR: comprobador automatico ---

    @Test
    void laBateriaPasaConLaOriginal() {
        assertDoesNotThrow(() -> verificar(DescuentosDefectuosos.ORIGINAL));
    }

    static Stream<Arguments> mutantes() {
        return DescuentosDefectuosos.todos().entrySet().stream()
                .map(e -> Arguments.of(e.getKey(), e.getValue()));
    }

    @ParameterizedTest(name = "debe detectar: {0}")
    @MethodSource("mutantes")
    void laBateriaDetectaCadaMutante(String nombre, Descuento mutante) {
        assertThrows(AssertionError.class, () -> verificar(mutante),
                "La bateria NO detecto el mutante: " + nombre);
    }
}
