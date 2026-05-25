package com.financialapi.bff.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * CONFIGURACIÓN: WebClientConfig
 * 
 * Configura el WebClient para comunicación entre microservicios
 */
@Configuration
public class WebClientConfig {

    /**
     * Bean de WebClient
     * 
     * ¿Por qué un Bean?
     * - Singleton: Reutiliza una conexión
     * - Inyectable: Otros componentes lo usan
     * - Configurable: Aquí añadimos interceptores, timeouts, etc.
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .build();
    }
}
