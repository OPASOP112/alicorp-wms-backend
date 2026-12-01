package com.alicorp.wms.controller;

import com.alicorp.wms.dto.ClienteDTO;
import com.alicorp.wms.dto.ClienteResponseDTO;
import com.alicorp.wms.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {
    private final com.alicorp.wms.service.ConsultaCatalogoService consultas;
    @GetMapping("/pagina") @PreAuthorize("hasAnyRole('ADMINISTRADOR','REPRESENTANTE_DE_VENTAS','ENCARGADO_DE_ALMACEN')")
    public com.alicorp.wms.dto.PaginaClienteResponseDTO pagina(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="0") int pagina,@RequestParam(defaultValue="15") int tamano){return consultas.clientes(q,pagina,tamano);}


    private final ClienteService clienteService;
    private final com.alicorp.wms.service.ClienteMaintenanceService maintenance;

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REPRESENTANTE_DE_VENTAS', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<ClienteResponseDTO> actualizar(@PathVariable Integer id, @Valid @RequestBody ClienteDTO dto, jakarta.servlet.http.HttpServletRequest http) {
        return ResponseEntity.ok(maintenance.actualizar(id, dto, http.getRemoteAddr(), http.getHeader("User-Agent")));
    }

    @PostMapping("/{id}/desactivar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REPRESENTANTE_DE_VENTAS', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<ClienteResponseDTO> desactivar(@PathVariable Integer id, jakarta.servlet.http.HttpServletRequest http) {
        return ResponseEntity.ok(maintenance.desactivar(id, http.getRemoteAddr(), http.getHeader("User-Agent")));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REPRESENTANTE_DE_VENTAS', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<ClienteResponseDTO> crearCliente(@Valid @RequestBody ClienteDTO request) {
        return ResponseEntity.ok(clienteService.crearCliente(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REPRESENTANTE_DE_VENTAS', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<List<ClienteResponseDTO>> listarClientes(@RequestParam(required = false) String search) {
        return ResponseEntity.ok(clienteService.listarTodos(search));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REPRESENTANTE_DE_VENTAS', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<ClienteResponseDTO> obtenerCliente(@PathVariable Integer id) {
        return ResponseEntity.ok(clienteService.obtenerPorId(id.longValue()));
    }
}
