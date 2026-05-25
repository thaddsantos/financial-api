package com.financialapi.productos.service.impl;

import com.financialapi.productos.model.dto.ProductoFinancieroDTO;
import com.financialapi.productos.model.entity.ProductoFinanciero;
import com.financialapi.productos.model.mapper.ProductoFinancieroMapper;
import com.financialapi.productos.repository.ProductoFinancieroRepository;
import com.financialapi.productos.service.ProductoFinancieroService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * SERVICE IMPLEMENTATION: ProductoFinancieroServiceImpl
 * 
 * Implementa la lógica de negocio para productos
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ProductoFinancieroServiceImpl implements ProductoFinancieroService {

    private final ProductoFinancieroRepository productoRepository;
    private final ProductoFinancieroMapper productoMapper;

    /**
     * Obtener todos los productos de un cliente
     * 
     * Usando Stream + map para convertir Entity -> DTO
     * Conceptos de Java funcional:
     * - .stream(): convierte List a Stream
     * - .map(mapper::toDTO): transforma cada elemento con el mapper
     * - .collect(Collectors.toList()): convierte Stream de vuelta a List
     */
    @Override
    public List<ProductoFinancieroDTO> obtenerProductosPorCliente(String codigoUnicoCliente) {
        log.info("Retrieving products for client: {}", codigoUnicoCliente);

        return productoRepository.findByCodigoUnicoCliente(codigoUnicoCliente)
                .stream()
                .map(productoMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener producto por número de cuenta
     * 
     * Nota: En una aplicación real, usarías un método en el repository
     * para esto. Aquí simplificamos buscando en memoria (no es óptimo)
     */
    @Override
    public ProductoFinancieroDTO obtenerProductoPorNumero(String numeroCuenta) {
        log.info("Retrieving product by number: {}", numeroCuenta);

        // Nota: Idealmente tendrías findByNumeroCuentaProducto en el repository
        return productoRepository.findAll()
                .stream()
                .filter(p -> p.getNumeroCuentaProducto().equals(numeroCuenta))
                .findFirst()
                .map(productoMapper::toDTO)
                .orElse(null);
    }

    /**
     * Crear nuevo producto para un cliente
     */
    @Override
    @Transactional
    public ProductoFinancieroDTO crearProducto(String codigoUnicoCliente, ProductoFinancieroDTO productoDTO) {
        log.info("Creating product for client: {}", codigoUnicoCliente);

        ProductoFinanciero producto = productoMapper.toEntity(productoDTO);
        producto.setCodigoUnicoCliente(codigoUnicoCliente);

        ProductoFinanciero productoGuardado = productoRepository.save(producto);
        return productoMapper.toDTO(productoGuardado);
    }

    @Override
    public boolean tieneProductos(String codigoUnicoCliente) {
        return productoRepository.existsByCodigoUnicoCliente(codigoUnicoCliente);
    }
}
