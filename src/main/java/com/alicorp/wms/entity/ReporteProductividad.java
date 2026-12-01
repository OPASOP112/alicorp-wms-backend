package com.alicorp.wms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reporte_productividad")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporteProductividad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reporte")
    private Integer idReporte;

    @Column(name = "id_operario", nullable = false)
    private Integer idOperario;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "pedidos_completados", nullable = false)
    private Integer pedidosCompletados;

    @Column(name = "tiempo_promedio_por_pedido", precision = 10, scale = 2)
    private BigDecimal tiempoPromedioPorPedido;

    @Column(name = "incidencias_registradas", nullable = false)
    private Integer incidenciasRegistradas;

    @Column(name = "productos_recolectados", nullable = false)
    private Integer productosRecolectados;

    @Column(name = "fecha_generacion", nullable = false)
    private LocalDateTime fechaGeneracion;

    @Column(name = "id_usuario_genera", nullable = false)
    private Integer idUsuarioGenera;

    @Column(length = 10)
    private String formato;

    @PrePersist
    protected void onCreate() {
        if (this.fechaGeneracion == null) {
            this.fechaGeneracion = LocalDateTime.now();
        }
        if (this.pedidosCompletados == null) {
            this.pedidosCompletados = 0;
        }
        if (this.incidenciasRegistradas == null) {
            this.incidenciasRegistradas = 0;
        }
        if (this.productosRecolectados == null) {
            this.productosRecolectados = 0;
        }
        if (this.formato == null) {
            this.formato = "JSON";
        }
    }
}
