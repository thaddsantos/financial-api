package com.financialapi.bff.client;

import com.financialapi.bff.model.dto.ProductoDTO;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * CLIENT: MicroserviceClient
 * 
 * Comunica con los otros microservicios usando WebClient (reactivo)
 * 
 * ¿Qué es WebClient?
 * - Cliente HTTP no bloqueante (asincrónico)
 * - Parte de Spring WebFlux
 * - Mejor rendimiento que RestTemplate para microservicios
 * 
 * ¿Por qué reactivo?
 * - Si ms-cliente/ms-productos están lentos, BFF no se bloquea
 * - Puede manejar más requests concurrentes
 */
@Component
@RequiredArgsConstructor
public class MicroserviceClient {

    private static final Logger log = LoggerFactory.getLogger(MicroserviceClient.class);

    private final WebClient webClient;
    private final com.financialapi.bff.security.AuthTokenService authTokenService;

    @Value("${app.ms.cliente.url}")
    private String msClienteUrl;

    @Value("${app.ms.productos.url}")
    private String msProductosUrl;

    /**
     * Obtener información del cliente desde ms-cliente
     * 
     * @param codigoUnico Código único del cliente
     * @return Mapa con datos del cliente (nombres, apellidos, etc.)
     */
    public Mono<Map<String, Object>> obtenerCliente(String codigoUnico) {
        log.info("Calling ms-cliente to retrieve client: {}", codigoUnico);
        return authTokenService.getAccessToken()
            .flatMap(token -> {
                if (token == null || token.isBlank()) {
                    return Mono.error(new IllegalStateException("No access token available"));
                }
                return webClient
                    .get()
                    .uri(msClienteUrl + "/api/clientes/{codigoUnico}", codigoUnico)
                    .headers(h -> h.setBearerAuth(token))
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {});
            })
            .doOnError(error -> log.error("Error retrieving client: {}", error.getMessage()));
    }

    /**
     * Obtener productos del cliente desde ms-productos
     * 
     * @param codigoUnico Código único del cliente
     * @return Lista de productos financieros
     */
    public Mono<List<ProductoDTO>> obtenerProductos(String codigoUnico) {
        log.info("Calling ms-productos to retrieve products: {}", codigoUnico);
        return authTokenService.getAccessToken()
            .flatMap(token -> {
                if (token == null || token.isBlank()) {
                    return Mono.error(new IllegalStateException("No access token available"));
                }
                return webClient
                    .get()
                    .uri(msProductosUrl + "/api/productos/cliente/{codigoUnico}", codigoUnico)
                    .headers(h -> h.setBearerAuth(token))
                    .retrieve()
                    .bodyToFlux(ProductoDTO.class)
                    .collectList();
            })
            .doOnError(error -> log.error("Error retrieving products: {}", error.getMessage()));
    }
}
