package com.alicorp.wms.controller;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.service.PlanRepartoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
@RestController @RequestMapping("/api/reparto") @RequiredArgsConstructor
public class PlanRepartoController {
 private final PlanRepartoService service;
 @GetMapping("/camiones/{id}/pedidos-planificables") @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_DE_ALMACEN')")
 public List<PedidoRutaResponseDTO> pendientes(@PathVariable Integer id){return service.planificables(id);}
 @GetMapping("/paradas") @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_DE_ALMACEN','CHOFER_DE_REPARTO')")
 public List<ParadaRepartoResponseDTO> consultar(){return service.consultar();}
 @PostMapping("/rutas") @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_DE_ALMACEN')")
 public List<ParadaRepartoResponseDTO> planificar(@Valid @RequestBody PlanRepartoRequestDTO dto,HttpServletRequest http){return service.planificar(dto,http.getRemoteAddr(),http.getHeader("User-Agent"));}
}
