package com.alicorp.wms.dto;
import lombok.*;
import java.util.List;
@Data @AllArgsConstructor @NoArgsConstructor
public class PaginaClienteResponseDTO {private List<ClienteResponseDTO> contenido;private Integer numeroPagina;private Integer tamanoPagina;private Long totalRegistros;private Integer totalPaginas;}
