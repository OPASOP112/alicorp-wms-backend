package com.alicorp.wms.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "producto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Integer idProducto;

    @Column(name = "codigo_gtin", unique = true, nullable = false, length = 50)
    private String codigoGtin;
    
    @Column(nullable = false, length = 150)
    private String nombre;
    
    @Column(length = 255)
    private String descripcion;
    
    @Column(length = 50)
    private String categoria;
    
    @Column(name = "unidad_medida", length = 20)
    private String unidadMedida;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal peso;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;
    
    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo;
    
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    
    @Column(nullable = false)
    private Boolean estado;

    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
        if (this.estado == null) this.estado = true;
        if (this.stockMinimo == null) this.stockMinimo = 0;
    }
}
