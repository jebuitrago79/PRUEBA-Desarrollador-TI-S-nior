package com.seguros.polizas.domain.exception;

/**
 * Se lanza cuando una operación es sintácticamente válida pero el estado del negocio
 * no la permite (renovar una póliza cancelada, agregar un segundo riesgo a una individual...).
 *
 * <p>Se traduce a HTTP 409 Conflict en {@code GlobalExceptionHandler}.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
