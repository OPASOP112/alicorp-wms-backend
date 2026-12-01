package com.alicorp.wms.dto;
import lombok.*;
import java.util.List;
@Data @AllArgsConstructor @NoArgsConstructor
public class PaginaProductoResponseDTO {private List<ProductoResponseDTO> contenido;private Integer numeroPagina;private Integer tamanoPagina;private Long totalRegistros;private Integer totalPaginas;}
