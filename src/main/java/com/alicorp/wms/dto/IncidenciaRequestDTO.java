package com.alicorp.wms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncidenciaRequestDTO {

    private Integer idOrden;

    private String etapa; // "Picking", "Consolidacion", "Despacho", "Entrega"

    @NotBlank(message = "El tipo de incidencia general es obligatorio")
    private String tipoIncidenciaGeneral;

    private String descripcion;

    private String observaciones;

    private List<DetalleIncidenciaRequestDTO> detalles;
}
