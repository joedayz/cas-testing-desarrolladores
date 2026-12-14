package es.curso.ejercicios.m03.resueltos;


import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import es.curso.ejercicios.resueltos.PromocionNavidadTestable;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Solucion 03-E (extra): el reloj se inyecta; la prueba es determinista en cualquier fecha de ejecucion. */
class PromocionNavidadTest {

    @ParameterizedTest(name = "{0} -> {1} puntos extra")
    @CsvSource({
            "2026-11-30, 0", "2026-12-01, 5", "2026-12-15, 5", "2026-12-24, 5",
            "2026-12-25, 0", "2027-01-01, 0", "2026-06-15, 0"
    })
    void puntosExtraSegunLaFecha(LocalDate fecha, int esperado) {
        Clock fijo = Clock.fixed(fecha.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        assertEquals(esperado, new PromocionNavidadTestable(fijo).puntosExtra());
    }
}
