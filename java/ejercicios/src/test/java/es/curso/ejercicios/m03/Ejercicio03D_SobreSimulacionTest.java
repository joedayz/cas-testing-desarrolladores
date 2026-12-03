package es.curso.ejercicios.m03;

import es.curso.didactico.CobradorCorrecto;
import es.curso.didactico.CobradorDePedidos;
import es.curso.didactico.CobradorDefectuoso;
import es.curso.tienda.dominio.Pedido;
import es.curso.tienda.servicio.Notificador;
import es.curso.tienda.servicio.PagoRechazadoException;
import es.curso.tienda.servicio.PasarelaPago;
import es.curso.tienda.servicio.ResultadoPago;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * EJERCICIO 03-D (avanzado) - Detecta la sobre-simulacion.
 *
 * Tienes dos implementaciones de "cobrar un pedido": CobradorCorrecto y CobradorDefectuoso.
 * La segunda tiene DOS defectos de negocio (lee su Javadoc solo DESPUES de resolver el paso 2).
 *
 *  Paso 1. Ejecuta la prueba "malaPrueba" contra las dos implementaciones. Pasa con las dos.
 *  Paso 2. Explica por que. Lista al menos 3 "olores" de la prueba (pista: mock de la entidad, excepcion
 *          tragada, solo se verifican llamadas).
 *  Paso 3. Escribe "buenaPrueba": usa un Pedido REAL, comprueba el ESTADO resultante y el efecto
 *          observable de RN-04 (rechazo -> sigue CREADO) y RN-05 (fallo al notificar -> sigue PAGADO).
 *          Debe PASAR con CobradorCorrecto y FALLAR con CobradorDefectuoso.
 *  Paso 4. Reflexiona: ?cuantos mocks usa tu buenaPrueba? ?por que sigue siendo valida si se refactoriza el cobrador?
 */
@Disabled("Ejercicio 03-D: quita esta anotacion cuando empieces")
class Ejercicio03D_SobreSimulacionTest {

    private static final BiFunction<PasarelaPago, Notificador, CobradorDePedidos> CORRECTO = CobradorCorrecto::new;
    private static final BiFunction<PasarelaPago, Notificador, CobradorDePedidos> DEFECTUOSO = CobradorDefectuoso::new;

    /** ANTI-EJEMPLO. Dado. No lo modifiques. */
    static void malaPrueba(BiFunction<PasarelaPago, Notificador, CobradorDePedidos> fabrica) {
        PasarelaPago pasarela = mock(PasarelaPago.class);
        Notificador notificador = mock(Notificador.class);
        Pedido pedido = mock(Pedido.class);
        when(pedido.getId()).thenReturn(1L);
        when(pedido.getTotal()).thenReturn(BigDecimal.TEN);
        when(pasarela.cobrar(1L, BigDecimal.TEN)).thenReturn(ResultadoPago.RECHAZADO);
        try {
            fabrica.apply(pasarela, notificador).cobrar(pedido);
        } catch (PagoRechazadoException e) {
            // ignorada
        }
        verify(pasarela).cobrar(1L, BigDecimal.TEN);
    }

    /** TODO: tu version basada en comportamiento. */
    static void buenaPrueba(BiFunction<PasarelaPago, Notificador, CobradorDePedidos> fabrica) {
    }

    @Test
    void laMalaPruebaPasaConAmbas() {
        assertDoesNotThrow(() -> malaPrueba(CORRECTO));
        assertDoesNotThrow(() -> malaPrueba(DEFECTUOSO));
    }

    @Test
    void laBuenaPruebaPasaConLaCorrectaYDetectaLaDefectuosa() {
        assertDoesNotThrow(() -> buenaPrueba(CORRECTO));
        org.junit.jupiter.api.Assertions.assertThrows(AssertionError.class, () -> buenaPrueba(DEFECTUOSO),
                "Tu buenaPrueba no detecta los defectos de CobradorDefectuoso");
    }
}
