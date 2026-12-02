package com.alicorp.wms.service;

import com.alicorp.wms.dto.PronosticoDemandaResponseDTO;
import com.alicorp.wms.dto.PronosticoProductoDTO;
import com.alicorp.wms.dto.PuntoSerieDTO;
import com.alicorp.wms.entity.DetalleOrden;
import com.alicorp.wms.entity.Producto;
import com.alicorp.wms.repository.DetalleOrdenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class PronosticoDemandaService {

    private final DetalleOrdenRepository detalleOrdenRepository;

    static final int VENTANA_SEMANAS = 12;
    static final int HORIZONTE_POR_DEFECTO = 4;
    static final int HORIZONTE_MAXIMO = 12;
    static final int MIN_SEMANAS_PRODUCTO = 2;
    static final String PERIODO = "SEMANAL";
    public static final String MODELO_HOLT_WINTERS = "HOLT_WINTERS";
    public static final String MODELO_RANDOM_FOREST = "RANDOM_FOREST";

    @Transactional(readOnly = true)
    public PronosticoDemandaResponseDTO generarPronostico(Integer idProducto, Integer horizonteSolicitado) {
        return generarPronostico(idProducto, horizonteSolicitado, MODELO_HOLT_WINTERS);
    }

    @Transactional(readOnly = true)
    public PronosticoDemandaResponseDTO generarPronostico(Integer idProducto, Integer horizonteSolicitado, String modeloSolicitado) {
        int horizonte = horizonteSolicitado == null || horizonteSolicitado <= 0
                ? HORIZONTE_POR_DEFECTO
                : Math.min(horizonteSolicitado, HORIZONTE_MAXIMO);

        String modelo = normalizarModelo(modeloSolicitado);

        LocalDate hoy = LocalDate.now();
        LocalDate semanaEnCurso = hoy.with(DayOfWeek.MONDAY);
        LocalDate ultimaSemanaCompleta = semanaEnCurso.minusWeeks(1);
        LocalDate primeraSemana = ultimaSemanaCompleta.minusWeeks(VENTANA_SEMANAS - 1L);

        List<LocalDate> semanas = new ArrayList<>(VENTANA_SEMANAS);
        for (int i = 0; i < VENTANA_SEMANAS; i++) {
            semanas.add(primeraSemana.plusWeeks(i));
        }
        Map<LocalDate, Integer> indiceDeSemana = new LinkedHashMap<>();
        for (int i = 0; i < semanas.size(); i++) {
            indiceDeSemana.put(semanas.get(i), i);
        }

        LocalDateTime desde = primeraSemana.atStartOfDay();
        LocalDateTime hasta = semanaEnCurso.atStartOfDay();
        List<DetalleOrden> detalles = detalleOrdenRepository.findDemandaPorRango(desde, hasta);

        Map<Integer, int[]> demandaPorProducto = new TreeMap<>();
        Map<Integer, Producto> productos = new LinkedHashMap<>();
        for (DetalleOrden detalle : detalles) {
            if (detalle.getOrden() == null || detalle.getOrden().getFechaOrden() == null
                    || detalle.getProducto() == null || detalle.getProducto().getIdProducto() == null) {
                continue;
            }
            Producto producto = detalle.getProducto();
            if (idProducto != null && !idProducto.equals(producto.getIdProducto())) {
                continue;
            }
            LocalDate lunes = detalle.getOrden().getFechaOrden().toLocalDate().with(DayOfWeek.MONDAY);
            Integer indice = indiceDeSemana.get(lunes);
            if (indice == null) {
                continue;
            }
            int cantidad = detalle.getCantidadSolicitada() == null ? 0 : Math.max(0, detalle.getCantidadSolicitada());
            demandaPorProducto.computeIfAbsent(producto.getIdProducto(), key -> new int[VENTANA_SEMANAS])[indice] += cantidad;
            productos.putIfAbsent(producto.getIdProducto(), producto);
        }

        List<PronosticoProductoDTO> modelos = new ArrayList<>();
        for (Map.Entry<Integer, int[]> entrada : demandaPorProducto.entrySet()) {
            int[] demanda = entrada.getValue();
            int semanasConDemanda = 0;
            for (int valor : demanda) {
                if (valor > 0) {
                    semanasConDemanda++;
                }
            }
            if (semanasConDemanda < MIN_SEMANAS_PRODUCTO) {
                continue;
            }
            modelos.add(construirModelo(productos.get(entrada.getKey()), demanda, semanas, ultimaSemanaCompleta, horizonte, modelo));
        }
        modelos.sort(Comparator.comparing(PronosticoProductoDTO::getDemandaPromedio).reversed());

        boolean datosSuficientes = !modelos.isEmpty();
        String nombreAlgoritmo = MODELO_RANDOM_FOREST.equals(modelo)
                ? "Random Forest (Árboles de Regresión - Machine Learning)"
                : "Holt-Winters aditivo amortiguado (Series de tiempo)";

        String mensaje = datosSuficientes
                ? "Pronóstico calculado con " + VENTANA_SEMANAS + " semanas de historia usando " + nombreAlgoritmo + "."
                : "Datos insuficientes: se necesitan al menos " + MIN_SEMANAS_PRODUCTO
                    + " semanas con demanda registrada en los últimos " + VENTANA_SEMANAS
                    + " semanas. Registra pedidos confirmados (no borrador) con sus líneas de detalle en fechas repartidas por semana.";

        return PronosticoDemandaResponseDTO.builder()
                .modelo(modelo)
                .periodo(PERIODO)
                .horizonte(horizonte)
                .semanasHistoricas(VENTANA_SEMANAS)
                .desde(desde)
                .hasta(hasta)
                .fechaGeneracion(LocalDateTime.now())
                .datosSuficientes(datosSuficientes)
                .mensaje(mensaje)
                .productos(modelos)
                .build();
    }

    private String normalizarModelo(String modeloSolicitado) {
        if (modeloSolicitado != null && MODELO_RANDOM_FOREST.equalsIgnoreCase(modeloSolicitado.trim())) {
            return MODELO_RANDOM_FOREST;
        }
        return MODELO_HOLT_WINTERS;
    }

    private PronosticoProductoDTO construirModelo(Producto producto, int[] demanda, List<LocalDate> semanas,
                                                  LocalDate ultimaSemanaCompleta, int horizonte, String modelo) {
        List<Double> valores = new ArrayList<>(demanda.length);
        for (int valor : demanda) {
            valores.add((double) valor);
        }

        int semanasConDemanda = 0;
        double sumaDemanda = 0;
        List<PuntoSerieDTO> historico = new ArrayList<>(demanda.length);
        for (int i = 0; i < demanda.length; i++) {
            if (demanda[i] > 0) {
                semanasConDemanda++;
            }
            sumaDemanda += demanda[i];
            historico.add(PuntoSerieDTO.builder()
                    .etiqueta(etiquetaSemana(semanas.get(i)))
                    .fechaInicio(semanas.get(i).toString())
                    .valor(BigDecimal.valueOf(demanda[i]))
                    .proyectado(false)
                    .build());
        }

        double pendienteVal;
        double interceptoVal;
        double maeVal;
        double rmseVal;
        double r2Val;
        List<PuntoSerieDTO> proyeccion = new ArrayList<>(horizonte);

        if (MODELO_RANDOM_FOREST.equals(modelo)) {
            RandomForestDemanda.ModeloEntrenado rf = RandomForestDemanda.entrenar(valores);
            List<Double> predichos = RandomForestDemanda.proyectar(rf, horizonte);
            pendienteVal = rf.tendenciaLineal();
            interceptoVal = rf.intercepto();
            maeVal = rf.mae();
            rmseVal = rf.rmse();
            r2Val = rf.r2();

            for (int k = 1; k <= horizonte; k++) {
                LocalDate lunesProyectado = ultimaSemanaCompleta.plusWeeks(k);
                proyeccion.add(PuntoSerieDTO.builder()
                        .etiqueta(etiquetaSemana(lunesProyectado))
                        .fechaInicio(lunesProyectado.toString())
                        .valor(redondear(predichos.get(k - 1)))
                        .proyectado(true)
                        .build());
            }
        } else {
            RegresionLineal.Ajuste ajuste = RegresionLineal.ajustar(valores);
            pendienteVal = ajuste.pendiente();
            interceptoVal = ajuste.intercepto();
            maeVal = ajuste.mae();
            rmseVal = ajuste.rmse();
            r2Val = ajuste.r2();

            for (int k = 1; k <= horizonte; k++) {
                double indice = demanda.length - 1 + k;
                double predicho = Math.max(0, RegresionLineal.predecir(ajuste, indice));
                LocalDate lunesProyectado = ultimaSemanaCompleta.plusWeeks(k);
                proyeccion.add(PuntoSerieDTO.builder()
                        .etiqueta(etiquetaSemana(lunesProyectado))
                        .fechaInicio(lunesProyectado.toString())
                        .valor(redondear(predicho))
                        .proyectado(true)
                        .build());
            }
        }

        BigDecimal demandaPromedio = redondear(sumaDemanda / demanda.length);
        return PronosticoProductoDTO.builder()
                .idProducto(producto.getIdProducto())
                .codigoGtin(producto.getCodigoGtin())
                .nombre(producto.getNombre())
                .categoria(producto.getCategoria())
                .unidadMedida(producto.getUnidadMedida())
                .semanasConDemanda(semanasConDemanda)
                .demandaPromedio(demandaPromedio)
                .pendiente(redondear(pendienteVal))
                .intercepto(redondear(interceptoVal))
                .mae(redondear(maeVal))
                .rmse(redondear(rmseVal))
                .r2(redondear(r2Val))
                .tendencia(tendencia(pendienteVal, demandaPromedio.doubleValue()))
                .historico(historico)
                .proyeccion(proyeccion)
                .build();
    }

    private String tendencia(double pendiente, double promedio) {
        double umbral = Math.max(1, Math.abs(promedio)) * 0.02;
        if (pendiente > umbral) {
            return "CRECIENTE";
        }
        if (pendiente < -umbral) {
            return "DECRECIENTE";
        }
        return "ESTABLE";
    }

    private String etiquetaSemana(LocalDate lunes) {
        WeekFields iso = WeekFields.ISO;
        int numero = lunes.get(iso.weekOfWeekBasedYear());
        int anio = lunes.get(iso.weekBasedYear());
        return String.format(Locale.ROOT, "%d-S%02d", anio, numero);
    }

    private BigDecimal redondear(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP);
    }
}