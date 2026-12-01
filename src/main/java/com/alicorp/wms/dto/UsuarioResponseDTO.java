package com.alicorp.wms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponseDTO {
    private Integer idUsuario;
    private String nombre;
    private String apellido;
    private String dni;
    private String email;
    private String username;
    private String rol;
    private Boolean estado;
    private Integer creadoPorId;
    private LocalDateTime fechaCreacion;
    private LocalDateTime ultimoAcceso;
}
