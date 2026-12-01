package com.alicorp.wms.service;

import com.alicorp.wms.dto.ReporteProductividadResponseDTO;
import com.alicorp.wms.entity.ReporteProductividad;
import com.alicorp.wms.entity.Usuario;
import com.alicorp.wms.mapper.ReporteProductividadMapper;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReporteProductividadService {

    private final ReporteProductividadRepository reporteProductividadRepository;
    private final ListaRecoleccionRepository listaRecoleccionRepository;
    private final IncidenciaRepository incidenciaRepository;
    private final AsignacionPickingRepository asignacionPickingRepository;
    private final UsuarioRepository usuarioRepository;
    private final ReporteProductividadMapper reporteProductividadMapper;

    @Transactional
    public List<ReporteProductividadResponseDTO> generarOConsultarReporte(Integer idOperario,
                                                                         LocalDate fechaInicio,
                                                                         LocalDate fechaFin) {
        LocalDate inicio = fechaInicio != null ? fechaInicio : LocalDate.now().minusDays(30);
        LocalDate fin = fechaFin != null ? fechaFin : LocalDate.now();

        if(inicio.isAfter(fin)) throw new com.alicorp.wms.exception.BusinessException("La fecha inicial no puede superar la final");
        if(idOperario==null){
            var historical=reporteProductividadRepository.findAllByOrderByFechaGeneracionDesc().stream()
                .filter(r->r.getFechaInicio()!=null&&r.getFechaFin()!=null&&!r.getFechaInicio().isBefore(inicio)&&!r.getFechaFin().isAfter(fin)).toList();
            return enriquecerNombres(reporteProductividadMapper.toDtoList(historical));
        }
        var operator=usuarioRepository.findById(idOperario).orElseThrow(()->new com.alicorp.wms.exception.ResourceNotFoundException("Operario no encontrado"));
        if(!"OPERARIO_DE_PICKING".equals(com.alicorp.wms.security.UserDetailsImpl.normalizeRole(operator.getRol())))throw new com.alicorp.wms.exception.BusinessException("El usuario debe tener rol de picking");
        Integer operarioEvaluado=idOperario;
        var metrics=ProductivityMetrics.calculate(idOperario,inicio,fin,asignacionPickingRepository.findByOperarioPickingIdUsuario(idOperario),listaRecoleccionRepository.findAll(),incidenciaRepository.findAll());
        Integer idGenerador=SecurityUtils.getCurrentUserId().orElseThrow(()->new org.springframework.security.access.AccessDeniedException("Sesión requerida"));
        ReporteProductividad nuevoReporte = ReporteProductividad.builder()
                .idOperario(operarioEvaluado)
                .fechaInicio(inicio)
                .fechaFin(fin)
                .pedidosCompletados(metrics.orders())
                .tiempoPromedioPorPedido(metrics.averageMinutes())
                .incidenciasRegistradas(metrics.incidents())
                .productosRecolectados(metrics.units())
                .fechaGeneracion(LocalDateTime.now())
                .idUsuarioGenera(idGenerador)
                .formato("JSON")
                .build();

        nuevoReporte = reporteProductividadRepository.save(nuevoReporte);
        return enriquecerNombres(reporteProductividadMapper.toDtoList(List.of(nuevoReporte)));
    }

    private List<ReporteProductividadResponseDTO> enriquecerNombres(List<ReporteProductividadResponseDTO> dtoList) {
        for (ReporteProductividadResponseDTO dto : dtoList) {
            if (dto.getIdOperario() != null) {
                usuarioRepository.findById(dto.getIdOperario()).ifPresent(u ->
                        dto.setNombreOperario(u.getNombre() + " " + u.getApellido()));
            }
        }
        return dtoList;
    }
}

