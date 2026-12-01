package com.alicorp.wms.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orden")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Orden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_orden")
    private Integer idOrden;

    @Column(name = "numero_orden", length = 20)
    private String numeroOrden;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_ventas", nullable = false)
    private Usuario usuarioVentas;
    
    @Column(name = "fecha_orden", nullable = false, updatable = false)
    private LocalDateTime fechaOrden;
    
    @Column(name = "fecha_confirmacion")
    private LocalDateTime fechaConfirmacion;
    
    @Column(name = "fecha_entrega_estimada")
    private LocalDateTime fechaEntregaEstimada;
    
    @Column(name = "fecha_entrega_real")
    private LocalDateTime fechaEntregaReal;
    
    @Column(name = "monto_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoTotal;
    
    @Column(nullable = false, length = 20)
    private String estado;
    
    @Column(length = 10)
    private String prioridad;
    
    @Column(length = 255)
    private String observaciones;

    @PrePersist
    protected void onCreate() {
        if (this.fechaOrden == null) {
            this.fechaOrden = LocalDateTime.now();
        }
        if (this.estado == null) {
            this.estado = "Confirmado";
        }
        if (this.fechaConfirmacion == null && !"Borrador".equalsIgnoreCase(this.estado)) {
            this.fechaConfirmacion = LocalDateTime.now();
        }
    }
}
