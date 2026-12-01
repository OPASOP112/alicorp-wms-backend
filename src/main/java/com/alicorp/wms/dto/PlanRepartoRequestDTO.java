package com.alicorp.wms.dto;
import lombok.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
@Data public class PlanRepartoRequestDTO {
 @NotNull @Positive private Integer idCamion;
 @NotNull @FutureOrPresent private LocalDate fechaRuta;
 @NotEmpty @Size(max=200) private List<@NotNull @Positive Integer> ordenesIds;
}
