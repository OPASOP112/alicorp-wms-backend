package com.alicorp.wms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetalleIncidenciaResponseDTO {
    private Integer idDetalleIncidencia;
    private Integer idIncidencia;
    private Integer idProducto;
    private String nombreProducto;
    private String tipoIncidencia;
    private String descripcionDetalle;
}
