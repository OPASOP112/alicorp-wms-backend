package com.alicorp.wms.mapper;

import com.alicorp.wms.dto.LogAuditoriaResponseDTO;
import com.alicorp.wms.entity.LogAuditoria;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LogAuditoriaMapper {
    LogAuditoriaResponseDTO toDto(LogAuditoria log);
    List<LogAuditoriaResponseDTO> toDtoList(List<LogAuditoria> logs);
}
