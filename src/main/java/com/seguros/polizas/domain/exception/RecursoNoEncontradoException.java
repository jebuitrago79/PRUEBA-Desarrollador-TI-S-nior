package com.seguros.polizas.domain.exception;

/** Se lanza cuando el identificador recibido no corresponde a ninguna entidad. Se traduce a HTTP 404. */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
