package es.curso.didactico;

import es.curso.tienda.dominio.CalculadoraDescuento;
import es.curso.tienda.dominio.TipoCliente;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Variantes defectuosas ("mutantes") de la regla RN-01. Cada una contiene UN error realista.
 * Una buena bateria de pruebas debe pasar con la original y FALLAR con todas las variantes.
 * Material para el ejercicio "mata a los mutantes" del modulo 02.
 */
public final class DescuentosDefectuosos {

    private DescuentosDefectuosos() {
    }

    public static final Descuento ORIGINAL = CalculadoraDescuento::porcentaje;

    public static Map<String, Descuento> todos() {
        Map<String, Descuento> m = new LinkedHashMap<>();
        // Error de valor limite: 10 unidades no recibe descuento.
        m.put("M1 umbral medio exclusivo (> 10)", (t, u) -> base(t, u, 10, 50, true, false));
        // Error de valor limite: 50 unidades solo recibe el tramo medio.
        m.put("M2 umbral alto exclusivo (> 50)", (t, u) -> base(t, u, 10, 50, false, true));
        // El bonus premium se pierde en el tramo sin descuento por volumen.
        m.put("M3 premium sin bonus en tramo bajo", (t, u) -> {
            int b = CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, u);
            return (t == TipoCliente.PREMIUM && b > 0) ? b + 5 : b;
        });
        // Se acepta 0 unidades en lugar de rechazarlas.
        m.put("M4 acepta 0 unidades", (t, u) -> u == 0 ? 0 : CalculadoraDescuento.porcentaje(t, u));
        // Premium con 50 o mas unidades pierde el bonus.
        m.put("M5 premium sin bonus en tramo alto", (t, u) -> {
            int p = CalculadoraDescuento.porcentaje(t, u);
            return (t == TipoCliente.PREMIUM && u >= 50) ? 10 : p;
        });
        return m;
    }

    private static int base(TipoCliente t, int u, int medio, int alto, boolean medioExclusivo, boolean altoExclusivo) {
        if (u <= 0) {
            throw new IllegalArgumentException("unidades");
        }
        int b;
        if (altoExclusivo ? u > alto : u >= alto) {
            b = 10;
        } else if (medioExclusivo ? u > medio : u >= medio) {
            b = 5;
        } else {
            b = 0;
        }
        return Math.min(b + (t == TipoCliente.PREMIUM ? 5 : 0), 15);
    }
}
