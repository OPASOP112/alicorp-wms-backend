package com.alicorp.wms.controller;

import com.alicorp.wms.dto.ReporteProductividadResponseDTO;
import com.alicorp.wms.service.ReporteProductividadService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteProductividadController {

    private final ReporteProductividadService reporteProductividadService;

    @GetMapping("/productividad")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<List<ReporteProductividadResponseDTO>> obtenerReporteProductividad(
            @RequestParam(required = false) Integer idOperario,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return ResponseEntity.ok(reporteProductividadService.generarOConsultarReporte(idOperario, fechaInicio, fechaFin));
    }
}
