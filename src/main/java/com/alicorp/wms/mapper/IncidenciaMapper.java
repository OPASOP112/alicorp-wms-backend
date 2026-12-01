package com.alicorp.wms.mapper;

import com.alicorp.wms.dto.DetalleIncidenciaResponseDTO;
import com.alicorp.wms.dto.IncidenciaResponseDTO;
import com.alicorp.wms.entity.DetalleIncidencia;
import com.alicorp.wms.entity.Incidencia;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IncidenciaMapper {

    @Mapping(source = "orden.idOrden", target = "idOrden")
    @Mapping(source = "orden.numeroOrden", target = "numeroOrden")
    @Mapping(source = "usuarioReporta.idUsuario", target = "idUsuarioReporta")
    @Mapping(expression = "java(incidencia.getUsuarioReporta() != null ? incidencia.getUsuarioReporta().getNombre() + ' ' + incidencia.getUsuarioReporta().getApellido() : null)", target = "nombreUsuarioReporta")
    @Mapping(source = "usuarioResuelve.idUsuario", target = "idUsuarioResuelve")
    @Mapping(expression = "java(incidencia.getUsuarioResuelve() != null ? incidencia.getUsuarioResuelve().getNombre() + ' ' + incidencia.getUsuarioResuelve().getApellido() : null)", target = "nombreUsuarioResuelve")
    @Mapping(target = "detalles", ignore = true)
    IncidenciaResponseDTO toDto(Incidencia incidencia);

    @Mapping(source = "incidencia.idIncidencia", target = "idIncidencia")
    @Mapping(source = "producto.idProducto", target = "idProducto")
    @Mapping(source = "producto.nombre", target = "nombreProducto")
    DetalleIncidenciaResponseDTO toDetalleDto(DetalleIncidencia detalle);

    List<DetalleIncidenciaResponseDTO> toDetalleDtoList(List<DetalleIncidencia> detalles);
}
