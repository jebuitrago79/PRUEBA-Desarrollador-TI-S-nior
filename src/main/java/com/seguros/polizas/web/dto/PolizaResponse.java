package com.seguros.polizas.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.seguros.polizas.domain.EstadoPoliza;
import com.seguros.polizas.domain.Poliza;
import com.seguros.polizas.domain.TipoPoliza;

/**
 * Vista de una póliza para el front. No expone la colección de riesgos: el listado de
 * cartera de una inmobiliaria devolvería cientos de riesgos que nadie pidió. Para eso
 * está {@code GET /polizas/{id}/riesgos}.
 */
public record PolizaResponse(
        Long id,
        String numeroPoliza,
        TipoPoliza tipo,
        EstadoPoliza estado,
        LocalDate vigenciaInicio,
        LocalDate vigenciaFin,
        int mesesVigencia,
        BigDecimal canonMensual,
        BigDecimal prima,
        int numeroRenovaciones) {

    public static PolizaResponse desde(Poliza poliza) {
        return new PolizaResponse(
                poliza.getId(),
                poliza.getNumeroPoliza(),
                poliza.getTipo(),
                poliza.getEstado(),
                poliza.getVigenciaInicio(),
                poliza.getVigenciaFin(),
                poliza.getMesesVigencia(),
                poliza.getCanonMensual(),
                poliza.getPrima(),
                poliza.getNumeroRenovaciones());
    }
}
