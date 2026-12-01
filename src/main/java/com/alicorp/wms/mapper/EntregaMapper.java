package com.alicorp.wms.mapper;

import com.alicorp.wms.dto.EntregaResponseDTO;
import com.alicorp.wms.entity.Entrega;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EntregaMapper {

    @Mapping(source = "orden.idOrden", target = "idOrden")
    @Mapping(source = "orden.numeroOrden", target = "numeroOrden")
    @Mapping(source = "ruta.idRuta", target = "idRuta")
    @Mapping(source = "repartidor.idUsuario", target = "idRepartidor")
    @Mapping(expression = "java(entrega.getRepartidor() != null ? entrega.getRepartidor().getNombre() + ' ' + entrega.getRepartidor().getApellido() : null)", target = "nombreRepartidor")
    EntregaResponseDTO toDto(Entrega entrega);

    List<EntregaResponseDTO> toDtoList(List<Entrega> entregas);
}
