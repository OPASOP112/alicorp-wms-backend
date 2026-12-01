package com.alicorp.wms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "entrega")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Entrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_entrega")
    private Integer idEntrega;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_orden", nullable = false)
    private Orden orden;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ruta", nullable = false)
    private RutaEntrega ruta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_repartidor", nullable = false)
    private Usuario repartidor;

    @Column(nullable = false, length = 20)
    private String tipo;

    @Column(name = "dni_receptor", length = 8)
    private String dniReceptor;

    @Column(name = "nombre_receptor", length = 100)
    private String nombreReceptor;

    @Column(name = "fecha_entrega")
    private LocalDateTime fechaEntrega;

    @Column(name = "ubicacion_gps", length = 50)
    private String ubicacionGps;

    @Column(name = "motivo_no_entrega", length = 50)
    private String motivoNoEntrega;

    @Column(name = "descripcion_no_entrega", length = 255)
    private String descripcionNoEntrega;

    @Column(name = "firma_digital", length = 500)
    private String firmaDigital;

    @Column(nullable = false, length = 20)
    private String estado;

    @PrePersist
    protected void onCreate() {
        if (this.fechaEntrega == null) {
            this.fechaEntrega = LocalDateTime.now();
        }
        if (this.estado == null) {
            this.estado = "Entregado";
        }
    }
}
