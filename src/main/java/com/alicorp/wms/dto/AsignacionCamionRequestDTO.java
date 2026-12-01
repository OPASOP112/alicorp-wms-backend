package com.alicorp.wms.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AsignacionCamionRequestDTO {

    @NotNull(message = "El ID del camión es obligatorio")
    private Integer idCamion;

    private String turno;
    private String ruta;
    private String observaciones;

    @NotEmpty(message = "Debe asignar al menos una orden al camión")
    private List<Integer> ordenesIds;
}
