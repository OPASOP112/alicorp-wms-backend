package com.alicorp.wms.dto;
@lombok.Data
public class UsuarioUpdateDTO {
 @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max=100) private String nombre;
 @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max=100) private String apellido;
 @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Pattern(regexp="[0-9]{8}") private String dni;
 @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Email @jakarta.validation.constraints.Size(max=150) private String email;
 @jakarta.validation.constraints.NotBlank private String rol;
}
