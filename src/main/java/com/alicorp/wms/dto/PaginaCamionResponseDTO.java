package com.alicorp.wms.dto;
import lombok.*;
import java.util.List;
@Data @AllArgsConstructor @NoArgsConstructor
public class PaginaCamionResponseDTO {private List<CamionResponseDTO> contenido;private Integer numeroPagina;private Integer tamanoPagina;private Long totalRegistros;private Integer totalPaginas;}
