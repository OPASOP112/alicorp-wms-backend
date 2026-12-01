package com.alicorp.wms.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class OrdenRequestDTO {
    @NotNull(message = "ID del cliente es obligatorio")
    private Integer idCliente;
    
    // Identidad determinada por Spring Security; se conserva el campo por compatibilidad.
    private Integer idUsuarioVentas;
    
    private String prioridad;
    private String observaciones;
    
    @NotEmpty(message = "Debe haber al menos un detalle de orden")
    private List<DetalleOrdenRequestDTO> detalles;
}

