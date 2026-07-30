package com.seguros.polizas.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.seguros.polizas.domain.exception.ReglaNegocioException;

/**
 * Pruebas de las reglas de negocio del enunciado. Son unitarias puras: no levantan
 * contexto de Spring ni base de datos, porque las reglas viven en el dominio y el dominio
 * no depende de infraestructura.
 */
class PolizaTest {

    private static final BigDecimal IPC = new BigDecimal("0.0532");

    @Test
    @DisplayName("Renovar ajusta canon y prima por IPC y deja la póliza en estado RENOVADA")
    void renovarAplicaIpc() {
        Poliza poliza = polizaIndividualConRiesgo(new BigDecimal("1800000.00"));

        poliza.renovar(IPC);

        assertEquals(EstadoPoliza.RENOVADA, poliza.getEstado());
        assertEquals(new BigDecimal("1895760.00"), poliza.getCanonMensual());
        assertEquals(new BigDecimal("22749120.00"), poliza.getPrima());
        assertEquals(1, poliza.getNumeroRenovaciones());
    }

    @Test
    @DisplayName("Renovar extiende la vigencia por el mismo periodo inicial")
    void renovarExtiendeVigencia() {
        Poliza poliza = polizaIndividualConRiesgo(new BigDecimal("1800000.00"));

        poliza.renovar(IPC);

        assertEquals(LocalDate.of(2027, 1, 1), poliza.getVigenciaInicio());
        assertEquals(LocalDate.of(2028, 1, 1), poliza.getVigenciaFin());
    }

    @Test
    @DisplayName("No se puede renovar una póliza cancelada")
    void noRenuevaPolizaCancelada() {
        Poliza poliza = polizaIndividualConRiesgo(new BigDecimal("1800000.00"));
        poliza.cancelar();

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class, () -> poliza.renovar(IPC));

        assertTrue(error.getMessage().contains("CANCELADA"));
    }

    @Test
    @DisplayName("Cancelar la póliza cancela todos sus riesgos")
    void cancelarPolizaCancelaSusRiesgos() {
        Poliza poliza = new Poliza("POL-COL-9001", TipoPoliza.COLECTIVA, LocalDate.of(2026, 1, 1), 12);
        poliza.agregarRiesgo(riesgo(new BigDecimal("900000.00")));
        poliza.agregarRiesgo(riesgo(new BigDecimal("1100000.00")));

        poliza.cancelar();

        assertEquals(EstadoPoliza.CANCELADA, poliza.getEstado());
        assertEquals(0, poliza.contarRiesgosActivos());
        assertTrue(poliza.getRiesgos().stream().allMatch(r -> r.getEstado() == EstadoRiesgo.CANCELADO));
    }

    @Test
    @DisplayName("Una póliza individual solo admite un riesgo")
    void individualSoloAdmiteUnRiesgo() {
        Poliza poliza = polizaIndividualConRiesgo(new BigDecimal("1800000.00"));

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> poliza.agregarRiesgo(riesgo(new BigDecimal("500000.00"))));

        assertTrue(error.getMessage().contains("máximo 1"));
    }

    @Test
    @DisplayName("Cancelar un riesgo reajusta el canon y la prima de la póliza")
    void cancelarRiesgoReajustaCanonYPrima() {
        Poliza poliza = new Poliza("POL-COL-9002", TipoPoliza.COLECTIVA, LocalDate.of(2026, 1, 1), 12);
        Riesgo primero = riesgo(new BigDecimal("900000.00"));
        poliza.agregarRiesgo(primero);
        poliza.agregarRiesgo(riesgo(new BigDecimal("1100000.00")));
        assertEquals(new BigDecimal("2000000.00"), poliza.getCanonMensual());

        poliza.cancelarRiesgo(primero);

        assertEquals(new BigDecimal("1100000.00"), poliza.getCanonMensual());
        assertEquals(new BigDecimal("13200000.00"), poliza.getPrima());
        assertEquals(1, poliza.contarRiesgosActivos());
    }

    @Test
    @DisplayName("No se pueden agregar riesgos a una póliza cancelada")
    void noAgregaRiesgosAPolizaCancelada() {
        Poliza poliza = new Poliza("POL-COL-9003", TipoPoliza.COLECTIVA, LocalDate.of(2026, 1, 1), 12);
        poliza.agregarRiesgo(riesgo(new BigDecimal("900000.00")));
        poliza.cancelar();

        assertThrows(ReglaNegocioException.class, () -> poliza.agregarRiesgo(riesgo(new BigDecimal("700000.00"))));
    }

    private Poliza polizaIndividualConRiesgo(BigDecimal canon) {
        Poliza poliza = new Poliza("POL-IND-9000", TipoPoliza.INDIVIDUAL, LocalDate.of(2026, 1, 1), 12);
        poliza.agregarRiesgo(riesgo(canon));
        return poliza;
    }

    private Riesgo riesgo(BigDecimal canon) {
        return new Riesgo("1020304050", "Arrendatario de prueba", "Calle 45 # 12-30", canon);
    }
}
