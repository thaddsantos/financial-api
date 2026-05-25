package com.financialapi.cliente.model.mapper;

import com.financialapi.cliente.model.dto.ClienteDTO;
import com.financialapi.cliente.model.entity.Cliente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClienteMapper {
    ClienteDTO toDTO(Cliente cliente);
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "fechaActualizacion", ignore = true)
    Cliente toEntity(ClienteDTO dto);
    ClienteDTO toDTO1(Cliente cliente);
}
