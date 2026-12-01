package com.alicorp.wms.mapper;

import com.alicorp.wms.dto.ReporteProductividadResponseDTO;
import com.alicorp.wms.entity.ReporteProductividad;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ReporteProductividadMapper {

    ReporteProductividadResponseDTO toDto(ReporteProductividad reporte);

    List<ReporteProductividadResponseDTO> toDtoList(List<ReporteProductividad> reportes);
}
