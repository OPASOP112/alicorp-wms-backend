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
import java.util.Map;
import java.util.TreeMap;

/**
 * Pronóstico de demanda por producto con regresión lineal simple sobre la demanda semanal.
 * <p>
 * La fuente de datos es la demanda real registrada en {@code detalle_orden} (pedidos no borrador),
 * agregada por semana ISO. El modelo proyecta las próximas semanas y reporta el error del ajuste.
 * </p>
 * <p><strong>CU:</strong> Pronóstico de demanda · <strong>RF/RNF:</strong> analítica de demanda (ML regresión lineal).</p>
 */
@Service
@RequiredArgsConstructor
public class PronosticoDemandaService {

    private final DetalleOrdenRepository detalleOrdenRepository;

    /** Semanas de historia usadas para ajustar el modelo. */
    static final int VENTANA_SEMANAS = 12;
    static final int HORIZONTE_POR_DEFECTO = 4;
    static final int HORIZONTE_MAXIMO = 12;
    /** Semanas mínimas con demanda para que un producto pueda proyectarse. */
    static final int MIN_SEMANAS_PRODUCTO = 2;
    static final String PERIODO = "SEMANAL";

    @Transactional(readOnly = true)
    public PronosticoDemandaResponseDTO generarPronostico(Integer idProducto, Integer horizonteSolicitado) {
        int horizonte = horizonteSolicitado == null || horizonteSolicitado <= 0
                ? HORIZONTE_POR_DEFECTO
                : Math.min(horizonteSolicitado, HORIZONTE_MAXIMO);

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
        LocalDateTime hasta = semanaEnCurso.atStartOfDay(); // excluye la semana en curso (incompleta)
        List<DetalleOrden> detalles = detalleOrdenRepository.findDemandaPorRango(desde, hasta);

        // Producto -> demanda por índice de semana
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
            modelos.add(construirModelo(productos.get(entrada.getKey()), demanda, semanas, ultimaSemanaCompleta, horizonte));
        }
        modelos.sort(Comparator.comparing(PronosticoProductoDTO::getDemandaPromedio).reversed());

        boolean datosSuficientes = !modelos.isEmpty();
        String mensaje = datosSuficientes
                ? "Pronóstico calculado con " + VENTANA_SEMANAS + " semanas de historia. Cada producto requiere al menos "
                    + MIN_SEMANAS_PRODUCTO + " semanas con demanda."
                : "Datos insuficientes: se necesitan al menos " + MIN_SEMANAS_PRODUCTO
                    + " semanas con demanda registrada en los últimos " + VENTANA_SEMANAS
                    + " semanas. Registra pedidos confirmados (no borrador) con sus líneas de detalle en fechas repartidas por semana.";

        return PronosticoDemandaResponseDTO.builder()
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

    private PronosticoProductoDTO construirModelo(Producto producto, int[] demanda, List<LocalDate> semanas,
                                                  LocalDate ultimaSemanaCompleta, int horizonte) {
        List<Double> valores = new ArrayList<>(demanda.length);
        for (int valor : demanda) {
            valores.add((double) valor);
        }
        RegresionLineal.Ajuste ajuste = RegresionLineal.ajustar(valores);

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

        List<PuntoSerieDTO> proyeccion = new ArrayList<>(horizonte);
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

        BigDecimal demandaPromedio = redondear(sumaDemanda / demanda.length);
        return PronosticoProductoDTO.builder()
                .idProducto(producto.getIdProducto())
                .codigoGtin(producto.getCodigoGtin())
                .nombre(producto.getNombre())
                .categoria(producto.getCategoria())
                .unidadMedida(producto.getUnidadMedida())
                .semanasConDemanda(semanasConDemanda)
                .demandaPromedio(demandaPromedio)
                .pendiente(redondear(ajuste.pendiente()))
                .intercepto(redondear(ajuste.intercepto()))
                .mae(redondear(ajuste.mae()))
                .rmse(redondear(ajuste.rmse()))
                .r2(redondear(ajuste.r2()))
                .tendencia(tendencia(ajuste.pendiente(), demandaPromedio.doubleValue()))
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
        return String.format("%d-S%02d", anio, numero);
    }

    private BigDecimal redondear(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP);
    }
}
