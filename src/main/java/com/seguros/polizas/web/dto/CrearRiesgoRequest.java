package com.seguros.polizas.web.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos del inmueble y del arrendatario que se incorporan a una póliza colectiva. */
public record CrearRiesgoRequest(

        @NotBlank(message = "El documento del arrendatario es obligatorio")
        @Size(max = 20, message = "El documento no puede superar 20 caracteres")
        String documentoArrendatario,

        @NotBlank(message = "El nombre del arrendatario es obligatorio")
        @Size(max = 120, message = "El nombre no puede superar 120 caracteres")
        String nombreArrendatario,

        @NotBlank(message = "La dirección del inmueble es obligatoria")
        @Size(max = 200, message = "La dirección no puede superar 200 caracteres")
        String direccionInmueble,

        @NotNull(message = "El canon mensual es obligatorio")
        @DecimalMin(value = "1.00", message = "El canon mensual debe ser mayor que cero")
        BigDecimal canonMensual) {
}
