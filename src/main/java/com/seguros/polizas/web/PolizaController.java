package com.seguros.polizas.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.seguros.polizas.domain.EstadoPoliza;
import com.seguros.polizas.domain.TipoPoliza;
import com.seguros.polizas.service.PolizaService;
import com.seguros.polizas.service.RiesgoService;
import com.seguros.polizas.web.dto.CrearRiesgoRequest;
import com.seguros.polizas.web.dto.PolizaResponse;
import com.seguros.polizas.web.dto.RenovarPolizaRequest;
import com.seguros.polizas.web.dto.RiesgoResponse;

import jakarta.validation.Valid;

/**
 * Recursos de póliza. La versión va en la ruta ({@code /api/v1}) para que sea visible en logs,
 * tableros y configuraciones sin tener que inspeccionar cabeceras.
 */
@RestController
@RequestMapping("/api/v1/polizas")
public class PolizaController {

    private final PolizaService polizaService;
    private final RiesgoService riesgoService;

    public PolizaController(PolizaService polizaService, RiesgoService riesgoService) {
        this.polizaService = polizaService;
        this.riesgoService = riesgoService;
    }

    /** GET /api/v1/polizas?tipo=COLECTIVA&estado=VIGENTE — ambos filtros opcionales. */
    @GetMapping
    public List<PolizaResponse> listar(@RequestParam(required = false) TipoPoliza tipo,
                                       @RequestParam(required = false) EstadoPoliza estado) {
        return polizaService.listar(tipo, estado);
    }

    @GetMapping("/{id}/riesgos")
    public List<RiesgoResponse> consultarRiesgos(@PathVariable Long id) {
        return polizaService.consultarRiesgos(id);
    }

    /** Cuerpo opcional: {"ipc": 0.06}. Sin cuerpo se aplica el IPC configurado. */
    @PostMapping("/{id}/renovar")
    public PolizaResponse renovar(@PathVariable Long id,
                                  @RequestBody(required = false) @Valid RenovarPolizaRequest request) {
        return polizaService.renovar(id, request != null ? request.ipc() : null);
    }

    @PostMapping("/{id}/cancelar")
    public PolizaResponse cancelar(@PathVariable Long id) {
        return polizaService.cancelar(id);
    }

    /** Solo para pólizas colectivas. */
    @PostMapping("/{id}/riesgos")
    @ResponseStatus(HttpStatus.CREATED)
    public RiesgoResponse agregarRiesgo(@PathVariable Long id,
                                        @Valid @RequestBody CrearRiesgoRequest request) {
        return riesgoService.agregarRiesgoAColectiva(id, request);
    }
}
