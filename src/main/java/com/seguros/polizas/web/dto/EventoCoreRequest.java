package com.seguros.polizas.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Cuerpo que recibe el mock del CORE: {"evento": "ACTUALIZACION", "polizaId": 555}. */
public record EventoCoreRequest(

        @NotBlank(message = "El campo 'evento' es obligatorio")
        String evento,

        @NotNull(message = "El campo 'polizaId' es obligatorio")
        Long polizaId) {
}
