package com.seguros.polizas.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.seguros.polizas.domain.EstadoRiesgo;
import com.seguros.polizas.domain.Riesgo;

public record RiesgoResponse(
        Long id,
        Long polizaId,
        String documentoArrendatario,
        String nombreArrendatario,
        String direccionInmueble,
        BigDecimal canonMensual,
        EstadoRiesgo estado,
        LocalDate fechaInclusion,
        LocalDate fechaCancelacion) {

    public static RiesgoResponse desde(Riesgo riesgo) {
        return new RiesgoResponse(
                riesgo.getId(),
                riesgo.getPoliza().getId(),
                riesgo.getDocumentoArrendatario(),
                riesgo.getNombreArrendatario(),
                riesgo.getDireccionInmueble(),
                riesgo.getCanonMensual(),
                riesgo.getEstado(),
                riesgo.getFechaInclusion(),
                riesgo.getFechaCancelacion());
    }
}
