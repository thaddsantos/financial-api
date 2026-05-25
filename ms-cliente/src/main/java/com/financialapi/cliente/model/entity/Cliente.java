package com.financialapi.cliente.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * ENTITY: Cliente
 * 
 * Esta entidad representa un cliente en la base de datos.
 * 
 * Conceptos clave:
 * - @Entity: Le dice a JPA que esto es una tabla en BD
 * - @Table: Especifica el nombre exacto de la tabla
 * - @Id + @GeneratedValue: Clave primaria auto-incrementada
 * - @Lombok: Reduce código boilerplate
 *   - @Getter: Genera todos los getters
 *   - @Setter: Genera todos los setters
 *   - @NoArgsConstructor: Constructor sin argumentos (requerido por JPA)
 *   - @AllArgsConstructor: Constructor con todos los parámetros
 *   - @Builder: Patrón builder para crear instancias fácilmente
 *   - @ToString: Genera método toString()
 */
@Entity
@Table(name = "clientes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * CODIGO_UNICO: Identificador único del cliente
     * Este será encriptado en el BFF antes de ser enviado por la API
     */
    @Column(name = "codigo_unico", nullable = false, unique = true, length = 255)
    private String codigoUnico;

    @Column(name = "nombres", nullable = false, length = 100)
    private String nombres;

    @Column(name = "apellidos", nullable = false, length = 100)
    private String apellidos;

    @Column(name = "tipo_documento", nullable = false, length = 20)
    private String tipoDocumento;

    @Column(name = "numero_documento", nullable = false, unique = true, length = 50)
    private String numeroDocumento;

    /**
     * Timestamps automáticos:
     * - @CreationTimestamp: Se llena automáticamente en INSERT
     * - @UpdateTimestamp: Se actualiza automáticamente en UPDATE
     */
    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;
}
