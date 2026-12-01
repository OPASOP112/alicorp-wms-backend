package com.alicorp.wms.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ClienteResponseDTO {
    private Integer idCliente;
    private String ruc;
    private String nombre;
    private String apellido;
    private String dni;
    private String razonSocial;
    private String distrito;
    private String direccion;
    private String referencia;
    private String telefono;
    private Boolean estado;
    private LocalDateTime fechaRegistro;
}
