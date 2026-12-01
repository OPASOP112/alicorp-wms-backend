package com.alicorp.wms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Resultado del pronóstico de demanda por producto (regresión lineal semanal).
 * <p><strong>CU:</strong> Pronóstico de demanda · <strong>RF/RNF:</strong> analítica de demanda (ML regresión lineal).</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PronosticoDemandaResponseDTO {
    /** Periodicidad del modelo. Valor fijo actual: "SEMANAL". */
    private String periodo;
    /** Número de semanas proyectadas. */
    private Integer horizonte;
    /** Semanas de historia usadas como base del modelo. */
    private Integer semanasHistoricas;
    private LocalDateTime desde;
    private LocalDateTime hasta;
    private LocalDateTime fechaGeneracion;
    /** false cuando la historia registrada es insuficiente para ajustar el modelo. */
    private boolean datosSuficientes;
    /** Explicación del estado (incluye qué hacer cuando faltan datos). */
    private String mensaje;
    private List<PronosticoProductoDTO> productos;
}
