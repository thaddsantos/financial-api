package com.financialapi.bff.model.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TEST: ProductoDTOTest
 * 
 * Verifica que ProductoDTO mapee correctamente JSON desde la API
 * 
 * IMPORTANTE: Verifica que el campo sea `numeroCuentaProducto` (no `numeroCuenta`)
 * Este test detecta problemas de desalineación entre microservicios
 */
@DisplayName("Tests para ProductoDTO - Mapeo JSON")
class ProductoDTOTest {

    private ObjectMapper objectMapper;
    private ProductoDTO producto;

    @BeforeEach
    void setup() {
        objectMapper = new ObjectMapper();
        
        // Crear un producto de ejemplo
        producto = ProductoDTO.builder()
                .tipoProducto("CUENTA_AHORRO")
                .nombreProducto("Mi Ahorro Personal")
                .numeroCuentaProducto("1111111111")  // IMPORTANTE: Este es el campo correcto
                .saldo(new BigDecimal("5000.00"))
                .build();
    }

    @Test
    @DisplayName("ProductoDTO debe construirse con todos los campos")
    void testConstruccionCompleta() {
        // Assert
        assertNotNull(producto, "ProductoDTO no debe ser null");
        assertEquals("CUENTA_AHORRO", producto.getTipoProducto());
        assertEquals("Mi Ahorro Personal", producto.getNombreProducto());
        assertEquals("1111111111", producto.getNumeroCuentaProducto());
        assertEquals(new BigDecimal("5000.00"), producto.getSaldo());
    }

    @Test
    @DisplayName("ProductoDTO debe serializar a JSON correctamente")
    void testSerializacionJSON() throws Exception {
        // Act
        String json = objectMapper.writeValueAsString(producto);

        // Assert
        assertNotNull(json);
        assertTrue(json.contains("\"tipoProducto\":\"CUENTA_AHORRO\""));
        assertTrue(json.contains("\"nombreProducto\":\"Mi Ahorro Personal\""));
        assertTrue(json.contains("\"numeroCuentaProducto\":\"1111111111\""));
        assertTrue(json.contains("\"saldo\":5000"));
    }

    @Test
    @DisplayName("ProductoDTO debe deserializar desde JSON correctamente")
    void testDeserializacionJSON() throws Exception {
        // Arrange: JSON que vendría de ms-productos
        String json = "{" +
                "\"tipoProducto\":\"TARJETA_CREDITO\"," +
                "\"nombreProducto\":\"Tarjeta Oro\"," +
                "\"numeroCuentaProducto\":\"2222222222\"," +
                "\"saldo\":10000.00" +
                "}";

        // Act
        ProductoDTO deserializado = objectMapper.readValue(json, ProductoDTO.class);

        // Assert
        assertEquals("TARJETA_CREDITO", deserializado.getTipoProducto());
        assertEquals("Tarjeta Oro", deserializado.getNombreProducto());
        assertEquals("2222222222", deserializado.getNumeroCuentaProducto(), 
            "CRÍTICO: numeroCuentaProducto debe deserializarse correctamente");
        assertEquals(new BigDecimal("10000.00"), deserializado.getSaldo());
    }

    @Test
    @DisplayName("ProductoDTO no debe tener null en numeroCuentaProducto si viene en JSON")
    void testNumeroCuentaProductoNoNull() throws Exception {
        // Arrange: Simular respuesta real de ms-productos
        String jsonMsProductos = "{" +
                "\"tipoProducto\":\"CUENTA_CORRIENTE\"," +
                "\"nombreProducto\":\"Cuenta Empresarial\"," +
                "\"numeroCuentaProducto\":\"3333333333\"," +
                "\"saldo\":25000.00" +
                "}";

        // Act
        ProductoDTO dto = objectMapper.readValue(jsonMsProductos, ProductoDTO.class);

        // Assert
        assertNotNull(dto.getNumeroCuentaProducto(), 
            "numeroCuentaProducto NO debe ser null");
        assertEquals("3333333333", dto.getNumeroCuentaProducto());
    }

    @Test
    @DisplayName("ProductoDTO debe usar @JsonProperty para el mapeo")
    void testJsonPropertyAnnotations() throws Exception {
        // Arrange: JSON con camelCase (como lo envía Jackson)
        String json = "{" +
                "\"tipoProducto\":\"CUENTA_AHORRO\"," +
                "\"nombreProducto\":\"Mi Ahorro\"," +
                "\"numeroCuentaProducto\":\"1111111111\"," +
                "\"saldo\":5000.00" +
                "}";

        // Act
        ProductoDTO dto = objectMapper.readValue(json, ProductoDTO.class);

        // Assert
        assertNotNull(dto.getNumeroCuentaProducto(), 
            "@JsonProperty debe mapear correctamente numeroCuentaProducto");
    }

    @Test
    @DisplayName("ProductoDTO debe usar Builder correctamente")
    void testBuilder() {
        // Act
        ProductoDTO productoDesdeBuild = ProductoDTO.builder()
                .tipoProducto("TARJETA_DEBITO")
                .nombreProducto("Tarjeta Débito")
                .numeroCuentaProducto("4444444444")
                .saldo(new BigDecimal("20000.00"))
                .build();

        // Assert
        assertNotNull(productoDesdeBuild);
        assertEquals("TARJETA_DEBITO", productoDesdeBuild.getTipoProducto());
        assertEquals("4444444444", productoDesdeBuild.getNumeroCuentaProducto());
    }
}
