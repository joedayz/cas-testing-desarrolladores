package es.curso.didactico;

import es.curso.tienda.dominio.TipoCliente;

/** Abstraccion minima de la regla de descuento, para poder probar la original y sus variantes defectuosas. */
@FunctionalInterface
public interface Descuento {
    int porcentaje(TipoCliente tipo, int unidades);
}
