package com.seguros.polizas.domain;

/**
 * Estados posibles de una póliza.
 *
 * <p>Transiciones permitidas: VIGENTE -&gt; RENOVADA, VIGENTE -&gt; CANCELADA,
 * RENOVADA -&gt; RENOVADA, RENOVADA -&gt; CANCELADA. CANCELADA es estado final.
 */
public enum EstadoPoliza {
    VIGENTE,
    RENOVADA,
    CANCELADA
}
