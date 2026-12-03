package es.curso.tienda.servicio;

/** Quien realiza la operacion: usuario autenticado y si es administrador. */
public record Actor(String nombre, boolean admin) {
}
