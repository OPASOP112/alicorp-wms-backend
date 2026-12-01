package com.alicorp.wms.controller;

import com.alicorp.wms.dto.ProductoDTO;
import com.alicorp.wms.dto.ProductoResponseDTO;
import com.alicorp.wms.service.ProductoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {
    private final com.alicorp.wms.service.ConsultaCatalogoService consultas;
    @GetMapping("/pagina") @PreAuthorize("hasAnyRole('ADMINISTRADOR','REPRESENTANTE_DE_VENTAS','ENCARGADO_DE_ALMACEN','OPERARIO_DE_PICKING','OPERARIO_DE_CONSOLIDACION','OPERARIO_DE_DESPACHO')")
    public com.alicorp.wms.dto.PaginaProductoResponseDTO pagina(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="0") int pagina,@RequestParam(defaultValue="15") int tamano){return consultas.productos(q,pagina,tamano);}

    private final com.alicorp.wms.service.ProductoMaintenanceService maintenance;
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<ProductoResponseDTO> actualizar(@PathVariable Integer id,@Valid @RequestBody ProductoDTO dto,HttpServletRequest http){return ResponseEntity.ok(maintenance.actualizar(id,dto,http.getRemoteAddr(),http.getHeader("User-Agent")));}
    @PostMapping("/{id}/desactivar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<ProductoResponseDTO> desactivar(@PathVariable Integer id,HttpServletRequest http){return ResponseEntity.ok(maintenance.desactivar(id,http.getRemoteAddr(),http.getHeader("User-Agent")));}


    private final ProductoService productoService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<ProductoResponseDTO> crearProducto(@Valid @RequestBody ProductoDTO request,
                                                             HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        String dispositivo = httpRequest.getHeader("User-Agent");
        return ResponseEntity.ok(productoService.crearProducto(request, ip, dispositivo));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REPRESENTANTE_DE_VENTAS', 'ENCARGADO_DE_ALMACEN', 'OPERARIO_DE_PICKING', 'OPERARIO_DE_CONSOLIDACION', 'OPERARIO_DE_DESPACHO')")
    public ResponseEntity<List<ProductoResponseDTO>> listarProductos() {
        return ResponseEntity.ok(productoService.listarTodos());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REPRESENTANTE_DE_VENTAS', 'ENCARGADO_DE_ALMACEN', 'OPERARIO_DE_PICKING', 'OPERARIO_DE_CONSOLIDACION', 'OPERARIO_DE_DESPACHO')")
    public ResponseEntity<ProductoResponseDTO> obtenerProducto(@PathVariable Integer id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id.longValue()));
    }
}
