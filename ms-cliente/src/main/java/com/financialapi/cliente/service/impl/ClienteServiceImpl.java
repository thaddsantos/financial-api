package com.financialapi.cliente.service.impl;

import com.financialapi.cliente.model.dto.ClienteDTO;
import com.financialapi.cliente.model.entity.Cliente;
import com.financialapi.cliente.model.mapper.ClienteMapper;
import com.financialapi.cliente.repository.ClienteRepository;
import com.financialapi.cliente.service.ClienteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

/**
 * SERVICE IMPLEMENTATION: ClienteServiceImpl
 * 
 * Implementa la lógica de negocio del servicio
 * 
 * Conceptos importantes:
 * - @Service: Mark como servicio (se registra en el contexto de Spring)
 * - @RequiredArgsConstructor: Lombok crea constructor con campos final (inyección)
 * - @Slf4j: Logger automático (SLF4J)
 * - @Transactional: Gestiona transacciones automáticamente
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    /**
     * Buscar cliente por codigoUnico
     * 
     * Optional: Mejor que null
     * - Optional.empty() si no existe
     * - Optional.of(valor) si existe
     * - Obliga a manejar ambos casos explícitamente
     */
    @Override
    public Optional<ClienteDTO> obtenerClientePorCodigoUnico(String codigoUnico) {
        log.info("Searching client by unique code: {}", codigoUnico);

        return clienteRepository.findByCodigoUnico(codigoUnico)
                .map(clienteMapper::toDTO);
    }

    @Override
    public Optional<ClienteDTO> obtenerClientePorNumeroDocumento(String numeroDocumento) {
        log.info("Searching client by document number: {}", numeroDocumento);

        return clienteRepository.findByNumeroDocumento(numeroDocumento)
                .map(clienteMapper::toDTO);
    }

    /**
     * Crear nuevo cliente
     * @Transactional(readOnly = false) por defecto en métodos que modifican
     */
    @Override
    @Transactional
    public ClienteDTO crearCliente(ClienteDTO clienteDTO) {
        log.info("Creating new client: {}", clienteDTO.getNumeroDocumento());

        if (clienteRepository.existsByCodigoUnico(clienteDTO.getCodigoUnico())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un cliente con el mismo codigo unico");
        }

        if (clienteRepository.existsByNumeroDocumento(clienteDTO.getNumeroDocumento())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un cliente con el mismo numero de documento");
        }

        Cliente cliente = clienteMapper.toEntity(clienteDTO);

        try {
            Cliente clienteGuardado = clienteRepository.save(cliente);
            return clienteMapper.toDTO(clienteGuardado);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cliente duplicado: verifica codigo unico o numero de documento", ex);
        }
    }

    @Override
    public boolean existeCliente(String codigoUnico) {
        return clienteRepository.existsByCodigoUnico(codigoUnico);
    }
}
