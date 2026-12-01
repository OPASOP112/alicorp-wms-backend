package com.alicorp.wms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DetalleOrdenRequestDTO {

    private ProductoDTO producto;
    private Integer idProducto;
    
    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser como mínimo 1")
    private Integer cantidad;

    // Obtiene el ID del producto priorizando el objeto anidado
    public Integer getEffectiveProductoId() {
        if (producto != null && producto.getIdProducto() != null) {
            return producto.getIdProducto();
        }
        return idProducto;
    }
}
