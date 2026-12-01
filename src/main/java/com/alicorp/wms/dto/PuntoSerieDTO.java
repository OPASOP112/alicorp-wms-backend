package com.alicorp.wms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Punto de la serie temporal de demanda (semanal).
 * <p><strong>CU:</strong> Pronóstico de demanda · <strong>RF/RNF:</strong> analítica de demanda (ML regresión lineal).</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PuntoSerieDTO {
    /** Etiqueta legible del periodo, p. ej. "2026-S40". */
    private String etiqueta;
    /** Fecha ISO del lunes de la semana (o inicio del periodo proyectado). */
    private String fechaInicio;
    /** Demanda total del producto en el periodo. */
    private BigDecimal valor;
    /** true si el punto es una proyección del modelo (no un dato histórico). */
    private boolean proyectado;
}
