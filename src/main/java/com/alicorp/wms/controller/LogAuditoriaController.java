package com.alicorp.wms.controller;

import com.alicorp.wms.dto.LogAuditoriaResponseDTO;
import com.alicorp.wms.service.LogAuditoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/auditoria")
@RequiredArgsConstructor
public class LogAuditoriaController {

    private final LogAuditoriaService logAuditoriaService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<List<LogAuditoriaResponseDTO>> listarAuditoria() {
        return ResponseEntity.ok(logAuditoriaService.listarTodos());
    }
}
