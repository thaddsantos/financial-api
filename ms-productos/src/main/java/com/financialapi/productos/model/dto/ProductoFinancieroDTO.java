package com.financialapi.productos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO: ProductoFinancieroDTO
 * 
 * Lo que exponemos en la API (sin detalles internos)
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoFinancieroDTO {

    private String tipoProducto;
    private String nombreProducto;
    private String numeroCuentaProducto;
    private BigDecimal saldo;
}
