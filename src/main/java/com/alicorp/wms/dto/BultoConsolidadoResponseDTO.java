package com.alicorp.wms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BultoConsolidadoResponseDTO {
    private Integer idBulto;
    private Integer idOrden;
    private String numeroOrden;
    private String codigoBulto;
    private String codigoBarrasBase64;
    private Integer cantidadTotalProductos;
    private BigDecimal pesoTotal;
    private Integer idOperarioConsolidacion;
    private String nombreOperarioConsolidacion;
    private LocalDateTime fechaConsolidacion;
    private String estado;
    private String observaciones;
}
