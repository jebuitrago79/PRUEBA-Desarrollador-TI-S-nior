package com.seguros.polizas.web;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.seguros.polizas.web.dto.EventoCoreRequest;

import jakarta.validation.Valid;

/**
 * Mock del servicio de edición del CORE exigido por el enunciado. Su único propósito es
 * dejar en logs que la operación se intentó enviar; no persiste nada.
 *
 * <p>Vive fuera de {@code /api/v1} porque no forma parte del contrato público de la
 * plataforma: simula un sistema externo.
 */
@RestController
@RequestMapping("/core-mock")
public class CoreMockController {

    private static final Logger log = LoggerFactory.getLogger(CoreMockController.class);

    @PostMapping("/evento")
    public Map<String, Object> recibirEvento(@Valid @RequestBody EventoCoreRequest request) {
        log.info("[CORE-MOCK] Operación recibida en el servicio de edición | evento={} polizaId={}",
                request.evento(), request.polizaId());
        return Map.of(
                "recibido", true,
                "evento", request.evento(),
                "polizaId", request.polizaId());
    }
}
