package com.alicorp.wms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductoDTO {
    private Integer idProducto;
    
    @NotBlank
    private String codigoGtin;
    
    @NotBlank
    private String nombre;
    
    private String descripcion;
    private String categoria;
    private String unidadMedida;
    private BigDecimal peso;
    
    @NotNull
    @Min(value = 0)
    private BigDecimal precio;
    
    @NotNull
    @Min(value = 0)
    private Integer stockMinimo;
    
    private Boolean estado;
    
    private Integer stockDisponible;
    private String ubicacionPasillo;
    private String ubicacionEstante;
    private String ubicacionNivel;
}
