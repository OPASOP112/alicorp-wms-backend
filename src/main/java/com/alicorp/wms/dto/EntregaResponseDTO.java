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
public class EntregaResponseDTO {
    private Integer idEntrega;
    private Integer idOrden;
    private String numeroOrden;
    private Integer idRuta;
    private Integer idRepartidor;
    private String nombreRepartidor;
    private String tipo;
    private String dniReceptor;
    private String nombreReceptor;
    private LocalDateTime fechaEntrega;
    private String ubicacionGps;
    private String motivoNoEntrega;
    private String descripcionNoEntrega;
    private String firmaDigital;
    private String estado;
}
