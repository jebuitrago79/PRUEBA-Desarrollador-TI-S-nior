package com.seguros.polizas.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Seguridad mínima exigida por el enunciado: cabecera {@code x-api-key} obligatoria.
 *
 * <p>Se resuelve con un filtro y no con Spring Security porque el requisito es una llave
 * estática; incorporar el framework completo para eso añadiría configuración sin aportar
 * seguridad real. En producción, la autenticación se delega al API Gateway.
 *
 * <p>El cuerpo del 401 se arma a mano y no con Jackson: el filtro se ejecuta antes de que
 * exista el contexto de Spring MVC, y el error debe poder emitirse aunque la serialización
 * de la aplicación falle.
 */
@Component
public class ApiKeyFilter extends OncePerRequestFilter {

    /**
     * Rutas de operación, diagnóstico y documentación: no forman parte del contrato de
     * negocio y no exponen datos. Swagger debe quedar exento o la propia página de
     * documentación respondería 401 y no habría forma de cargarla en el navegador.
     */
    private static final List<String> RUTAS_EXENTAS =
            List.of("/actuator", "/h2-console", "/swagger-ui", "/v3/api-docs");

    private final String nombreCabecera;
    private final String apiKeyEsperada;

    public ApiKeyFilter(@Value("${app.security.api-key-header}") String nombreCabecera,
                        @Value("${app.security.api-key}") String apiKeyEsperada) {
        this.nombreCabecera = nombreCabecera;
        this.apiKeyEsperada = apiKeyEsperada;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String ruta = request.getRequestURI();
        return RUTAS_EXENTAS.stream().anyMatch(ruta::startsWith);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String apiKeyRecibida = request.getHeader(nombreCabecera);

        if (!apiKeyEsperada.equals(apiKeyRecibida)) {
            responderNoAutorizado(request, response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void responderNoAutorizado(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logger.warn("Peticion rechazada por API key ausente o invalida: "
                + request.getMethod() + " " + request.getRequestURI());

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("""
                {"type":"about:blank",\
                "title":"No autorizado",\
                "status":401,\
                "detail":"Falta la cabecera %s o su valor no es válido",\
                "instance":"%s"}""".formatted(nombreCabecera, request.getRequestURI()));
    }
}
