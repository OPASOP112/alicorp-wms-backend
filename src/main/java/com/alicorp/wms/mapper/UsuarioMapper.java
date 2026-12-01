package com.alicorp.wms.mapper;

import com.alicorp.wms.dto.UsuarioResponseDTO;
import com.alicorp.wms.entity.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UsuarioMapper {

    @Mapping(target = "creadoPorId", source = "creadoPor.idUsuario")
    UsuarioResponseDTO toDto(Usuario usuario);

    List<UsuarioResponseDTO> toDtoList(List<Usuario> usuarios);
}
