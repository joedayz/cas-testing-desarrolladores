package es.curso.tienda.servicio;

import es.curso.tienda.dominio.TipoCliente;
import es.curso.tienda.dominio.Zona;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record SolicitudPedido(
        @NotBlank String producto,
        @Min(1) int unidades,
        @NotNull @DecimalMin("0.01") BigDecimal precioUnitario,
        @DecimalMin(value = "0.01") @Max(30) double pesoKg,
        @NotNull Zona zona,
        boolean express,
        @NotNull TipoCliente tipoCliente) {
}
