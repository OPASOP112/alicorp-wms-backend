package com.alicorp.wms.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegresionLinealTest {

    @Test
    void ajustaRectaPerfectaYSinError() {
        var ajuste = RegresionLineal.ajustar(List.of(10d, 12d, 14d, 16d));
        assertEquals(2d, ajuste.pendiente(), 1e-9);
        assertEquals(10d, ajuste.intercepto(), 1e-9);
        assertEquals(0d, ajuste.mae(), 1e-9);
        assertEquals(0d, ajuste.rmse(), 1e-9);
        assertEquals(1d, ajuste.r2(), 1e-9);
    }

    @Test
    void prediceContinuandoLaTendencia() {
        var ajuste = RegresionLineal.ajustar(List.of(10d, 12d, 14d, 16d));
        assertEquals(18d, RegresionLineal.predecir(ajuste, 4), 1e-9);
        assertEquals(20d, RegresionLineal.predecir(ajuste, 5), 1e-9);
    }

    @Test
    void serieConstanteTienePendienteCeroYNoInventaError() {
        var ajuste = RegresionLineal.ajustar(List.of(5d, 5d, 5d));
        assertEquals(0d, ajuste.pendiente(), 1e-9);
        assertEquals(5d, ajuste.intercepto(), 1e-9);
        assertEquals(1d, ajuste.r2(), 1e-9);
    }

    @Test
    void unSoloPuntoDevuelveRectaPlana() {
        var ajuste = RegresionLineal.ajustar(List.of(7d));
        assertEquals(0d, ajuste.pendiente(), 1e-9);
        assertEquals(7d, ajuste.intercepto(), 1e-9);
    }

    @Test
    void sinPuntosNoRompe() {
        var ajuste = RegresionLineal.ajustar(List.of());
        assertEquals(0d, ajuste.pendiente(), 1e-9);
        assertEquals(0d, ajuste.intercepto(), 1e-9);
    }

    @Test
    void serieIrregularReportaErrorAcotado() {
        var ajuste = RegresionLineal.ajustar(List.of(1d, 3d, 2d, 5d));
        assertTrue(ajuste.mae() > 0, "debe haber error de ajuste");
        assertTrue(ajuste.rmse() >= ajuste.mae(), "RMSE nunca es menor que MAE");
        assertTrue(ajuste.r2() <= 1d, "R2 no puede superar 1");
    }

    @Test
    void detectaTendenciaDecrecienteEnLaSerie() {
        var ajuste = RegresionLineal.ajustar(List.of(40d, 30d, 20d, 10d));
        assertTrue(ajuste.pendiente() < 0, "la pendiente debe ser negativa");
    }
}
