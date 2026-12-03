package es.curso.ejercicios;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifica que el entorno compila y ejecuta pruebas. Debe pasar en la VM del alumno. */
class EntornoTest {
    @Test
    void elEntornoFunciona() {
        assertEquals(17, Runtime.version().feature() >= 17 ? 17 : 0);
    }
}
