package com.seguros.polizas.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

/**
 * Documentación interactiva de la API.
 *
 * <p>El esquema de seguridad no es decorativo: sin él, Swagger UI no envía la cabecera
 * {@code x-api-key} y toda petición lanzada desde la página responde 401. Declararlo hace
 * aparecer el botón «Authorize», donde la llave se escribe una vez y se reutiliza en
 * todas las operaciones.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API de Gestión de Pólizas",
                version = "v1",
                description = """
                        Gestión de pólizas de arrendamiento individuales y colectivas, y de sus riesgos.

                        Toda operación que modifica estados registra el cambio en el CORE de seguros
                        a través del servicio de edición.

                        Autenticación: pulse «Authorize» e ingrese la llave 123456."""),
        security = @SecurityRequirement(name = "apiKey"))
@SecurityScheme(
        name = "apiKey",
        type = SecuritySchemeType.APIKEY,
        in = SecuritySchemeIn.HEADER,
        paramName = "x-api-key",
        description = "Llave estática exigida por el enunciado. Valor: 123456")
public class OpenApiConfig {
}
