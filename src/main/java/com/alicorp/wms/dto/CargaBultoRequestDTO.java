package com.alicorp.wms.dto;
import java.time.LocalDateTime;
@lombok.Data
public class CargaBultoRequestDTO {
 @jakarta.validation.constraints.NotBlank private String codigoBulto;
}
