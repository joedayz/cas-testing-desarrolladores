package es.curso.ejercicios.resueltos;

import java.time.Clock;
import java.time.LocalDate;

/** Solucion 03-E: la dependencia del reloj se inyecta, asi la prueba controla "hoy". */
public class PromocionNavidadTestable {

    private final Clock reloj;

    public PromocionNavidadTestable(Clock reloj) {
        this.reloj = reloj;
    }

    /** Constructor de produccion: usa el reloj del sistema. */
    public PromocionNavidadTestable() {
        this(Clock.systemDefaultZone());
    }

    public int puntosExtra() {
        LocalDate hoy = LocalDate.now(reloj);
        boolean diciembre = hoy.getMonthValue() == 12;
        return diciembre && hoy.getDayOfMonth() <= 24 ? 5 : 0;
    }
}
