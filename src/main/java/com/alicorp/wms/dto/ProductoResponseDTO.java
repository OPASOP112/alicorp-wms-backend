package com.alicorp.wms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductoResponseDTO {
    private Integer idProducto;
    private String codigoGtin;
    private String nombre;
    private String descripcion;
    private String categoria;
    private String unidadMedida;
    private BigDecimal precio;
    private BigDecimal peso;
    private Integer stockMinimo;
    private Boolean estado;
    private Integer stockDisponible;
    private Integer stockReservado;
    private Integer stockFisico;
    private String ubicacionPasillo;
    private String ubicacionEstante;
    private String ubicacionNivel;
    private String estadoStock; // RNF-24: "SIN_STOCK", "BAJO_STOCK", "DISPONIBLE"
}
