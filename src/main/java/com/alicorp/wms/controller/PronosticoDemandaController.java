package com.alicorp.wms.controller;

import com.alicorp.wms.dto.PronosticoDemandaResponseDTO;
import com.alicorp.wms.service.PronosticoDemandaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class PronosticoDemandaController {

    private final PronosticoDemandaService pronosticoDemandaService;

    @GetMapping("/pronostico")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<PronosticoDemandaResponseDTO> obtenerPronostico(
            @RequestParam(required = false) Integer idProducto,
            @RequestParam(required = false) Integer horizonte,
            @RequestParam(required = false) String modelo) {
        return ResponseEntity.ok(pronosticoDemandaService.generarPronostico(idProducto, horizonte, modelo));
    }
}