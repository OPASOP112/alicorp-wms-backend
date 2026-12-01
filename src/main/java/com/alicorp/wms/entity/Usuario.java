package com.alicorp.wms.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    private String nombre;
    private String apellido;
    
    @Column(unique = true)
    private String dni;
    
    @Column(unique = true)
    private String email;
    
    @Column(unique = true)
    private String username;
    
    @Column(name = "contrasena_hash")
    private String contrasenaHash;
    
    private String rol;
    
    private Boolean estado;
    
    @Column(name = "intentos_fallidos")
    private Integer intentosFallidos;
    
    @Column(name = "bloqueado_hasta")
    private LocalDateTime bloqueadoHasta;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creado_por")
    private Usuario creadoPor;
    
    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;
    
    @Column(name = "ultimo_acceso")
    private LocalDateTime ultimoAcceso;

    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
        if (this.estado == null) this.estado = true;
        if (this.intentosFallidos == null) this.intentosFallidos = 0;
    }
}
