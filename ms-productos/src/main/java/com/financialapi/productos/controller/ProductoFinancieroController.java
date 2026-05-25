package com.financialapi.productos.controller;

import com.financialapi.productos.model.dto.ProductoFinancieroDTO;
import com.financialapi.productos.service.ProductoFinancieroService;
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

import java.util.List;

/**
 * CONTROLLER: ProductoFinancieroController
 * 
 * Expone endpoints REST para productos
 */
@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Productos Financieros", description = "Gestión de productos financieros")
public class ProductoFinancieroController {

    private final ProductoFinancieroService productoService;

    /**
     * GET /api/productos/cliente/{codigoUnico}
     * 
     * Obtiene todos los productos de un cliente
     */
    @GetMapping("/cliente/{codigoUnico}")
    @Operation(
            summary = "Obtener productos por cliente",
            description = "Devuelve todos los productos financieros de un cliente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Productos encontrados",
                    content = @Content(schema = @Schema(implementation = ProductoFinancieroDTO.class))
            ),
            @ApiResponse(responseCode = "204", description = "Cliente no tiene productos")
    })
    public ResponseEntity<List<ProductoFinancieroDTO>> obtenerProductosCliente(
            @Parameter(description = "Código único del cliente")
            @PathVariable String codigoUnico
    ) {
        log.info("GET /api/productos/cliente/{} - Retrieving products", codigoUnico);

        List<ProductoFinancieroDTO> productos = productoService.obtenerProductosPorCliente(codigoUnico);

        if (productos.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(productos);
    }

    /**
     * POST /api/productos/cliente/{codigoUnico}
     * 
     * Crear nuevo producto para un cliente
     */
    @PostMapping("/cliente/{codigoUnico}")
    @Operation(
            summary = "Crear producto",
            description = "Crea un nuevo producto financiero para un cliente"
    )
    public ResponseEntity<ProductoFinancieroDTO> crearProducto(
            @Parameter(description = "Código único del cliente")
            @PathVariable String codigoUnico,
            @RequestBody ProductoFinancieroDTO productoDTO
    ) {
        log.info("POST /api/productos/cliente/{} - Creating product", codigoUnico);

        ProductoFinancieroDTO productoCreado = productoService.crearProducto(codigoUnico, productoDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(productoCreado);
    }

    /**
     * GET /api/productos/health (health check)
     */
    @GetMapping("/health")
    @Operation(summary = "Health check")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("MS-PRODUCTOS service is operational");
    }
}
