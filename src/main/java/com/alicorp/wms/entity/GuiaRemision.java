package com.alicorp.wms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "guia_remision")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GuiaRemision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_grr")
    private Integer idGrr;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_orden", nullable = false)
    private Orden orden;

    @Column(name = "numero_grr", nullable = false, unique = true, length = 20)
    private String numeroGrr;

    @Column(name = "codigo_unico_verificacion", nullable = false, length = 100)
    private String codigoUnicoVerificacion;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;

    @Column(name = "hora_emision", nullable = false)
    private LocalTime horaEmision;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_camion", nullable = false)
    private Camion camion;

    @Column(name = "nombre_conductor", length = 100)
    private String nombreConductor;

    @Column(name = "dni_conductor", length = 8)
    private String dniConductor;

    @Column(name = "punto_partida", length = 150)
    private String puntoPartida;

    @Column(name = "punto_llegada", length = 150)
    private String puntoLlegada;

    @Column(name = "monto_total", precision = 10, scale = 2)
    private BigDecimal montoTotal;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(name = "ruta_pdf", length = 255)
    private String rutaPdf;

    @PrePersist
    protected void onCreate() {
        if (this.fechaEmision == null) {
            this.fechaEmision = LocalDate.now();
        }
        if (this.horaEmision == null) {
            this.horaEmision = LocalTime.now();
        }
        if (this.estado == null) {
            this.estado = "Emitida";
        }
    }
}
