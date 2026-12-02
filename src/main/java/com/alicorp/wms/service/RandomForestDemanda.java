package com.alicorp.wms.service;

import smile.data.DataFrame;
import smile.data.formula.Formula;
import smile.data.vector.DoubleVector;
import smile.regression.RandomForest;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Modelo de Machine Learning supervisado usando la librería Smile (RandomForestRegressor)
 * entrenado sobre características temporales extraídas del historial de demanda semanal.
 */
public final class RandomForestDemanda {

    private static final int PERIODO_ESTACIONAL = 4;

    private RandomForestDemanda() {
    }

    public record ModeloEntrenado(
            RandomForest modeloSmile,
            List<Double> serieHistorica,
            double tendenciaLineal,
            double intercepto,
            double mae,
            double rmse,
            double r2
    ) {
    }

    public static ModeloEntrenado entrenar(List<Double> valores) {
        int n = valores.size();
        if (n < 4) {
            double promedio = valores.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            return new ModeloEntrenado(null, List.copyOf(valores), 0, promedio, 0, 0, 1);
        }

        int numMuestras = n - 2;
        double[] semanaIdx = new double[numMuestras];
        double[] cicloMensual = new double[numMuestras];
        double[] lag1 = new double[numMuestras];
        double[] lag2 = new double[numMuestras];
        double[] mediaMovil3 = new double[numMuestras];
        double[] demanda = new double[numMuestras];

        for (int i = 2; i < n; i++) {
            int row = i - 2;
            semanaIdx[row] = i;
            cicloMensual[row] = i % PERIODO_ESTACIONAL;
            lag1[row] = valores.get(i - 1);
            lag2[row] = valores.get(i - 2);
            mediaMovil3[row] = (valores.get(i - 1) + valores.get(i - 2) + valores.get(Math.max(0, i - 3))) / 3.0;
            demanda[row] = valores.get(i);
        }

        DataFrame df = DataFrame.of(
                DoubleVector.of("semanaIdx", semanaIdx),
                DoubleVector.of("cicloMensual", cicloMensual),
                DoubleVector.of("lag1", lag1),
                DoubleVector.of("lag2", lag2),
                DoubleVector.of("mediaMovil3", mediaMovil3),
                DoubleVector.of("demanda", demanda)
        );

        Properties props = new Properties();
        props.setProperty("smile.random.forest.trees", "25");
        props.setProperty("smile.random.forest.max.depth", "4");
        props.setProperty("smile.random.forest.node.size", "2");

        RandomForest rf = RandomForest.fit(Formula.lhs("demanda"), df, props);

        double[] predicciones = rf.predict(df);

        double sumY = 0;
        for (double val : demanda) {
            sumY += val;
        }
        double mediaY = sumY / numMuestras;

        double sumaErrorAbs = 0;
        double sumaErrorCuad = 0;
        double sumaTotalCuad = 0;

        for (int i = 0; i < numMuestras; i++) {
            double error = demanda[i] - predicciones[i];
            sumaErrorAbs += Math.abs(error);
            sumaErrorCuad += error * error;
            sumaTotalCuad += (demanda[i] - mediaY) * (demanda[i] - mediaY);
        }

        double mae = sumaErrorAbs / numMuestras;
        double rmse = Math.sqrt(sumaErrorCuad / numMuestras);
        double r2 = sumaTotalCuad == 0 ? 1.0 : Math.max(0.0, 1.0 - (sumaErrorCuad / sumaTotalCuad));

        double pendienteRef = (valores.get(n - 1) - valores.get(0)) / Math.max(1.0, n - 1.0);
        double nivelActual = valores.get(n - 1);

        return new ModeloEntrenado(rf, List.copyOf(valores), pendienteRef, nivelActual, mae, rmse, r2);
    }

    public static List<Double> proyectar(ModeloEntrenado modelo, int horizonte) {
        List<Double> serieExtendida = new ArrayList<>(modelo.serieHistorica());
        List<Double> proyecciones = new ArrayList<>(horizonte);

        if (modelo.modeloSmile() == null) {
            double base = modelo.intercepto();
            for (int k = 0; k < horizonte; k++) {
                proyecciones.add(base);
            }
            return proyecciones;
        }

        for (int k = 1; k <= horizonte; k++) {
            int idx = serieExtendida.size();
            double lag1 = serieExtendida.get(idx - 1);
            double lag2 = idx >= 2 ? serieExtendida.get(idx - 2) : lag1;
            double lag3 = idx >= 3 ? serieExtendida.get(idx - 3) : lag2;
            double mediaMovil = (lag1 + lag2 + lag3) / 3.0;

            DataFrame filaFuturo = DataFrame.of(
                    DoubleVector.of("semanaIdx", new double[]{idx}),
                    DoubleVector.of("cicloMensual", new double[]{idx % PERIODO_ESTACIONAL}),
                    DoubleVector.of("lag1", new double[]{lag1}),
                    DoubleVector.of("lag2", new double[]{lag2}),
                    DoubleVector.of("mediaMovil3", new double[]{mediaMovil}),
                    DoubleVector.of("demanda", new double[]{0.0})
            );

            double pred = Math.max(0.0, modelo.modeloSmile().predict(filaFuturo)[0]);
            proyecciones.add(pred);
            serieExtendida.add(pred);
        }
        return proyecciones;
    }
}