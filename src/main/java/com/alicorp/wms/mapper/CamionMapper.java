package com.alicorp.wms.mapper;

import com.alicorp.wms.dto.CamionResponseDTO;
import com.alicorp.wms.entity.Camion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CamionMapper {

    @Mapping(source = "conductor.idUsuario", target = "idConductor")
    @Mapping(expression = "java(camion.getConductor() != null ? camion.getConductor().getNombre() + ' ' + camion.getConductor().getApellido() : null)", target = "nombreConductor")
    CamionResponseDTO toDto(Camion camion);

    List<CamionResponseDTO> toDtoList(List<Camion> camiones);
}
