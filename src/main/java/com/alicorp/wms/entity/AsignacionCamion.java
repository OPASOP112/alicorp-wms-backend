package com.alicorp.wms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "asignacion_camion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsignacionCamion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asignacion_camion")
    private Integer idAsignacionCamion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_camion", nullable = false)
    private Camion camion;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_conductor_asignado")
    private Usuario conductorAsignado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_encargado", nullable = false)
    private Usuario encargado;

    @Column(name = "fecha_asignacion", nullable = false)
    private LocalDateTime fechaAsignacion;

    @Column(length = 20)
    private String turno;

    @Column(length = 100)
    private String ruta;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(length = 255)
    private String observaciones;

    @PrePersist
    protected void onCreate() {
        if (this.fechaAsignacion == null) {
            this.fechaAsignacion = LocalDateTime.now();
        }
        if (this.estado == null) {
            this.estado = "Asignado";
        }
    }
}
