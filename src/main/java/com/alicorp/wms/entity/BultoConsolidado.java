package com.alicorp.wms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bulto_consolidado")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BultoConsolidado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bulto")
    private Integer idBulto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_orden", nullable = false)
    private Orden orden;

    @Column(name = "codigo_bulto", nullable = false, length = 30, unique = true)
    private String codigoBulto;

    @Column(name = "cantidad_total_productos", nullable = false)
    private Integer cantidadTotalProductos;

    @Column(name = "peso_total", precision = 10, scale = 2)
    private BigDecimal pesoTotal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_operario_consolidacion", nullable = false)
    private Usuario operarioConsolidacion;

    @Column(name = "fecha_consolidacion", nullable = false)
    private LocalDateTime fechaConsolidacion;

    @Column(nullable = false, length = 30)
    private String estado;

    @Column(length = 255)
    private String observaciones;

    @PrePersist
    protected void onCreate() {
        if (this.fechaConsolidacion == null) {
            this.fechaConsolidacion = LocalDateTime.now();
        }
        if (this.estado == null) {
            this.estado = "Empaquetado";
        }
    }
}
