package com.seguros.polizas.infrastructure.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.seguros.polizas.domain.exception.IntegracionCoreException;
import com.seguros.polizas.service.port.ServicioEdicionCore;
import com.seguros.polizas.service.port.TipoEventoCore;

/**
 * Adaptador REST del puerto {@link ServicioEdicionCore}. En este módulo apunta al mock local;
 * en producción apuntaría al endpoint publicado por la capa media en WebLogic, sin que
 * los servicios de negocio se enteren del cambio.
 */
@Component
public class CoreEdicionRestAdapter implements ServicioEdicionCore {

    private static final Logger log = LoggerFactory.getLogger(CoreEdicionRestAdapter.class);

    private final RestClient restClient;
    private final String urlServicioEdicion;

    public CoreEdicionRestAdapter(RestClient coreRestClient,
                                  @Value("${app.core.mock-url}") String urlServicioEdicion) {
        this.restClient = coreRestClient;
        this.urlServicioEdicion = urlServicioEdicion;
    }

    @Override
    public void registrarCambioEstado(TipoEventoCore evento, Long polizaId) {
        try {
            restClient.post()
                    .uri(urlServicioEdicion)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new EventoCorePayload(evento.name(), polizaId))
                    .retrieve()
                    .toBodilessEntity();

            log.info("Evento {} registrado en el CORE para la póliza {}", evento, polizaId);

        } catch (RestClientException ex) {
            log.error("Fallo al registrar el evento {} de la póliza {} en el CORE", evento, polizaId, ex);
            throw new IntegracionCoreException(
                    "El CORE no confirmó el evento " + evento + " de la póliza " + polizaId, ex);
        }
    }

    /** Contrato del servicio de edición: {"evento": "...", "polizaId": 555}. */
    record EventoCorePayload(String evento, Long polizaId) {
    }
}
