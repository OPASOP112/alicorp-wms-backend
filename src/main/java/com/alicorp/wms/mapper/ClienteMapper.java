package com.alicorp.wms.mapper;

import com.alicorp.wms.dto.ClienteResponseDTO;
import com.alicorp.wms.entity.Cliente;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ClienteMapper {
    ClienteResponseDTO toDto(Cliente cliente);
}
