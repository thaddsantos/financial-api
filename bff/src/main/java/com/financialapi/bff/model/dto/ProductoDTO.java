package com.financialapi.bff.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO: ProductoDTO
 * 
 * Representa un producto en la respuesta unificada
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoDTO {

    @JsonProperty("tipoProducto")
    private String tipoProducto;

    @JsonProperty("nombreProducto")
    private String nombreProducto;

    @JsonProperty("numeroCuentaProducto")
    private String numeroCuentaProducto;

    @JsonProperty("saldo")
    private BigDecimal saldo;
}
