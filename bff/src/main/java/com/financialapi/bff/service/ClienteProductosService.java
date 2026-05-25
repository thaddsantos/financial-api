package com.financialapi.bff.service;

import com.financialapi.bff.client.MicroserviceClient;
import com.financialapi.bff.model.dto.InfoClienteProductosDTO;
import com.financialapi.bff.model.dto.ProductoDTO;
import com.financialapi.bff.util.EncryptionUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * SERVICE: ClienteProductosService
 * 
 * Orquesta las llamadas a los microservicios
 * 
 * Flujo:
 * 1. Recibir codigoUnico encriptado
 * 2. Desencriptar
 * 3. Llamar a ms-cliente
 * 4. Llamar a ms-productos
 * 5. Combinar respuestas
 * 6. Retornar DTO unificado
 */
@Service
@RequiredArgsConstructor
public class ClienteProductosService {

    private static final Logger log = LoggerFactory.getLogger(ClienteProductosService.class);

    private final MicroserviceClient microserviceClient;
    private final EncryptionUtil encryptionUtil;

    /**
     * Obtener información del cliente + sus productos
     * 
     * @param codigoUnicoEncriptado Código único encriptado en Base64
     * @return DTO con cliente + productos
     */
    public Mono<InfoClienteProductosDTO> obtenerInfoClienteConProductos(String codigoUnicoEncriptado) {
        // Generar ID único para tracking (correlation ID)
        String trackingId = UUID.randomUUID().toString();
        log.info("[{}] Starting request tracking", trackingId);

        try {
            // PASO 1: Desencriptar el código
            String codigoUnico = encryptionUtil.decrypt(codigoUnicoEncriptado);
            log.info("[{}] Decrypted client code: {}", trackingId, codigoUnico);

            // PASO 2 y 3: Llamar a ambos microservicios en paralelo usando Mono.zip
            // Esto es reactivo: ambas llamadas se hacen concurrentemente sin bloquear
            return Mono.zip(
                    microserviceClient.obtenerCliente(codigoUnico),
                    microserviceClient.obtenerProductos(codigoUnico)
            )
            .map(tuple -> {
                Map<String, Object> datosCliente = tuple.getT1();
                List<ProductoDTO> productos = tuple.getT2();

                log.info("[{}] Client retrieved: {}", trackingId, datosCliente);
                log.info("[{}] Products retrieved: {} items", trackingId, productos.size());

                // PASO 4: Combinar en un DTO unificado
                return InfoClienteProductosDTO.builder()
                        .nombres((String) datosCliente.get("nombres"))
                        .apellidos((String) datosCliente.get("apellidos"))
                        .tipoDocumento((String) datosCliente.get("tipoDocumento"))
                        .numeroDocumento((String) datosCliente.get("numeroDocumento"))
                        .productos(productos)
                        .build();
            })
            .doOnSuccess(info -> log.info("[{}] Tracking completed", trackingId))
            .doOnError(error -> log.error("[{}] Tracking error: {}", trackingId, error.getMessage()));

        } catch (Exception e) {
            log.error("[{}] Error decrypting client code: {}", trackingId, e.getMessage());
            return Mono.error(new IllegalArgumentException("Could not decrypt client code", e));
        }
    }
}
