package com.alicorp.wms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncidenciaResponseDTO {
    private Integer idIncidencia;
    private Integer idOrden;
    private String numeroOrden;
    private Integer idUsuarioReporta;
    private String nombreUsuarioReporta;
    private String etapa;
    private String tipoIncidenciaGeneral;
    private String descripcion;
    private LocalDateTime fechaRegistro;
    private String estado;
    private Integer idUsuarioResuelve;
    private String nombreUsuarioResuelve;
    private LocalDateTime fechaResolucion;
    private String observaciones;
    private List<DetalleIncidenciaResponseDTO> detalles;
}
