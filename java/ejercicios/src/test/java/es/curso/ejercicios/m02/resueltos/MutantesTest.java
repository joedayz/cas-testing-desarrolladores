package es.curso.ejercicios.m02.resueltos;

import es.curso.didactico.Descuento;
import es.curso.didactico.DescuentosDefectuosos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static es.curso.tienda.dominio.TipoCliente.ESTANDAR;
import static es.curso.tienda.dominio.TipoCliente.PREMIUM;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Solucion 02-E (extra): una bateria que pasa con la original y mata a todas las variantes defectuosas. */
class MutantesTest {

    /** Aqui estan las comprobaciones del alumno: 8 aserciones bien elegidas bastan. */
    static void verificar(Descuento d) {
        assertEquals(0, d.porcentaje(ESTANDAR, 9));
        assertEquals(5, d.porcentaje(ESTANDAR, 10));
        assertEquals(5, d.porcentaje(ESTANDAR, 49));
        assertEquals(10, d.porcentaje(ESTANDAR, 50));
        assertEquals(5, d.porcentaje(PREMIUM, 1));
        assertEquals(10, d.porcentaje(PREMIUM, 10));
        assertEquals(15, d.porcentaje(PREMIUM, 50));
        assertThrows(IllegalArgumentException.class, () -> d.porcentaje(ESTANDAR, 0));
    }

    @Test
    void laBateriaPasaConLaImplementacionOriginal() {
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
