package com.alicorp.wms.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="parada_reparto") @Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ParadaReparto {
 @Id @Column(name="id_orden") private Integer idOrden;
 @Column(name="id_ruta",nullable=false) private Integer idRuta;
 @Column(nullable=false) private Integer secuencia;
}
