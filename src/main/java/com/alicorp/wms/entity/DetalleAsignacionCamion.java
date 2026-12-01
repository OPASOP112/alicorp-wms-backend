package com.alicorp.wms.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "detalle_asignacion_camion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleAsignacionCamion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle_asignacion")
    private Integer idDetalleAsignacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_asignacion_camion", nullable = false)
    private AsignacionCamion asignacionCamion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_orden", nullable = false)
    private Orden orden;
}
