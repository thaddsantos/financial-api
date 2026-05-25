package com.financialapi.cliente.controller;

import com.financialapi.cliente.model.dto.ClienteDTO;
import com.financialapi.cliente.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * CONTROLLER: ClienteController
 * 
 * Expone endpoints REST para el microservicio de clientes
 * 
 * Anotaciones importantes:
 * - @RestController: Combina @Controller + @ResponseBody
 * - @RequestMapping: Ruta base (/api/clientes)
 * - @Tag: Agrupa en Swagger
 */
@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Clientes", description = "Gestión de información de clientes")
public class ClienteController {

    private final ClienteService clienteService;

    /**
     * GET /api/clientes/{codigoUnico}
     * 
     * Obtiene información de un cliente
     * 
     * Ejemplo real en Postman:
     * GET http://localhost:8081/api/clientes/CLIENTE123
     * 
     * Respuesta exitosa (200):
     * {
     *   "codigoUnico": "CLIENTE123",
     *   "nombres": "Juan",
     *   "apellidos": "Pérez",
     *   "tipoDocumento": "CC",
     *   "numeroDocumento": "1234567890"
     * }
     * 
     * Respuesta 404:
     * Si el cliente no existe
     */
    @GetMapping("/{codigoUnico}")
    @Operation(
            summary = "Obtener cliente por código único",
            description = "Devuelve la información de un cliente según su código único"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Cliente encontrado",
                    content = @Content(schema = @Schema(implementation = ClienteDTO.class))
            ),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    public ResponseEntity<ClienteDTO> obtenerCliente(
            @Parameter(description = "Código único del cliente")
            @PathVariable String codigoUnico
    ) {
        log.info("GET /api/clientes/{} - Retrieving client", codigoUnico);

        return clienteService.obtenerClientePorCodigoUnico(codigoUnico)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/clientes
     * 
     * Crear nuevo cliente
     * 
     * Body JSON:
     * {
     *   "codigoUnico": "CLIENTE123",
     *   "nombres": "Juan",
     *   "apellidos": "Pérez",
     *   "tipoDocumento": "CC",
     *   "numeroDocumento": "1234567890"
     * }
     */
    @PostMapping
    @Operation(
            summary = "Crear nuevo cliente",
            description = "Crea un nuevo registro de cliente en la base de datos"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Cliente creado exitosamente",
                    content = @Content(schema = @Schema(implementation = ClienteDTO.class))
            ),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "409", description = "Cliente duplicado")
    })
    public ResponseEntity<ClienteDTO> crearCliente(
            @RequestBody ClienteDTO clienteDTO
    ) {
        log.info("POST /api/clientes - Creating new client: {}", clienteDTO.getNumeroDocumento());

        ClienteDTO clienteCreado = clienteService.crearCliente(clienteDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteCreado);
    }

    /**
     * GET /api/clientes/salud (health check)
     * 
     * Verificar si el servicio está activo
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Verifica si el servicio está activo")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("MS-CLIENTE service is operational");
    }
}
