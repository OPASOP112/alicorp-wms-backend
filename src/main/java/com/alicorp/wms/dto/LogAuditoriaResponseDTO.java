package com.alicorp.wms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogAuditoriaResponseDTO {
    private Integer idLog;
    private Integer idUsuario;
    private String accion;
    private String entidadAfectada;
    private Integer idEntidad;
    private String estadoAnterior;
    private String estadoNuevo;
    private LocalDateTime fechaHora;
    private String direccionIp;
    private String dispositivo;
    private String observaciones;
}
