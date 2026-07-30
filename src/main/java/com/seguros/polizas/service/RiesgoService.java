package com.seguros.polizas.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.seguros.polizas.domain.Poliza;
import com.seguros.polizas.domain.Riesgo;
import com.seguros.polizas.domain.exception.RecursoNoEncontradoException;
import com.seguros.polizas.domain.exception.ReglaNegocioException;
import com.seguros.polizas.repository.PolizaRepository;
import com.seguros.polizas.repository.RiesgoRepository;
import com.seguros.polizas.service.port.ServicioEdicionCore;
import com.seguros.polizas.service.port.TipoEventoCore;
import com.seguros.polizas.web.dto.CrearRiesgoRequest;
import com.seguros.polizas.web.dto.RiesgoResponse;

/** Casos de uso de riesgos. Todo cambio pasa por la póliza, que es la raíz del agregado. */
@Service
public class RiesgoService {

    private final PolizaRepository polizaRepository;
    private final RiesgoRepository riesgoRepository;
    private final ServicioEdicionCore servicioEdicionCore;

    public RiesgoService(PolizaRepository polizaRepository,
                         RiesgoRepository riesgoRepository,
                         ServicioEdicionCore servicioEdicionCore) {
        this.polizaRepository = polizaRepository;
        this.riesgoRepository = riesgoRepository;
        this.servicioEdicionCore = servicioEdicionCore;
    }

    /**
     * Agrega un riesgo a una póliza colectiva.
     *
     * <p>La restricción de tipo se valida aquí porque es una regla del recurso expuesto
     * («agregar riesgos» solo existe para colectivas); la cardinalidad y el recálculo de
     * canon y prima los resuelve el agregado.
     */
    @Transactional
    public RiesgoResponse agregarRiesgoAColectiva(Long polizaId, CrearRiesgoRequest request) {
        Poliza poliza = polizaRepository.findById(polizaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la póliza con id " + polizaId));

        if (!poliza.esColectiva()) {
            throw new ReglaNegocioException("Solo las pólizas colectivas admiten agregar riesgos; la póliza "
                    + poliza.getNumeroPoliza() + " es " + poliza.getTipo());
        }

        Riesgo riesgo = new Riesgo(
                request.documentoArrendatario(),
                request.nombreArrendatario(),
                request.direccionInmueble(),
                request.canonMensual());

        poliza.agregarRiesgo(riesgo);
        riesgoRepository.saveAndFlush(riesgo); // fuerza el INSERT para disponer del id generado

        servicioEdicionCore.registrarCambioEstado(TipoEventoCore.INCLUSION_RIESGO, poliza.getId());
        return RiesgoResponse.desde(riesgo);
    }

    /** Cancela un riesgo individual; la póliza reajusta su canon y su prima con los que siguen activos. */
    @Transactional
    public RiesgoResponse cancelar(Long riesgoId) {
        Riesgo riesgo = riesgoRepository.findById(riesgoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el riesgo con id " + riesgoId));

        Poliza poliza = riesgo.getPoliza();
        poliza.cancelarRiesgo(riesgo);

        servicioEdicionCore.registrarCambioEstado(TipoEventoCore.CANCELACION_RIESGO, poliza.getId());
        return RiesgoResponse.desde(riesgo);
    }
}
