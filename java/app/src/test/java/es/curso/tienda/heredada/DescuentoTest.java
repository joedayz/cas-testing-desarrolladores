package es.curso.tienda.heredada;

import es.curso.tienda.dominio.CalculadoraDescuento;
import es.curso.tienda.dominio.TipoCliente;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * SUITE HEREDADA del proyecto (escrita "para subir la cobertura").
 * Ejecuta muchas lineas, pero comprueba muy poco. Es el material del modulo 08: NO es un ejemplo a seguir.
 */
class DescuentoTest {

    @Test
    void test1() {
        CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, 5);
        CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, 10);
        CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, 50);
        CalculadoraDescuento.porcentaje(TipoCliente.PREMIUM, 5);
        CalculadoraDescuento.porcentaje(TipoCliente.PREMIUM, 10);
        CalculadoraDescuento.porcentaje(TipoCliente.PREMIUM, 50);
    }

    @Test
    void test2() {
        Integer resultado = CalculadoraDescuento.porcentaje(TipoCliente.PREMIUM, 20);
        assertNotNull(resultado);
    }

    @Test
    void test3() {
        int porcentaje = CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, 60);
        System.out.println("descuento: " + porcentaje);
        assertTrue(true);
    }

    @Test
    void testDescuentoDiez() {
        int porcentaje = CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, 60);
        assertTrue(porcentaje >= 0);
    }

    @Test
    void testDescuentoDiezBis() {
        int porcentaje = CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, 60);
        assertTrue(porcentaje >= 0);
    }

    @Test
    void testDescuentoDiezTer() {
        int porcentaje = CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, 60);
        assertTrue(porcentaje >= 0);
    }

    @Test
    void testImporte() {
        BigDecimal subtotal = new BigDecimal("200.00");
        int unidades = 10;
        BigDecimal importe = CalculadoraDescuento.importe(TipoCliente.ESTANDAR, unidades, subtotal);
        // el "esperado" repite la formula de produccion
        BigDecimal esperado = subtotal.multiply(BigDecimal.valueOf(CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, unidades)))
                .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
        assertTrue(importe.compareTo(esperado) == 0);
    }

    @Test
    void testInvalidas() {
        try {
            CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, 0);
        } catch (IllegalArgumentException e) {
            // ok
        }
        try {
            CalculadoraDescuento.porcentaje(null, 5);
        } catch (Exception e) {
            // ok
        }
    }

    @Disabled
    @Test
    void testLimitesPendiente() {
        // TODO: probar los limites 9/10 y 49/50
    }
}
