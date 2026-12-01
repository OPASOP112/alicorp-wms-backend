package com.alicorp.wms.dto;
import java.time.LocalDateTime;
@lombok.Data
public class VerificacionProductoResponseDTO {
 private Integer idProducto;
 private String nombreProducto;
 private String codigoGtin;
 private Integer cantidadSolicitada;
 private Integer cantidadVerificada;
}
