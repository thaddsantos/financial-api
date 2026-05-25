package com.financialapi.cliente;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * MS-CLIENTE: Microservicio que gestiona información de clientes
 * 
 * Responsabilidades:
 * - Almacenar y recuperar datos de clientes (nombres, apellidos, tipo/número documento)
 * - Exponer endpoint GET /api/cliente/{codigoUnico}
 * - Base de datos dedicada (tabla: CLIENTES)
 */
@SpringBootApplication
public class ClienteApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClienteApplication.class, args);
    }
}
