package com.seguros.polizas.web.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

/**
 * Cuerpo opcional de la renovación. Si no se envía, o si {@code ipc} viene nulo, se aplica
 * el IPC configurado en {@code app.renovacion.ipc-por-defecto}.
 */
public record RenovarPolizaRequest(

        @DecimalMin(value = "0.0", message = "El IPC no puede ser negativo")
        @DecimalMax(value = "1.0", message = "El IPC se expresa en fracción: 0.0532 equivale a 5,32 %")
        BigDecimal ipc) {
}
