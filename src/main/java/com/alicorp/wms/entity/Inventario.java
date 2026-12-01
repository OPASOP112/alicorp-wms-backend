package com.alicorp.wms.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "inventario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_inventario")
    private Integer idInventario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;
    
    @Column(name = "stock_disponible", nullable = false)
    private Integer stockDisponible;

    @Column(name = "stock_reservado", nullable = false)
    @Builder.Default
    private Integer stockReservado = 0;
    
    @Column(name = "ubicacion_pasillo", length = 10)
    private String ubicacionPasillo;
    
    @Column(name = "ubicacion_estante", length = 10)
    private String ubicacionEstante;
    
    @Column(name = "ubicacion_nivel", length = 10)
    private String ubicacionNivel;

    @PrePersist
    protected void onCreate() {
        if (this.stockDisponible == null) {
            this.stockDisponible = 0;
        }
        if (this.stockReservado == null) {
            this.stockReservado = 0;
        }
    }
}
