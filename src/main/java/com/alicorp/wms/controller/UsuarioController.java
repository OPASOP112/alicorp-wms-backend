package com.alicorp.wms.controller;

import com.alicorp.wms.dto.UsuarioRequestDTO;
import com.alicorp.wms.dto.UsuarioResponseDTO;
import com.alicorp.wms.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {
    private final com.alicorp.wms.service.ConsultaCatalogoService consultas;
    @GetMapping("/pagina") @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_DE_ALMACEN')")
    public com.alicorp.wms.dto.PaginaUsuarioResponseDTO pagina(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="0") int pagina,@RequestParam(defaultValue="15") int tamano){return consultas.usuarios(q,pagina,tamano);}

    private final com.alicorp.wms.service.UsuarioMaintenanceService maintenance;
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<UsuarioResponseDTO> actualizar(@PathVariable Integer id,@Valid @RequestBody com.alicorp.wms.dto.UsuarioUpdateDTO dto,HttpServletRequest http){return ResponseEntity.ok(maintenance.actualizar(id,dto,http.getRemoteAddr(),http.getHeader("User-Agent")));}
    @PostMapping("/{id}/desactivar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<UsuarioResponseDTO> desactivar(@PathVariable Integer id,HttpServletRequest http){return ResponseEntity.ok(maintenance.desactivar(id,http.getRemoteAddr(),http.getHeader("User-Agent")));}


    private final UsuarioService usuarioService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<UsuarioResponseDTO> crearUsuario(@Valid @RequestBody UsuarioRequestDTO request,
                                                           HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        String dispositivo = httpRequest.getHeader("User-Agent");
        return ResponseEntity.ok(usuarioService.crearUsuario(request, ip, dispositivo));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<List<UsuarioResponseDTO>> listarUsuarios() {
        return ResponseEntity.ok(usuarioService.listarUsuarios());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<UsuarioResponseDTO> obtenerUsuario(@PathVariable Integer id) {
        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }
}
