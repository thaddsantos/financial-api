package com.financialapi.cliente.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * DTO: ClienteDTO
 * 
 * DTO = Data Transfer Object
 * 
 * ¿Por qué usar DTOs?
 * - Separamos la entidad JPA (Cliente) de lo que exponemos en la API
 * - Seguridad: No exponemos campos internos (ID, timestamps)
 * - Flexibilidad: Podemos cambiar BD sin afectar clientes API
 * - Claridad: Los DTOs muestran exactamente qué datos se transfieren
 * 
 * Nota: No incluimos 'id' ni 'fechaCreacion'/'fechaActualizacion'
 *       porque son internos (detalles de implementación)
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteDTO {

    private String codigoUnico;
    private String nombres;
    private String apellidos;
    private String tipoDocumento;
    private String numeroDocumento;
}
