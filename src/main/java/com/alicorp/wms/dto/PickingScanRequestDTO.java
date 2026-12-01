package com.alicorp.wms.dto;
@lombok.Data
public class PickingScanRequestDTO {
 @jakarta.validation.constraints.NotBlank private String codigo;
 @jakarta.validation.constraints.NotNull @jakarta.validation.constraints.Min(1) private Integer cantidad;
 @jakarta.validation.constraints.NotNull @jakarta.validation.constraints.Min(0) private Integer cantidadEsperada;
}
