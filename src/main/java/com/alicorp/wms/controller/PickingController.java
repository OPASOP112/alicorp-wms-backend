package com.alicorp.wms.controller;

import com.alicorp.wms.dto.IncidenciaRequestDTO;
import com.alicorp.wms.dto.IncidenciaResponseDTO;
import com.alicorp.wms.dto.ListaRecoleccionResponseDTO;
import com.alicorp.wms.service.PickingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/picking")
@RequiredArgsConstructor
public class PickingController {

    private final PickingService pickingService;

    @PostMapping("/tareas/{id}/escanear")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'OPERARIO_DE_PICKING')")
    public ResponseEntity<ListaRecoleccionResponseDTO> escanear(@PathVariable Integer id,
            @Valid @RequestBody com.alicorp.wms.dto.PickingScanRequestDTO request, HttpServletRequest http) {
        return ResponseEntity.ok(pickingService.escanear(id, request, http.getRemoteAddr(), http.getHeader("User-Agent")));
    }
    @GetMapping("/incidencias/pendientes")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<List<IncidenciaResponseDTO>> incidenciasPendientes() { return ResponseEntity.ok(pickingService.incidenciasPendientes()); }
    @PostMapping("/incidencias/{id}/resolver")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<IncidenciaResponseDTO> resolver(@PathVariable Integer id,
            @Valid @RequestBody com.alicorp.wms.dto.ResolucionIncidenciaRequestDTO request, HttpServletRequest http) {
        return ResponseEntity.ok(pickingService.resolverIncidencia(id, request, http.getRemoteAddr(), http.getHeader("User-Agent")));
    }

    @GetMapping("/tareas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN', 'OPERARIO_DE_PICKING')")
    public ResponseEntity<List<ListaRecoleccionResponseDTO>> listarTareas() {
        return ResponseEntity.ok(pickingService.listarTareas());
    }

    @PostMapping("/tareas/{id}/finalizar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'OPERARIO_DE_PICKING')")
    public ResponseEntity<ListaRecoleccionResponseDTO> finalizarTarea(@PathVariable Integer id,
                                                                      HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        String dispositivo = httpRequest.getHeader("User-Agent");
        return ResponseEntity.ok(pickingService.finalizarTarea(id, ip, dispositivo));
    }

    @PostMapping("/tareas/{id}/incidencia")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'OPERARIO_DE_PICKING')")
    public ResponseEntity<IncidenciaResponseDTO> registrarIncidencia(@PathVariable Integer id,
                                                                     @Valid @RequestBody IncidenciaRequestDTO request,
                                                                     HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        String dispositivo = httpRequest.getHeader("User-Agent");
        return ResponseEntity.ok(pickingService.registrarIncidencia(id, request, ip, dispositivo));
    }
}
