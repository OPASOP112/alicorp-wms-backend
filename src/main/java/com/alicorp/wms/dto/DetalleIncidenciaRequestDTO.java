package com.alicorp.wms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetalleIncidenciaRequestDTO {

    @NotNull(message = "El ID del producto afectado es obligatorio")
    private Integer idProducto;

    @NotBlank(message = "El tipo de incidencia específica es obligatorio")
    private String tipoIncidencia;

    private String descripcionDetalle;
}
