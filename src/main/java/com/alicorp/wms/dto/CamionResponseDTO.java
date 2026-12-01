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
public class CamionResponseDTO {
    private Integer idCamion;
    private String placa;
    private String marca;
    private String modelo;
    private BigDecimal capacidadMaximaKg;
    private Integer capacidadMaximaBultos;
    private Integer idConductor;
    private String nombreConductor;
    private String estado;
    private LocalDateTime fechaRegistro;
}
