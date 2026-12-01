package com.alicorp.wms.mapper;

import com.alicorp.wms.dto.AsignacionCamionResponseDTO;
import com.alicorp.wms.dto.GuiaRemisionResponseDTO;
import com.alicorp.wms.entity.AsignacionCamion;
import com.alicorp.wms.entity.GuiaRemision;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DespachoMapper {

    @Mapping(source = "camion.idCamion", target = "idCamion")
    @Mapping(source = "camion.placa", target = "placaCamion")
    @Mapping(source = "encargado.idUsuario", target = "idEncargado")
    @Mapping(expression = "java(asignacion.getEncargado() != null ? asignacion.getEncargado().getNombre() + ' ' + asignacion.getEncargado().getApellido() : null)", target = "nombreEncargado")
    @Mapping(target = "ordenesAsignadas", ignore = true)
    AsignacionCamionResponseDTO toDto(AsignacionCamion asignacion);

    @Mapping(source = "orden.idOrden", target = "idOrden")
    @Mapping(source = "orden.numeroOrden", target = "numeroOrden")
    @Mapping(source = "camion.idCamion", target = "idCamion")
    @Mapping(source = "camion.placa", target = "placaCamion")
    GuiaRemisionResponseDTO toDto(GuiaRemision guia);
}
