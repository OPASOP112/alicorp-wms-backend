package com.alicorp.wms.dto;
import lombok.*;
@Data @AllArgsConstructor @NoArgsConstructor
public class ParadaRepartoResponseDTO {
 private Integer idOrden;
 private Integer idRuta;
 private Integer secuencia;
 private java.time.LocalDate fechaRuta;
 private Integer idCamion;
 private String placa;
 private String numeroOrden;
 private String cliente;
 private String direccion;
 private String estado;
}
