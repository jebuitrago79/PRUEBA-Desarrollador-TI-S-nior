package com.seguros.polizas.service.port;

/** Operaciones que modifican estado y que, por tanto, deben registrarse en el CORE. */
public enum TipoEventoCore {
    RENOVACION_POLIZA,
    CANCELACION_POLIZA,
    INCLUSION_RIESGO,
    CANCELACION_RIESGO
}
