package com.alicorp.wms.controller;

import com.alicorp.wms.dto.AsignacionPickingRequestDTO;
import com.alicorp.wms.dto.AsignacionPickingResponseDTO;
import com.alicorp.wms.dto.OrdenRequestDTO;
import com.alicorp.wms.dto.OrdenResponseDTO;
import com.alicorp.wms.service.OrdenService;
import com.alicorp.wms.service.PickingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
@RequiredArgsConstructor
public class OrdenController {

    private final OrdenService ordenService;
    private final PickingService pickingService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REPRESENTANTE_DE_VENTAS')")
    public ResponseEntity<OrdenResponseDTO> crearOrden(@Valid @RequestBody OrdenRequestDTO request,
                                                       HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        String dispositivo = httpRequest.getHeader("User-Agent");
        return ResponseEntity.ok(ordenService.crearOrden(request, ip, dispositivo));
    }

    @PostMapping("/borrador")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REPRESENTANTE_DE_VENTAS')")
    public ResponseEntity<OrdenResponseDTO> crearOrdenBorrador(@Valid @RequestBody OrdenRequestDTO request,
                                                               HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        String dispositivo = httpRequest.getHeader("User-Agent");
        return ResponseEntity.ok(ordenService.crearOrdenBorrador(request, ip, dispositivo));
    }

    @PutMapping("/{id}/borrador")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REPRESENTANTE_DE_VENTAS')")
    public ResponseEntity<OrdenResponseDTO> editarBorrador(@PathVariable Integer id,
            @Valid @RequestBody OrdenRequestDTO request, HttpServletRequest http) {
        return ResponseEntity.ok(ordenService.guardarBorrador(id, request, false, http.getRemoteAddr(), http.getHeader("User-Agent")));
    }

    @PostMapping("/{id}/confirmar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REPRESENTANTE_DE_VENTAS')")
    public ResponseEntity<OrdenResponseDTO> confirmarBorrador(@PathVariable Integer id,
            @Valid @RequestBody OrdenRequestDTO request, HttpServletRequest http) {
        return ResponseEntity.ok(ordenService.guardarBorrador(id, request, true, http.getRemoteAddr(), http.getHeader("User-Agent")));
    }

    @GetMapping("/{id}/asignacion-picking")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<AsignacionPickingResponseDTO> consultarAsignacion(@PathVariable Integer id) {
        return ResponseEntity.ok(pickingService.consultarAsignacion(id));
    }

    @PostMapping("/{id}/reasignar-picking")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<AsignacionPickingResponseDTO> reasignarPicking(@PathVariable Integer id,
            @Valid @RequestBody AsignacionPickingRequestDTO request, HttpServletRequest http) {
        return ResponseEntity.ok(pickingService.reasignarPicking(id, request, http.getRemoteAddr(), http.getHeader("User-Agent")));
    }

    @PostMapping("/{id}/asignar-picking")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<AsignacionPickingResponseDTO> asignarPicking(@PathVariable Integer id,
                                                                       @Valid @RequestBody AsignacionPickingRequestDTO request,
                                                                       HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        String dispositivo = httpRequest.getHeader("User-Agent");
        return ResponseEntity.ok(pickingService.asignarPicking(id, request, ip, dispositivo));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REPRESENTANTE_DE_VENTAS', 'ENCARGADO_DE_ALMACEN', 'OPERARIO_DE_PICKING', 'OPERARIO_DE_CONSOLIDACION', 'OPERARIO_DE_DESPACHO', 'CHOFER_DE_REPARTO')")
    public ResponseEntity<List<OrdenResponseDTO>> listarOrdenes() {
        return ResponseEntity.ok(ordenService.listarTodos());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REPRESENTANTE_DE_VENTAS', 'ENCARGADO_DE_ALMACEN', 'OPERARIO_DE_PICKING', 'OPERARIO_DE_CONSOLIDACION', 'OPERARIO_DE_DESPACHO', 'CHOFER_DE_REPARTO')")
    public ResponseEntity<OrdenResponseDTO> obtenerOrden(@PathVariable Integer id) {
        return ResponseEntity.ok(ordenService.obtenerPorId(id.longValue()));
    }
}
