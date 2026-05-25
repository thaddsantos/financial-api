package com.financialapi.productos.repository;

import com.financialapi.productos.model.entity.ProductoFinanciero;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * REPOSITORY: ProductoFinancieroRepository
 */
@Repository
public interface ProductoFinancieroRepository extends JpaRepository<ProductoFinanciero, Long> {

    /**
     * Obtener todos los productos de un cliente
     * SQL: SELECT * FROM productos_financieros WHERE codigo_unico_cliente = ?
     */
    List<ProductoFinanciero> findByCodigoUnicoCliente(String codigoUnicoCliente);

    /**
     * Verificar si un cliente tiene productos
     */
    boolean existsByCodigoUnicoCliente(String codigoUnicoCliente);

    /**
     * Contar productos de un cliente
     */
    long countByCodigoUnicoCliente(String codigoUnicoCliente);
}
