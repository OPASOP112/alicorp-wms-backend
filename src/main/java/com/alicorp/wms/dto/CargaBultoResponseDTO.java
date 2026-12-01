package com.alicorp.wms.dto;
import java.time.LocalDateTime;
@lombok.Data
public class CargaBultoResponseDTO {
 private Integer idBulto;
 private Integer idOrden;
 private String numeroOrden;
 private String codigoBulto;
 private Integer idCamion;
 private Boolean cargado;
 private LocalDateTime fechaCarga;
}
