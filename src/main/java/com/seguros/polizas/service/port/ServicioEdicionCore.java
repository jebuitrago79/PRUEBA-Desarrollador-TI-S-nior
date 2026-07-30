package com.seguros.polizas.service.port;

/**
 * Puerto de salida hacia el servicio agnóstico de edición que mantiene actualizado
 * el CORE de seguros (expuesto en producción a través de la capa media en WebLogic).
 *
 * <p>El dominio y los servicios dependen de esta interfaz, no del protocolo. Cambiar
 * de REST a SOAP, o del mock al WebLogic real, es reemplazar el adaptador.
 */
public interface ServicioEdicionCore {

    /**
     * Registra en el CORE una operación que modificó el estado de una póliza o de sus riesgos.
     *
     * @throws com.seguros.polizas.domain.exception.IntegracionCoreException si el CORE no confirma la operación
     */
    void registrarCambioEstado(TipoEventoCore evento, Long polizaId);
}
