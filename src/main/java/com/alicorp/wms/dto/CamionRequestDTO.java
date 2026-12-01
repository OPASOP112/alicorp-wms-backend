package com.alicorp.wms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CamionRequestDTO {

    @NotBlank(message = "La placa es obligatoria")
    @Pattern(regexp = "^[A-Z0-9]{3}-[0-9]{3}$", message = "La placa debe tener formato ABC-123")
    private String placa;

    private String marca;
    private String modelo;
    private BigDecimal capacidadMaximaKg;
    private Integer capacidadMaximaBultos;
    private Integer idConductor;
}
