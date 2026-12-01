package com.alicorp.wms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "ruta_entrega")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RutaEntrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ruta")
    private Integer idRuta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_camion", nullable = false)
    private Camion camion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_repartidor", nullable = false)
    private Usuario repartidor;

    @Column(name = "fecha_ruta", nullable = false)
    private LocalDate fechaRuta;

    @Column(length = 20)
    private String turno;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(length = 255)
    private String observaciones;

    @PrePersist
    protected void onCreate() {
        if (this.fechaRuta == null) {
            this.fechaRuta = LocalDate.now();
        }
        if (this.estado == null) {
            this.estado = "En Curso";
        }
    }
}
