package es.curso.tienda.web;

import es.curso.tienda.dominio.EstadoInvalidoException;
import es.curso.tienda.servicio.AccesoDenegadoException;
import es.curso.tienda.servicio.PagoRechazadoException;
import es.curso.tienda.servicio.PasarelaNoDisponibleException;
import es.curso.tienda.servicio.PedidoNoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Contrato de errores: siempre {"codigo": "...", "mensaje": "..."}. */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(PedidoNoEncontradoException.class)
    ResponseEntity<ApiError> noEncontrado(PedidoNoEncontradoException e) {
        return respuesta(HttpStatus.NOT_FOUND, "PEDIDO_NO_ENCONTRADO", e.getMessage());
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    ResponseEntity<ApiError> prohibido(AccesoDenegadoException e) {
        return respuesta(HttpStatus.FORBIDDEN, "ACCESO_DENEGADO", e.getMessage());
    }

    @ExceptionHandler(EstadoInvalidoException.class)
    ResponseEntity<ApiError> estado(EstadoInvalidoException e) {
        return respuesta(HttpStatus.CONFLICT, "ESTADO_INVALIDO", e.getMessage());
    }

    @ExceptionHandler(PagoRechazadoException.class)
    ResponseEntity<ApiError> rechazado(PagoRechazadoException e) {
        return respuesta(HttpStatus.PAYMENT_REQUIRED, "PAGO_RECHAZADO", e.getMessage());
    }

    @ExceptionHandler(PasarelaNoDisponibleException.class)
    ResponseEntity<ApiError> pasarela(PasarelaNoDisponibleException e) {
        return respuesta(HttpStatus.SERVICE_UNAVAILABLE, "PASARELA_NO_DISPONIBLE", e.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class, IllegalArgumentException.class})
    ResponseEntity<ApiError> invalido(Exception e) {
        return respuesta(HttpStatus.BAD_REQUEST, "SOLICITUD_INVALIDA", "La solicitud no es valida");
    }

    private static ResponseEntity<ApiError> respuesta(HttpStatus estado, String codigo, String mensaje) {
        return ResponseEntity.status(estado).body(new ApiError(codigo, mensaje));
    }
}
