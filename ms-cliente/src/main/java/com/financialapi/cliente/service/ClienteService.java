package com.financialapi.cliente.service;

import com.financialapi.cliente.model.dto.ClienteDTO;

import java.util.Optional;

/**
 * SERVICE INTERFACE: ClienteService
 * 
 * Define el contrato (responsabilidades) del servicio
 * 
 * ¿Por qué una interfaz?
 * - Separa lo que hace (interfaz) de cómo lo hace (implementación)
 * - Facilita testing: puedes mockearlo
 * - Permite cambiar implementación sin afectar controladores
 * - Es el principio "Dependency Inversion" de SOLID
 */
public interface ClienteService {

    /**
     * Obtener cliente por código único
     */
    Optional<ClienteDTO> obtenerClientePorCodigoUnico(String codigoUnico);

    /**
     * Obtener cliente por número de documento
     */
    Optional<ClienteDTO> obtenerClientePorNumeroDocumento(String numeroDocumento);

    /**
     * Crear nuevo cliente
     */
    ClienteDTO crearCliente(ClienteDTO clienteDTO);

    /**
     * Verificar si existe cliente con cierto código
     */
    boolean existeCliente(String codigoUnico);
}
