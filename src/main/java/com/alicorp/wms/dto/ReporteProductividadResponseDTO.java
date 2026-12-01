package com.alicorp.wms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReporteProductividadResponseDTO {
    private Integer idReporte;
    private Integer idOperario;
    private String nombreOperario;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Integer pedidosCompletados;
    private BigDecimal tiempoPromedioPorPedido;
    private Integer incidenciasRegistradas;
    private Integer productosRecolectados;
    private LocalDateTime fechaGeneracion;
    private Integer idUsuarioGenera;
    private String formato;
}
