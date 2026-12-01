package com.alicorp.wms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "lista_recoleccion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ListaRecoleccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lista")
    private Integer idLista;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_asignacion", nullable = false)
    private AsignacionPicking asignacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_orden", nullable = false)
    private Orden orden;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @Column(name = "cantidad_solicitada", nullable = false)
    private Integer cantidadSolicitada;

    @Column(name = "cantidad_recolectada", nullable = false)
    private Integer cantidadRecolectada;

    @Column(name = "ubicacion_pasillo", length = 10)
    private String ubicacionPasillo;

    @Column(name = "ubicacion_estante", length = 10)
    private String ubicacionEstante;

    @Column(name = "ubicacion_nivel", length = 10)
    private String ubicacionNivel;

    @Column(nullable = false, length = 30)
    private String estado;

    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;

    @PrePersist
    protected void onCreate() {
        if (this.cantidadRecolectada == null) {
            this.cantidadRecolectada = 0;
        }
        if (this.estado == null) {
            this.estado = "Pendiente";
        }
    }
}
