package com.alicorp.wms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GuiaRemisionResponseDTO {
    private Integer idGrr;
    private Integer idOrden;
    private String numeroOrden;
    private String numeroGrr;
    private String codigoUnicoVerificacion;
    private LocalDate fechaEmision;
    private LocalTime horaEmision;
    private Integer idCamion;
    private String placaCamion;
    private String nombreConductor;
    private String dniConductor;
    private String puntoPartida;
    private String puntoLlegada;
    private BigDecimal montoTotal;
    private String estado;
    private String rutaPdf;
}
