package com.alicorp.wms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Pronóstico de demanda de un producto: serie histórica, proyección y métricas del modelo.
 * <p><strong>CU:</strong> Pronóstico de demanda · <strong>RF/RNF:</strong> analítica de demanda (ML regresión lineal).</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PronosticoProductoDTO {
    private Integer idProducto;
    private String codigoGtin;
    private String nombre;
    private String categoria;
    private String unidadMedida;
    /** Semanas de la ventana con demanda registrada (valor &gt; 0). */
    private Integer semanasConDemanda;
    /** Demanda promedio semanal de la ventana. */
    private BigDecimal demandaPromedio;
    /** Pendiente de la recta y = intercepto + pendiente·t. */
    private BigDecimal pendiente;
    /** Intercepto de la recta. */
    private BigDecimal intercepto;
    /** Error absoluto medio del ajuste. */
    private BigDecimal mae;
    /** Raíz del error cuadrático medio del ajuste. */
    private BigDecimal rmse;
    /** Coeficiente de determinación (bondad de ajuste). */
    private BigDecimal r2;
    /** CRECIENTE, DECRECIENTE o ESTABLE según la pendiente frente a la magnitud de la demanda. */
    private String tendencia;
    private List<PuntoSerieDTO> historico;
    private List<PuntoSerieDTO> proyeccion;
}
