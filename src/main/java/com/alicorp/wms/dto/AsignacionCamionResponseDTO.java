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
public class AsignacionCamionResponseDTO {
    private Integer idAsignacionCamion;
    private Integer idCamion;
    private String placaCamion;
    private Integer idEncargado;
    private String nombreEncargado;
    private LocalDateTime fechaAsignacion;
    private String turno;
    private String ruta;
    private String estado;
    private String observaciones;
    private List<OrdenResponseDTO> ordenesAsignadas;
}
