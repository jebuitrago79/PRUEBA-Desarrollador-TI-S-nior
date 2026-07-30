package com.seguros.polizas.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.seguros.polizas.domain.EstadoPoliza;
import com.seguros.polizas.domain.Poliza;
import com.seguros.polizas.domain.TipoPoliza;
import com.seguros.polizas.domain.exception.RecursoNoEncontradoException;
import com.seguros.polizas.repository.PolizaRepository;
import com.seguros.polizas.service.port.ServicioEdicionCore;
import com.seguros.polizas.service.port.TipoEventoCore;
import com.seguros.polizas.web.dto.PolizaResponse;
import com.seguros.polizas.web.dto.RiesgoResponse;

/**
 * Orquesta los casos de uso de póliza: carga el agregado, delega la regla en el dominio,
 * notifica al CORE y devuelve la vista.
 *
 * <p>No hay llamadas explícitas a {@code save()} en las operaciones de escritura: la entidad
 * está gestionada dentro de la transacción y Hibernate persiste los cambios en el commit.
 *
 * <p>El registro en el CORE ocurre dentro de la transacción a propósito. Si el CORE rechaza
 * o no responde, la excepción propaga, la transacción revierte y la plataforma no queda con
 * un estado que el sistema de registro nunca aceptó.
 */
@Service
public class PolizaService {

    private final PolizaRepository polizaRepository;
    private final ServicioEdicionCore servicioEdicionCore;
    private final BigDecimal ipcPorDefecto;

    public PolizaService(PolizaRepository polizaRepository,
                         ServicioEdicionCore servicioEdicionCore,
                         @Value("${app.renovacion.ipc-por-defecto}") BigDecimal ipcPorDefecto) {
        this.polizaRepository = polizaRepository;
        this.servicioEdicionCore = servicioEdicionCore;
        this.ipcPorDefecto = ipcPorDefecto;
    }

    /** Lista pólizas filtrando por tipo y estado; ambos filtros son opcionales. */
    @Transactional(readOnly = true)
    public List<PolizaResponse> listar(TipoPoliza tipo, EstadoPoliza estado) {
        return polizaRepository.buscarPorTipoYEstado(tipo, estado).stream()
                .map(PolizaResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RiesgoResponse> consultarRiesgos(Long polizaId) {
        return obtener(polizaId).getRiesgos().stream()
                .map(RiesgoResponse::desde)
                .toList();
    }

    /**
     * Renueva la póliza por el mismo periodo de vigencia ajustando el canon con el IPC.
     *
     * @param ipcSolicitado IPC en fracción; si es nulo se usa el configurado
     */
    @Transactional
    public PolizaResponse renovar(Long polizaId, BigDecimal ipcSolicitado) {
        Poliza poliza = obtener(polizaId);
        poliza.renovar(ipcSolicitado != null ? ipcSolicitado : ipcPorDefecto);
        servicioEdicionCore.registrarCambioEstado(TipoEventoCore.RENOVACION_POLIZA, poliza.getId());
        return PolizaResponse.desde(poliza);
    }

    /** Cancela la póliza y, en cascada, todos sus riesgos activos. */
    @Transactional
    public PolizaResponse cancelar(Long polizaId) {
        Poliza poliza = obtener(polizaId);
        poliza.cancelar();
        servicioEdicionCore.registrarCambioEstado(TipoEventoCore.CANCELACION_POLIZA, poliza.getId());
        return PolizaResponse.desde(poliza);
    }

    private Poliza obtener(Long polizaId) {
        return polizaRepository.findById(polizaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la póliza con id " + polizaId));
    }
}
