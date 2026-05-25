package com.financialapi.bff.controller;

import com.financialapi.bff.model.dto.InfoClienteProductosDTO;
import com.financialapi.bff.service.ClienteProductosService;
import com.financialapi.bff.util.EncryptionUtil;
import com.financialapi.bff.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * CONTROLLER: ClienteProductosController (BFF)
 * 
 * Punto de entrada único para clientes (Postman)
 * 
 * Endpoints:
 * - GET /api/cliente-productos/{codigoUnicoEncriptado}
 *   Obtiene cliente + productos (requiere encriptación)
 * 
 * - POST /auth/token
 *   Genera JWT (autenticación)
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "BFF - Cliente & Productos", description = "Orquestación de cliente + productos")
public class ClienteProductosController {

    private static final Logger log = LoggerFactory.getLogger(ClienteProductosController.class);

    private final ClienteProductosService clienteProductosService;
    private final EncryptionUtil encryptionUtil;
    private final JwtUtil jwtUtil;

    /**
     * GET /api/cliente-productos/{codigoUnicoEncriptado}
     * 
     * Obtiene información del cliente + sus productos financieros
     * 
     * ¿Cómo funciona?
     * 1. Cliente envía codigoUnico encriptado en Base64
     * 2. BFF desencripta
     * 3. BFF llama a ms-cliente y ms-productos
     * 4. BFF combina y retorna
     * 
     * Ejemplo en Postman:
     * GET http://localhost:8080/api/cliente-productos/base64_encriptado_aqui
     * 
     * Header:
     * Authorization: Bearer tu_jwt_aqui
     * 
     * Respuesta (200):
     * {
     *   "nombres": "Juan",
     *   "apellidos": "Pérez",
     *   "tipoDocumento": "CC",
     *   "numeroDocumento": "1234567890",
     *   "productos": [
     *     {
     *       "tipoProducto": "CUENTA_AHORRO",
     *       "nombreProducto": "Mi Ahorro",
     *       "numeroCuenta": "123456789",
     *       "saldo": 5000.00
     *     }
     *   ]
     * }
     */
    @GetMapping("/api/cliente-productos/{codigoUnicoEncriptado}")
    @PreAuthorize("isAuthenticated()")
    @Operation(
            summary = "Obtener cliente + productos",
            description = "Devuelve información del cliente y todos sus productos financieros"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Información obtenida",
                    content = @Content(schema = @Schema(implementation = InfoClienteProductosDTO.class))
            ),
            @ApiResponse(responseCode = "400", description = "Invalid code or cannot be decrypted"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Client not found")
    })
    public Mono<ResponseEntity<InfoClienteProductosDTO>> obtenerClienteConProductos(
            @Parameter(description = "Código único del cliente encriptado en Base64")
            @PathVariable String codigoUnicoEncriptado
    ) {
        log.info("GET /api/cliente-productos/{} - Requested", codigoUnicoEncriptado);

        return clienteProductosService.obtenerInfoClienteConProductos(codigoUnicoEncriptado)
                .map(ResponseEntity::ok)
                .onErrorResume(IllegalArgumentException.class,
                        error -> Mono.just(ResponseEntity.badRequest().build()))
                .onErrorResume(error -> Mono.just(ResponseEntity.status(HttpStatus.BAD_GATEWAY).build()));
    }

    /**
     * POST /auth/token
     * 
     * Obtener JWT token
     * 
     * Este es un endpoint simplificado de autenticación.
     * En producción, necesitarías validar contra una base de datos de usuarios.
     * 
     * Body JSON:
     * {
     *   "username": "usuario@ejemplo.com",
     *   "password": "password123"
     * }
     * 
     * Respuesta (200):
     * {
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
     * }
     */
    @PostMapping("/auth/token")
    @Operation(
            summary = "Generar token JWT",
            description = "Autentica usuario y retorna JWT"
    )
    public ResponseEntity<Map<String, String>> generarToken(
            @RequestBody Map<String, String> credenciales
    ) {
        String username = credenciales.get("username");

        log.info("POST /auth/token - Generating token for: {}", username);

        // Generar JWT real con JwtUtil
        String token = jwtUtil.generateToken(username);

        Map<String, String> response = new HashMap<>();
        response.put("token", token);

        return ResponseEntity.ok(response);
    }

    /**
     * GET /health
     * Health check
     */
    @GetMapping("/health")
    @Operation(summary = "Health check")
    public ResponseEntity<String> health() {
                return ResponseEntity.ok("BFF service is operational");
    }

    /**
     * POST /api/encrypt
     * 
     * Utilidad para TESTING: Encriptar un codigoUnico
     * 
     * Body JSON:
     * {
     *   "texto": "CLIENTE123"
     * }
     * 
     * Respuesta:
     * {
     *   "encriptado": "base64_aqui"
     * }
     */
    @PostMapping("/api/encrypt")
    @PreAuthorize("isAuthenticated()")
    @Operation(
            summary = "Encriptar texto (TESTING)",
            description = "Utilidad para encriptar codigoUnico en pruebas"
    )
    public ResponseEntity<Map<String, String>> encryptar(
            @RequestBody Map<String, String> request
    ) {
        String texto = request.get("texto");
        String encriptado = encryptionUtil.encrypt(texto);

        Map<String, String> response = new HashMap<>();
        response.put("encriptado", encriptado);

        return ResponseEntity.ok(response);
    }
}
