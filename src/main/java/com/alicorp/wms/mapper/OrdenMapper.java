package com.alicorp.wms.mapper;

import com.alicorp.wms.dto.DetalleOrdenResponseDTO;
import com.alicorp.wms.dto.OrdenResponseDTO;
import com.alicorp.wms.entity.DetalleOrden;
import com.alicorp.wms.entity.Orden;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrdenMapper {

    @Mapping(source = "cliente.idCliente", target = "idCliente")
    @Mapping(source = "cliente.razonSocial", target = "razonSocialCliente")
    @Mapping(source = "cliente.nombre", target = "nombreCliente")
    @Mapping(source = "usuarioVentas.idUsuario", target = "idUsuarioVentas")
    @Mapping(expression = "java(orden.getUsuarioVentas() != null ? orden.getUsuarioVentas().getNombre() + ' ' + orden.getUsuarioVentas().getApellido() : null)", target = "nombreUsuarioVentas")
    @Mapping(target = "detalles", ignore = true)
    OrdenResponseDTO toDto(Orden orden);

    @Mapping(source = "orden.cliente.idCliente", target = "idCliente")
    @Mapping(source = "orden.cliente.razonSocial", target = "razonSocialCliente")
    @Mapping(source = "orden.cliente.nombre", target = "nombreCliente")
    @Mapping(source = "orden.usuarioVentas.idUsuario", target = "idUsuarioVentas")
    @Mapping(expression = "java(orden.getUsuarioVentas() != null ? orden.getUsuarioVentas().getNombre() + ' ' + orden.getUsuarioVentas().getApellido() : null)", target = "nombreUsuarioVentas")
    @Mapping(source = "detalles", target = "detalles")
    OrdenResponseDTO toDto(Orden orden, List<DetalleOrden> detalles);

    @Mapping(source = "producto.idProducto", target = "idProducto")
    @Mapping(source = "producto.nombre", target = "nombreProducto")
    @Mapping(source = "producto.codigoGtin", target = "codigoGtin")
    @Mapping(target = "subtotal", expression = "java(detalle.getPrecioUnitario() != null && detalle.getCantidadSolicitada() != null ? detalle.getPrecioUnitario().multiply(java.math.BigDecimal.valueOf(detalle.getCantidadSolicitada())) : java.math.BigDecimal.ZERO)")
    DetalleOrdenResponseDTO toDetalleDto(DetalleOrden detalle);

    List<DetalleOrdenResponseDTO> toDetalleDtoList(List<DetalleOrden> detalles);
}
