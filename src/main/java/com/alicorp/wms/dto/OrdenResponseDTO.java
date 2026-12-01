package com.alicorp.wms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrdenResponseDTO {
    private Integer idOrden;
    private String numeroOrden;
    private Integer idCliente;
    private String razonSocialCliente;
    private String nombreCliente;
    private Integer idUsuarioVentas;
    private String nombreUsuarioVentas;
    private BigDecimal montoTotal;
    private String estado;
    private String prioridad;
    private String observaciones;
    private LocalDateTime fechaOrden;
    private LocalDateTime fechaConfirmacion;
    private LocalDateTime fechaEntregaEstimada;
    private LocalDateTime fechaEntregaReal;
    private List<DetalleOrdenResponseDTO> detalles;
}
