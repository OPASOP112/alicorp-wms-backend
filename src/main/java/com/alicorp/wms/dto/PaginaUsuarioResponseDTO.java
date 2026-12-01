package com.alicorp.wms.dto;
import lombok.*;
import java.util.List;
@Data @AllArgsConstructor @NoArgsConstructor
public class PaginaUsuarioResponseDTO {private List<UsuarioResponseDTO> contenido;private Integer numeroPagina;private Integer tamanoPagina;private Long totalRegistros;private Integer totalPaginas;}
