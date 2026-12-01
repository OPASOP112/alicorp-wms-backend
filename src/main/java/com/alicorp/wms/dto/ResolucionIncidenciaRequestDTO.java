package com.alicorp.wms.dto;
@lombok.Data
public class ResolucionIncidenciaRequestDTO {
 @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max=255) private String observaciones;
}
