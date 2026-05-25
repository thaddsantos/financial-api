package com.financialapi.productos.model.mapper;

import com.financialapi.productos.model.dto.ProductoFinancieroDTO;
import com.financialapi.productos.model.entity.ProductoFinanciero;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductoFinancieroMapper {
    ProductoFinancieroDTO toDTO(ProductoFinanciero producto);
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "codigoUnicoCliente", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "fechaActualizacion", ignore = true)
    ProductoFinanciero toEntity(ProductoFinancieroDTO dto);
}
