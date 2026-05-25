package com.financialapi.bff;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * BFF (Backend For Frontend): Orquesta los microservicios
 * 
 * Responsabilidades:
 * - Punto de entrada único para clientes (Postman)
 * - Autenticación OAuth2 + JWT
 * - Encriptación/Desencriptación de codigoUnico
 * - Correlación de requests entre microservicios (Tracking)
 * - Comunicación con ms-cliente y ms-productos
 * - Respuesta unificada: cliente + productos
 */
@SpringBootApplication
public class BffApplication {

    public static void main(String[] args) {
        SpringApplication.run(BffApplication.class, args);
    }
}
