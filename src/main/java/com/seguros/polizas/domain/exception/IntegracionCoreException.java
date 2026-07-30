package com.seguros.polizas.domain.exception;

/**
 * Se lanza cuando el servicio de edición que mantiene actualizado el CORE no responde
 * o responde con error. Se traduce a HTTP 502 Bad Gateway y provoca rollback de la
 * transacción: si el CORE no registró el cambio, la plataforma tampoco lo persiste.
 */
public class IntegracionCoreException extends RuntimeException {

    public IntegracionCoreException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
