package com.alicorp.wms.service;

import java.util.List;

/**
 * Regresión lineal simple por mínimos cuadrados sobre una serie equiespaciada.
 * <p>
 * Modelo: {@code y = intercepto + pendiente·t}, donde {@code t} es el índice del periodo
 * (0, 1, 2, ...). Es matemática pura: no accede a base de datos ni a Spring, por lo que
 * se prueba de forma aislada.
 * </p>
 * <p><strong>CU:</strong> Pronóstico de demanda · <strong>RF/RNF:</strong> analítica de demanda (ML regresión lineal).</p>
 */
public final class RegresionLineal {

    private RegresionLineal() {
    }

    /**
     * Resultado del ajuste: coeficientes y métricas de error sobre la propia serie (ajuste histórico).
     */
    public record Ajuste(double pendiente, double intercepto, double mae, double rmse, double r2) {
    }

    /**
     * Ajusta la recta a los valores recibidos (uno por periodo, en orden cronológico).
     * Nunca devuelve {@code null}: con 0 puntos usa ceros y con 1 punto una recta constante.
     */
    public static Ajuste ajustar(List<Double> valores) {
        int n = valores.size();
        if (n == 0) {
            return new Ajuste(0, 0, 0, 0, 0);
        }
        if (n == 1) {
            double unico = valores.get(0);
            return new Ajuste(0, unico, 0, 0, 1);
        }

        double sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;
        for (int i = 0; i < n; i++) {
            double x = i;
            double y = valores.get(i);
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumXX += x * x;
        }
        double denominador = n * sumXX - sumX * sumX;
        double pendiente = denominador == 0 ? 0 : (n * sumXY - sumX * sumY) / denominador;
        double intercepto = (sumY - pendiente * sumX) / n;

        double mediaY = sumY / n;
        double sumaErrorAbs = 0, sumaErrorCuad = 0, sumaTotalCuad = 0;
        for (int i = 0; i < n; i++) {
            double y = valores.get(i);
            double error = y - (intercepto + pendiente * i);
            sumaErrorAbs += Math.abs(error);
            sumaErrorCuad += error * error;
            sumaTotalCuad += (y - mediaY) * (y - mediaY);
        }
        double mae = sumaErrorAbs / n;
        double rmse = Math.sqrt(sumaErrorCuad / n);
        // Si la serie es constante, no hay varianza que explicar: el ajuste es perfecto por construcción.
        double r2 = sumaTotalCuad == 0 ? 1 : 1 - (sumaErrorCuad / sumaTotalCuad);
        return new Ajuste(pendiente, intercepto, mae, rmse, r2);
    }

    /** Predice el valor de la recta para el índice de periodo {@code indice}. */
    public static double predecir(Ajuste ajuste, double indice) {
        return ajuste.intercepto() + ajuste.pendiente() * indice;
    }
}
