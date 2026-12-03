package es.curso.ejercicios.m03;

import es.curso.tienda.dominio.PedidoRepository;
import es.curso.tienda.servicio.Notificador;
import es.curso.tienda.servicio.PasarelaPago;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * EJERCICIO 03-B (intermedio) - Simular fallos: lo que mas valor aporta al simular.
 *
 * Reutiliza la preparacion del ejercicio 03-A y cubre estos escenarios:
 *  1. RN-04: la pasarela lanza PasarelaNoDisponibleException (thenThrow). El pedido sigue CREADO y no se notifica.
 *  2. RN-05: el notificador lanza RuntimeException (doThrow...when). El pago SE MANTIENE (estado PAGADO).
 *  3. RN-06: otro usuario (luis) intenta pagar el pedido de ana. AccesoDenegadoException y NO se llama a la pasarela.
 *  4. Pedido inexistente: PedidoNoEncontradoException y no se cobra nada.
 *  5. ArgumentCaptor: comprueba que a la pasarela se le cobra EXACTAMENTE el total (44,00).
 *  6. crear(...): captura el Pedido que se guarda y comprueba descuento, envio y total
 *     (12 unidades a 20,00, PREMIUM, 0,8 kg, NACIONAL -> descuento 24,00, envio 0,00, total 216,00).
 *
 * Observa: con MockitoExtension un stub que no se usa hace fallar la prueba (strict stubs). Es una ayuda, no un error.
 */
@Disabled("Ejercicio 03-B: quita esta anotacion cuando empieces")
@ExtendWith(MockitoExtension.class)
class Ejercicio03B_EscenariosDeFalloTest {

    @Mock PedidoRepository repositorio;
    @Mock PasarelaPago pasarela;
    @Mock Notificador notificador;

    @Test
    void pasarelaNoDisponible() {
        // TODO
    }

    @Test
    void falloAlNotificarNoDeshaceElPago() {
        // TODO
    }

    @Test
    void otroUsuarioNoPuedePagar() {
        // TODO
    }

    @Test
    void pedidoInexistente() {
        // TODO
    }

    @Test
    void seCobraElTotalExacto() {
        // TODO: ArgumentCaptor<BigDecimal>
    }

    @Test
    void crearAplicaLasReglas() {
        // TODO: ArgumentCaptor<Pedido>
    }
}
