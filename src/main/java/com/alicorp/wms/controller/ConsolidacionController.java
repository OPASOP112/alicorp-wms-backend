package com.alicorp.wms.controller;

import com.alicorp.wms.dto.BultoConsolidadoRequestDTO;
import com.alicorp.wms.dto.BultoConsolidadoResponseDTO;
import com.alicorp.wms.service.BultoConsolidadoService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/consolidacion")
@RequiredArgsConstructor
public class ConsolidacionController {

    private final BultoConsolidadoService bultoConsolidadoService;
    private final com.alicorp.wms.service.VerificacionConsolidacionService verification;
    @GetMapping("/{id}/verificacion")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','OPERARIO_DE_CONSOLIDACION')")
    public ResponseEntity<java.util.List<com.alicorp.wms.dto.VerificacionProductoResponseDTO>> verificacion(@PathVariable Integer id){return ResponseEntity.ok(verification.consultar(id));}
    @PostMapping("/{id}/escanear")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','OPERARIO_DE_CONSOLIDACION')")
    public ResponseEntity<java.util.List<com.alicorp.wms.dto.VerificacionProductoResponseDTO>> escanear(@PathVariable Integer id,@jakarta.validation.Valid @RequestBody com.alicorp.wms.dto.ConsolidacionScanRequestDTO request,HttpServletRequest http){return ResponseEntity.ok(verification.escanear(id,request,http.getRemoteAddr(),http.getHeader("User-Agent")));}

    @GetMapping("/{id}/bultos")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'OPERARIO_DE_CONSOLIDACION')")
    public ResponseEntity<java.util.List<BultoConsolidadoResponseDTO>> consultarBultos(@PathVariable Integer id) {
        return ResponseEntity.ok(bultoConsolidadoService.consultarBultos(id));
    }

    @PostMapping("/{id}/empaquetar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'OPERARIO_DE_CONSOLIDACION')")
    public ResponseEntity<BultoConsolidadoResponseDTO> empaquetar(@PathVariable Integer id,
                                                                 @RequestBody(required = false) BultoConsolidadoRequestDTO request,
                                                                 HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        String dispositivo = httpRequest.getHeader("User-Agent");
        return ResponseEntity.ok(bultoConsolidadoService.empaquetar(id, request, ip, dispositivo));
    }
}
