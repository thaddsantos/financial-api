package com.financialapi.cliente.repository;

import com.financialapi.cliente.model.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * REPOSITORY: ClienteRepository
 * 
 * Spring Data JPA proporciona métodos CRUD automáticamente:
 * - save(entidad)
 * - findById(id)
 * - findAll()
 * - delete(entidad)
 * - etc.
 * 
 * Extendemos JpaRepository<Entity, ID>:
 * - Entity = Cliente (la entidad que manejamos)
 * - ID = Long (tipo de la clave primaria)
 * 
 * Métodos custom: Aquí definimos consultas específicas
 * Spring Data JPA genera SQL automáticamente basado en el nombre del método
 * 
 * Patrón de naming:
 * - findBy + NombreDelCampo = WHERE campo = ?
 * - findBy + Campo1And + Campo2 = WHERE campo1 = ? AND campo2 = ?
 */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /**
     * Buscar cliente por codigoUnico
     * SQL generado: SELECT * FROM clientes WHERE codigo_unico = ?
     */
    Optional<Cliente> findByCodigoUnico(String codigoUnico);

    /**
     * Buscar cliente por numeroDocumento
     */
    Optional<Cliente> findByNumeroDocumento(String numeroDocumento);

    /**
     * Verificar si existe un cliente con cierto numeroDocumento
     */
    boolean existsByNumeroDocumento(String numeroDocumento);

    /**
     * Verificar si existe un cliente con cierto código único
     */
    boolean existsByCodigoUnico(String codigoUnico);
}
