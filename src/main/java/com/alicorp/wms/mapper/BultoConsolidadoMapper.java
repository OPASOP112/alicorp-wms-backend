package com.alicorp.wms.mapper;

import com.alicorp.wms.dto.BultoConsolidadoResponseDTO;
import com.alicorp.wms.entity.BultoConsolidado;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BultoConsolidadoMapper {

    @Mapping(source = "orden.idOrden", target = "idOrden")
    @Mapping(source = "orden.numeroOrden", target = "numeroOrden")
    @Mapping(source = "operarioConsolidacion.idUsuario", target = "idOperarioConsolidacion")
    @Mapping(expression = "java(bulto.getOperarioConsolidacion() != null ? bulto.getOperarioConsolidacion().getNombre() + ' ' + bulto.getOperarioConsolidacion().getApellido() : null)", target = "nombreOperarioConsolidacion")
    BultoConsolidadoResponseDTO toDto(BultoConsolidado bulto);

    List<BultoConsolidadoResponseDTO> toDtoList(List<BultoConsolidado> bultos);
}
