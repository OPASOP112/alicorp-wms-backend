package com.alicorp.wms.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class DetalleOrdenResponseDTO {
    private Integer idDetalle;
    private Integer idProducto;
    private String nombreProducto;
    private String codigoGtin;
    private Integer cantidadSolicitada;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;
}
