package com.seguros.polizas.web;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.seguros.polizas.domain.exception.IntegracionCoreException;
import com.seguros.polizas.domain.exception.RecursoNoEncontradoException;
import com.seguros.polizas.domain.exception.ReglaNegocioException;

/**
 * Traduce excepciones a códigos HTTP en un solo lugar, de modo que los controladores no
 * tengan bloques try/catch y el cliente reciba siempre el mismo formato de error
 * (RFC 7807 / ProblemDetail).
 *
 * <p>Se declara con precedencia máxima porque {@code spring.mvc.problemdetails.enabled}
 * registra un advice propio de Spring que, de lo contrario, atendería primero los errores
 * de validación y de conversión con mensajes genéricos («Failed to read request»).
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** El recurso no existe. */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail manejarNoEncontrado(RecursoNoEncontradoException ex) {
        return construir(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage());
    }

    /** La petición es válida pero el estado del negocio no permite la operación. */
    @ExceptionHandler(ReglaNegocioException.class)
    public ProblemDetail manejarReglaNegocio(ReglaNegocioException ex) {
        return construir(HttpStatus.CONFLICT, "Regla de negocio incumplida", ex.getMessage());
    }

    /** El CORE no confirmó la operación: el error no es del cliente, es de un sistema aguas abajo. */
    @ExceptionHandler(IntegracionCoreException.class)
    public ProblemDetail manejarIntegracionCore(IntegracionCoreException ex) {
        log.error("Integración con el CORE fallida", ex);
        return construir(HttpStatus.BAD_GATEWAY, "Error de integración con el CORE", ex.getMessage());
    }

    /** Falla de validación de Bean Validation sobre el cuerpo de la petición. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail manejarValidacion(MethodArgumentNotValidException ex) {
        String detalle = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return construir(HttpStatus.BAD_REQUEST, "Datos de entrada inválidos", detalle);
    }

    /** Un parámetro no se puede convertir al tipo esperado, típicamente un enum mal escrito. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail manejarTipoInvalido(MethodArgumentTypeMismatchException ex) {
        String valoresValidos = "";
        Class<?> tipoEsperado = ex.getRequiredType();
        if (tipoEsperado != null && tipoEsperado.isEnum()) {
            valoresValidos = " Valores válidos: " + Arrays.toString(tipoEsperado.getEnumConstants()) + ".";
        }
        return construir(HttpStatus.BAD_REQUEST, "Parámetro inválido",
                "El valor '" + ex.getValue() + "' no es válido para el parámetro '" + ex.getName() + "'."
                        + valoresValidos);
    }

    /** JSON mal formado o ausente donde se esperaba. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail manejarCuerpoIlegible(HttpMessageNotReadableException ex) {
        return construir(HttpStatus.BAD_REQUEST, "Cuerpo de la petición ilegible",
                "El JSON enviado no se pudo interpretar. Verifique el formato y el Content-Type.");
    }

    private ProblemDetail construir(HttpStatus estado, String titulo, String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo);
        return problema;
    }
}
