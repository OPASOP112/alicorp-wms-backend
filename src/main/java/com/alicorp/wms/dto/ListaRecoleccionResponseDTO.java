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
public class ListaRecoleccionResponseDTO {
    private Integer idLista;
    private Integer idAsignacion;
    private Integer idOrden;
    private String numeroOrden;
    private Integer idProducto;
    private String nombreProducto;
    private String codigoGtin;
    private Integer cantidadSolicitada;
    private Integer cantidadRecolectada;
    private String ubicacionPasillo;
    private String ubicacionEstante;
    private String ubicacionNivel;
    private String estado;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
}
