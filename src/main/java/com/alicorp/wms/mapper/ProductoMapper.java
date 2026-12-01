package com.alicorp.wms.mapper;

import com.alicorp.wms.dto.ProductoResponseDTO;
import com.alicorp.wms.entity.Inventario;
import com.alicorp.wms.entity.Producto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductoMapper {
    
    @Mapping(source = "producto.idProducto", target = "idProducto")
    @Mapping(source = "producto.codigoGtin", target = "codigoGtin")
    @Mapping(source = "producto.nombre", target = "nombre")
    @Mapping(source = "producto.descripcion", target = "descripcion")
    @Mapping(source = "producto.categoria", target = "categoria")
    @Mapping(source = "producto.unidadMedida", target = "unidadMedida")
    @Mapping(source = "producto.precio", target = "precio")
    @Mapping(source = "producto.stockMinimo", target = "stockMinimo")
    @Mapping(source = "producto.estado", target = "estado")
    @Mapping(source = "inventario.stockDisponible", target = "stockDisponible")
    @Mapping(source = "inventario.stockReservado", target = "stockReservado")
    @Mapping(source = "inventario.ubicacionPasillo", target = "ubicacionPasillo")
    @Mapping(source = "inventario.ubicacionEstante", target = "ubicacionEstante")
    @Mapping(source = "inventario.ubicacionNivel", target = "ubicacionNivel")
    ProductoResponseDTO toDto(Producto producto, Inventario inventario);
}
