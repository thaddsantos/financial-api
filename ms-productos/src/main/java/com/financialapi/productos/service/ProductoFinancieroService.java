package com.financialapi.productos.service;

import com.financialapi.productos.model.dto.ProductoFinancieroDTO;

import java.util.List;

/**
 * SERVICE INTERFACE: ProductoFinancieroService
 */
public interface ProductoFinancieroService {

    /**
     * Obtener todos los productos de un cliente
     */
    List<ProductoFinancieroDTO> obtenerProductosPorCliente(String codigoUnicoCliente);

    /**
     * Obtener un producto específico
     */
    ProductoFinancieroDTO obtenerProductoPorNumero(String numeroCuenta);

    /**
     * Crear nuevo producto
     */
    ProductoFinancieroDTO crearProducto(String codigoUnicoCliente, ProductoFinancieroDTO productoDTO);

    /**
     * Verificar si cliente tiene productos
     */
    boolean tieneProductos(String codigoUnicoCliente);
}
