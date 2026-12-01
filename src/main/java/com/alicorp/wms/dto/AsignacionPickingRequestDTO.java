package com.alicorp.wms.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AsignacionPickingRequestDTO {

    @NotNull(message = "El ID del operario de picking es obligatorio")
    private Integer idOperarioPicking;
}
