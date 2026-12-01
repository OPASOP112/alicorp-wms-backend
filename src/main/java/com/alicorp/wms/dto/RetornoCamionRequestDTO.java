package com.alicorp.wms.dto;
import lombok.Data;
import jakarta.validation.constraints.*;
@Data public class RetornoCamionRequestDTO {@NotBlank @Size(max=200) private String observaciones;}
