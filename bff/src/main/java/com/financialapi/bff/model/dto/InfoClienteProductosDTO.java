package com.financialapi.bff.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * DTO: InfoClienteProductosDTO
 * 
 * RESPUESTA UNIFICADA del BFF
 * Combina información de cliente + productos
 * 
 * Estructura:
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
 *     },
 *     ...
 *   ]
 * }
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InfoClienteProductosDTO {

    @JsonProperty("nombres")
    private String nombres;

    @JsonProperty("apellidos")
    private String apellidos;

    @JsonProperty("tipoDocumento")
    private String tipoDocumento;

    @JsonProperty("numeroDocumento")
    private String numeroDocumento;

    @JsonProperty("productos")
    private List<ProductoDTO> productos;

    /**
     * Workaround: Builder manual creado por @Builder de Lombok
     * Esta clase debería ser generada automáticamente, pero Lombok tiene problemas de procesamiento
     */
    public static InfoClienteProductosDTOBuilder builder() {
        return new InfoClienteProductosDTOBuilder();
    }

    public static class InfoClienteProductosDTOBuilder {
        private String nombres;
        private String apellidos;
        private String tipoDocumento;
        private String numeroDocumento;
        private List<ProductoDTO> productos;

        public InfoClienteProductosDTOBuilder nombres(String nombres) {
            this.nombres = nombres;
            return this;
        }

        public InfoClienteProductosDTOBuilder apellidos(String apellidos) {
            this.apellidos = apellidos;
            return this;
        }

        public InfoClienteProductosDTOBuilder tipoDocumento(String tipoDocumento) {
            this.tipoDocumento = tipoDocumento;
            return this;
        }

        public InfoClienteProductosDTOBuilder numeroDocumento(String numeroDocumento) {
            this.numeroDocumento = numeroDocumento;
            return this;
        }

        public InfoClienteProductosDTOBuilder productos(List<ProductoDTO> productos) {
            this.productos = productos;
            return this;
        }

        public InfoClienteProductosDTO build() {
            InfoClienteProductosDTO dto = new InfoClienteProductosDTO();
            dto.setNombres(this.nombres);
            dto.setApellidos(this.apellidos);
            dto.setTipoDocumento(this.tipoDocumento);
            dto.setNumeroDocumento(this.numeroDocumento);
            dto.setProductos(this.productos);
            return dto;
        }
    }
}
