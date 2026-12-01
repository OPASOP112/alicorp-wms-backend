package com.alicorp.wms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntregaConfirmacionRequestDTO {

    @NotBlank(message = "El tipo de entrega es obligatorio (Total o Rechazada)")
    private String tipo;

    private String dniReceptor;
    private String nombreReceptor;
    private String ubicacionGps;
    private String motivoNoEntrega;
    private String descripcionNoEntrega;
    private String firmaDigital;
}

