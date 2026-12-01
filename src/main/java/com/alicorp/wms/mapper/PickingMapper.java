package com.alicorp.wms.mapper;

import com.alicorp.wms.dto.AsignacionPickingResponseDTO;
import com.alicorp.wms.dto.ListaRecoleccionResponseDTO;
import com.alicorp.wms.entity.AsignacionPicking;
import com.alicorp.wms.entity.ListaRecoleccion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PickingMapper {

    @Mapping(source = "orden.idOrden", target = "idOrden")
    @Mapping(source = "orden.numeroOrden", target = "numeroOrden")
    @Mapping(source = "operarioPicking.idUsuario", target = "idOperarioPicking")
    @Mapping(expression = "java(asignacion.getOperarioPicking() != null ? asignacion.getOperarioPicking().getNombre() + ' ' + asignacion.getOperarioPicking().getApellido() : null)", target = "nombreOperarioPicking")
    @Mapping(source = "encargado.idUsuario", target = "idEncargado")
    @Mapping(expression = "java(asignacion.getEncargado() != null ? asignacion.getEncargado().getNombre() + ' ' + asignacion.getEncargado().getApellido() : null)", target = "nombreEncargado")
    @Mapping(target = "items", ignore = true)
    AsignacionPickingResponseDTO toDto(AsignacionPicking asignacion);

    @Mapping(source = "asignacion.idAsignacion", target = "idAsignacion")
    @Mapping(source = "orden.idOrden", target = "idOrden")
    @Mapping(source = "orden.numeroOrden", target = "numeroOrden")
    @Mapping(source = "producto.idProducto", target = "idProducto")
    @Mapping(source = "producto.nombre", target = "nombreProducto")
    @Mapping(source = "producto.codigoGtin", target = "codigoGtin")
    ListaRecoleccionResponseDTO toDto(ListaRecoleccion item);

    List<ListaRecoleccionResponseDTO> toDtoList(List<ListaRecoleccion> items);
}
