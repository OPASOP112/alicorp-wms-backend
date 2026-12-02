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
public class PronosticoDemandaResponseDTO {
    private String modelo;
    private String periodo;
    private Integer horizonte;
    private Integer semanasHistoricas;
    private LocalDateTime desde;
    private LocalDateTime hasta;
    private LocalDateTime fechaGeneracion;
    private boolean datosSuficientes;
    private String mensaje;
    private List<PronosticoProductoDTO> productos;
}