package com.alicorp.wms.controller;

import com.alicorp.wms.dto.CamionRequestDTO;
import com.alicorp.wms.dto.CamionResponseDTO;
import com.alicorp.wms.service.DespachoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/camiones")
@RequiredArgsConstructor
public class CamionController {
    private final com.alicorp.wms.service.ConsultaCatalogoService consultas;
    @GetMapping("/pagina") @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_DE_ALMACEN','OPERARIO_DE_DESPACHO')")
    public com.alicorp.wms.dto.PaginaCamionResponseDTO pagina(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="0") int pagina,@RequestParam(defaultValue="15") int tamano){return consultas.camiones(q,pagina,tamano);}


    private final DespachoService despachoService;
    private final com.alicorp.wms.service.RetornoCamionService retornos;
    @PostMapping("/{id}/retorno") @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_DE_ALMACEN')")
    public CamionResponseDTO retorno(@PathVariable Integer id,@Valid @RequestBody com.alicorp.wms.dto.RetornoCamionRequestDTO dto,HttpServletRequest http){return retornos.registrar(id,dto,http.getRemoteAddr(),http.getHeader("User-Agent"));}
    private final com.alicorp.wms.service.CamionMaintenanceService maintenance;
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<CamionResponseDTO> actualizar(@PathVariable Integer id,@Valid @RequestBody CamionRequestDTO dto,HttpServletRequest http){return ResponseEntity.ok(maintenance.actualizar(id,dto,http.getRemoteAddr(),http.getHeader("User-Agent")));}
    @PostMapping("/{id}/desactivar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<CamionResponseDTO> desactivar(@PathVariable Integer id,HttpServletRequest http){return ResponseEntity.ok(maintenance.desactivar(id,http.getRemoteAddr(),http.getHeader("User-Agent")));}


    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN', 'OPERARIO_DE_DESPACHO')")
    public ResponseEntity<List<CamionResponseDTO>> listarCamiones() {
        return ResponseEntity.ok(despachoService.listarCamiones());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<CamionResponseDTO> crearCamion(@Valid @RequestBody CamionRequestDTO request,
                                                         HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        String dispositivo = httpRequest.getHeader("User-Agent");
        return ResponseEntity.ok(despachoService.crearCamion(request, ip, dispositivo));
    }
}
