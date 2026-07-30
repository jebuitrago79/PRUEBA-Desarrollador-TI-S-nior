package com.seguros.polizas.config;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Cliente HTTP hacia el servicio de edición del CORE.
 *
 * <p>Los timeouts son explícitos a propósito: una llamada sin límite de tiempo contra un
 * sistema legado deja hilos ocupados esperando y termina tumbando nuestro propio servicio,
 * no el ajeno.
 */
@Configuration
public class CoreClientConfig {

    private static final Duration TIMEOUT_CONEXION = Duration.ofSeconds(2);
    private static final Duration TIMEOUT_LECTURA = Duration.ofSeconds(3);

    @Bean
    public RestClient coreRestClient(@Value("${app.security.api-key-header}") String apiKeyHeader,
                                     @Value("${app.security.api-key}") String apiKey) {

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(TIMEOUT_CONEXION)
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(TIMEOUT_LECTURA);

        return RestClient.builder()
                .requestFactory(requestFactory)
                .defaultHeader(apiKeyHeader, apiKey)
                .build();
    }
}
