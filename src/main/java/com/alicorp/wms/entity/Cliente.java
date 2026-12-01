package com.alicorp.wms.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "cliente")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private Integer idCliente;

    @Column(unique = true, nullable = false, length = 11)
    private String ruc;
    
    @Column(nullable = false, length = 100)
    private String nombre;
    
    @Column(nullable = false, length = 100)
    private String apellido;
    
    @Column(unique = true, nullable = false, length = 8)
    private String dni;
    
    @Column(name = "razon_social", nullable = false, length = 150)
    private String razonSocial;
    
    @Column(length = 100)
    private String distrito;
    
    @Column(nullable = false, length = 255)
    private String direccion;
    
    @Column(length = 255)
    private String referencia;
    
    @Column(nullable = false, length = 15)
    private String telefono;
    
    @Column(nullable = false)
    private Boolean estado;
    
    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;


    
    @PrePersist
    protected void onCreate() {
        this.fechaRegistro = LocalDateTime.now();
        if (this.estado == null) this.estado = true;
    }
}
