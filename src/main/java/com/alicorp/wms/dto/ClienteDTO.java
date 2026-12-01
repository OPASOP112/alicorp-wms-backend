package com.alicorp.wms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ClienteDTO {
    private Integer idCliente;
    
    @NotBlank(message = "El RUC es obligatorio")
    @Size(min = 11, max = 11, message = "El RUC debe tener 11 dígitos")
    private String ruc;
    
    @NotBlank
    private String nombre;
    
    @NotBlank
    private String apellido;
    
    @NotBlank
    @Size(min = 8, max = 8, message = "El DNI debe tener 8 dígitos")
    private String dni;
    
    @NotBlank
    private String razonSocial;
    
    private String distrito;
    
    @NotBlank
    private String direccion;
    
    private String referencia;
    
    @NotBlank
    private String telefono;
    
    private Boolean estado;
}
