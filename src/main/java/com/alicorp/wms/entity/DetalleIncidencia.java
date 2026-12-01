package com.alicorp.wms.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "detalle_incidencia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleIncidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle_incidencia")
    private Integer idDetalleIncidencia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_incidencia", nullable = false)
    private Incidencia incidencia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @Column(name = "tipo_incidencia", nullable = false, length = 30)
    private String tipoIncidencia;

    @Column(name = "descripcion_detalle", length = 255)
    private String descripcionDetalle;
}
