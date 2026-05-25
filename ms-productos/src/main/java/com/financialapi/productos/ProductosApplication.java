package com.financialapi.productos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * MS-PRODUCTOS: Microservicio que gestiona productos financieros
 * 
 * Responsabilidades:
 * - Almacenar productos financieros del cliente (cuentas, tarjetas, etc.)
 * - Exponer endpoint GET /api/productos/{codigoUnico}
 * - Retornar lista de productos con tipos, nombres y saldos
 * - Base de datos dedicada (tabla: PRODUCTOS)
 */
@SpringBootApplication
public class ProductosApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductosApplication.class, args);
    }
}
