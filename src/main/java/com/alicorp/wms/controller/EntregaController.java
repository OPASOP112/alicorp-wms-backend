package com.alicorp.wms.controller;

import com.alicorp.wms.dto.EntregaConfirmacionRequestDTO;
import com.alicorp.wms.dto.EntregaResponseDTO;
import com.alicorp.wms.service.EntregaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/entrega")
@RequiredArgsConstructor
public class EntregaController {

    private final EntregaService entregaService;

    @PostMapping("/{id}/confirmar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CHOFER_DE_REPARTO')")
    public ResponseEntity<EntregaResponseDTO> confirmarEntrega(@PathVariable Integer id,
                                                               @Valid @RequestBody EntregaConfirmacionRequestDTO request,
                                                               HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        String dispositivo = httpRequest.getHeader("User-Agent");
        return ResponseEntity.ok(entregaService.confirmarEntrega(id, request, ip, dispositivo));
    }
}
