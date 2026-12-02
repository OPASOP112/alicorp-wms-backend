package com.alicorp.wms.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegresionLinealTest {

    @Test
    void serieVaciaDevuelveCeros() {
        RegresionLineal.Ajuste ajuste = RegresionLineal.ajustar(List.of());
        assertEquals(0.0, ajuste.pendiente());
        assertEquals(0.0, ajuste.intercepto());
        assertEquals(0.0, ajuste.mae());
        assertEquals(0.0, ajuste.rmse());
    }

    @Test
    void serieConstanteMantieneNivelEstable() {
        List<Double> constante = List.of(50.0, 50.0, 50.0, 50.0, 50.0, 50.0, 50.0, 50.0, 50.0, 50.0, 50.0, 50.0);
        RegresionLineal.Ajuste ajuste = RegresionLineal.ajustar(constante);
        assertEquals(0.0, ajuste.pendiente(), 1e-6);
        assertEquals(50.0, RegresionLineal.predecir(ajuste, 12), 1e-6);
    }

    @Test
    void capturaCiclosEstacionalesDeCuatroSemanasYAmortiguaTendencia() {
        List<Double> estacional = List.of(
                80.0, 120.0, 70.0, 150.0,
                85.0, 125.0, 75.0, 155.0,
                90.0, 130.0, 80.0, 160.0
        );
        RegresionLineal.Ajuste ajuste = RegresionLineal.ajustar(estacional);

        double sem13 = RegresionLineal.predecir(ajuste, 12);
        double sem14 = RegresionLineal.predecir(ajuste, 13);
        double sem15 = RegresionLineal.predecir(ajuste, 14);
        double sem16 = RegresionLineal.predecir(ajuste, 15);

        assertTrue(sem14 > sem13);
        assertTrue(sem15 < sem14);
        assertTrue(sem16 > sem15);
    }
}