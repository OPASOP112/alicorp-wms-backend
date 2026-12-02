package com.alicorp.wms.service;

import java.util.List;

public final class RegresionLineal {

    private static final int PERIODO_ESTACIONAL = 4;
    private static final double ALPHA = 0.45;
    private static final double BETA = 0.20;
    private static final double GAMMA = 0.35;
    private static final double PHI = 0.85;

    private RegresionLineal() {
    }

    public record Ajuste(
            double pendiente,
            double intercepto,
            double mae,
            double rmse,
            double r2,
            int nHistorico,
            double[] estacionalidad
    ) {
        public Ajuste(double pendiente, double intercepto, double mae, double rmse, double r2) {
            this(pendiente, intercepto, mae, rmse, r2, 0, new double[PERIODO_ESTACIONAL]);
        }
    }

    public static Ajuste ajustar(List<Double> valores) {
        int n = valores.size();
        if (n == 0) {
            return new Ajuste(0, 0, 0, 0, 0, 0, new double[PERIODO_ESTACIONAL]);
        }
        if (n == 1) {
            double unico = valores.get(0);
            return new Ajuste(0, unico, 0, 0, 1, 1, new double[PERIODO_ESTACIONAL]);
        }

        if (n < PERIODO_ESTACIONAL * 2) {
            return ajustarHoltAmortiguado(valores);
        }

        int m = PERIODO_ESTACIONAL;
        double promCiclo1 = 0;
        double promCiclo2 = 0;
        for (int i = 0; i < m; i++) {
            promCiclo1 += valores.get(i);
            promCiclo2 += valores.get(i + m);
        }
        promCiclo1 /= m;
        promCiclo2 /= m;

        double nivel = promCiclo1;
        double tendencia = (promCiclo2 - promCiclo1) / m;

        double[] estacional = new double[m];
        int ciclosCompletos = n / m;
        for (int s = 0; s < m; s++) {
            double sumaDesviacion = 0;
            for (int c = 0; c < ciclosCompletos; c++) {
                double mediaCiclo = 0;
                for (int j = 0; j < m; j++) {
                    mediaCiclo += valores.get(c * m + j);
                }
                mediaCiclo /= m;
                sumaDesviacion += valores.get(c * m + s) - mediaCiclo;
            }
            estacional[s] = sumaDesviacion / ciclosCompletos;
        }

        double sumY = 0;
        for (double y : valores) {
            sumY += y;
        }
        double mediaY = sumY / n;

        double sumaErrorAbs = 0;
        double sumaErrorCuad = 0;
        double sumaTotalCuad = 0;

        for (int t = 0; t < n; t++) {
            double y = valores.get(t);
            int idxEstacional = t % m;

            double estimado = nivel + PHI * tendencia + estacional[idxEstacional];
            double error = y - estimado;

            sumaErrorAbs += Math.abs(error);
            sumaErrorCuad += error * error;
            sumaTotalCuad += (y - mediaY) * (y - mediaY);

            double nivelAnterior = nivel;
            nivel = ALPHA * (y - estacional[idxEstacional]) + (1 - ALPHA) * (nivelAnterior + PHI * tendencia);
            tendencia = BETA * (nivel - nivelAnterior) + (1 - BETA) * PHI * tendencia;
            estacional[idxEstacional] = GAMMA * (y - nivel) + (1 - GAMMA) * estacional[idxEstacional];
        }

        double mae = sumaErrorAbs / n;
        double rmse = Math.sqrt(sumaErrorCuad / n);
        double r2 = sumaTotalCuad == 0 ? 1 : Math.max(0, 1 - (sumaErrorCuad / sumaTotalCuad));

        return new Ajuste(tendencia, nivel, mae, rmse, r2, n, estacional);
    }

    private static Ajuste ajustarHoltAmortiguado(List<Double> valores) {
        int n = valores.size();
        double nivel = valores.get(0);
        double tendencia = valores.get(1) - valores.get(0);

        double sumY = 0;
        for (double y : valores) {
            sumY += y;
        }
        double mediaY = sumY / n;

        double sumaErrorAbs = 0;
        double sumaErrorCuad = 0;
        double sumaTotalCuad = 0;

        for (int t = 0; t < n; t++) {
            double y = valores.get(t);
            double estimado = nivel + PHI * tendencia;
            double error = y - estimado;

            sumaErrorAbs += Math.abs(error);
            sumaErrorCuad += error * error;
            sumaTotalCuad += (y - mediaY) * (y - mediaY);

            double nivelAnterior = nivel;
            nivel = ALPHA * y + (1 - ALPHA) * (nivelAnterior + PHI * tendencia);
            tendencia = BETA * (nivel - nivelAnterior) + (1 - BETA) * PHI * tendencia;
        }

        double mae = sumaErrorAbs / n;
        double rmse = Math.sqrt(sumaErrorCuad / n);
        double r2 = sumaTotalCuad == 0 ? 1 : Math.max(0, 1 - (sumaErrorCuad / sumaTotalCuad));
        return new Ajuste(tendencia, nivel, mae, rmse, r2, n, new double[PERIODO_ESTACIONAL]);
    }

    public static double predecir(Ajuste ajuste, double indice) {
        int t = (int) Math.round(indice);
        int n = ajuste.nHistorico();
        double[] estacional = ajuste.estacionalidad();

        if (n <= 1 || estacional == null || estacional.length == 0) {
            return ajuste.intercepto() + ajuste.pendiente() * indice;
        }

        int k = Math.max(1, t - n + 1);
        double factorAmortiguado = PHI * (1 - Math.pow(PHI, k)) / (1 - PHI);
        double factorEstacional = estacional[t % estacional.length];

        return ajuste.intercepto() + factorAmortiguado * ajuste.pendiente() + factorEstacional;
    }
}