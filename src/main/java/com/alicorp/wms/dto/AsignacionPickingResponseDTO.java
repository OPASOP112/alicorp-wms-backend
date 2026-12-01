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
public class AsignacionPickingResponseDTO {
    private Integer idAsignacion;
    private Integer idOrden;
    private String numeroOrden;
    private Integer idOperarioPicking;
    private String nombreOperarioPicking;
    private Integer idEncargado;
    private String nombreEncargado;
    private LocalDateTime fechaAsignacion;
    private LocalDateTime fechaFinalizacion;
    private String estado;
    private List<ListaRecoleccionResponseDTO> items;
}
