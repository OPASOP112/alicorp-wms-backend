package com.alicorp.wms.controller;

import com.alicorp.wms.dto.AsignacionCamionRequestDTO;
import com.alicorp.wms.dto.AsignacionCamionResponseDTO;
import com.alicorp.wms.dto.GuiaRemisionResponseDTO;
import com.alicorp.wms.service.DespachoService;
import com.alicorp.wms.service.GuiaConsultaService;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/despacho")
@RequiredArgsConstructor
public class DespachoController {
    private final com.alicorp.wms.service.CargaBultoService loads;
    @GetMapping("/camiones/{id}/carga")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','OPERARIO_DE_DESPACHO')")
    public ResponseEntity<java.util.List<com.alicorp.wms.dto.CargaBultoResponseDTO>> carga(@PathVariable Integer id){return ResponseEntity.ok(loads.consultar(id));}
    @PostMapping("/camiones/{id}/cargar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','OPERARIO_DE_DESPACHO')")
    public ResponseEntity<com.alicorp.wms.dto.CargaBultoResponseDTO> cargar(@PathVariable Integer id,@jakarta.validation.Valid @RequestBody com.alicorp.wms.dto.CargaBultoRequestDTO request,HttpServletRequest http){return ResponseEntity.ok(loads.cargar(id,request,http.getRemoteAddr(),http.getHeader("User-Agent")));}


    private final DespachoService despachoService;
    private final GuiaConsultaService guiaConsultaService;

    @PostMapping("/asignar-camion")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN')")
    public ResponseEntity<AsignacionCamionResponseDTO> asignarCamion(@Valid @RequestBody AsignacionCamionRequestDTO request,
                                                                     HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        String dispositivo = httpRequest.getHeader("User-Agent");
        return ResponseEntity.ok(despachoService.asignarCamion(request, ip, dispositivo));
    }

    @PostMapping("/{id}/salida")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'OPERARIO_DE_DESPACHO')")
    public ResponseEntity<GuiaRemisionResponseDTO> salidaDespacho(@PathVariable Integer id,
                                                                  HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        String dispositivo = httpRequest.getHeader("User-Agent");
        return ResponseEntity.ok(despachoService.salidaDespacho(id, ip, dispositivo));
    }

    @GetMapping("/{id}/guia")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN', 'OPERARIO_DE_DESPACHO', 'CHOFER_DE_REPARTO')")
    public ResponseEntity<GuiaRemisionResponseDTO> consultarGuia(@PathVariable Integer id) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(guiaConsultaService.consultar(id));
    }

    @GetMapping(value = "/{id}/guia/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ENCARGADO_DE_ALMACEN', 'OPERARIO_DE_DESPACHO', 'CHOFER_DE_REPARTO')")
    public ResponseEntity<byte[]> descargarGuia(@PathVariable Integer id) {
        var pdf = guiaConsultaService.descargar(id);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(pdf.filename()).build().toString())
                .header("X-Content-Type-Options", "nosniff").contentLength(pdf.content().length).body(pdf.content());
    }
}
