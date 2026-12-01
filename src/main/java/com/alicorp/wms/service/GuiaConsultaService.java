package com.alicorp.wms.service;

import com.alicorp.wms.dto.GuiaRemisionResponseDTO;
import com.alicorp.wms.entity.GuiaRemision;
import com.alicorp.wms.exception.ResourceNotFoundException;
import com.alicorp.wms.mapper.DespachoMapper;
import com.alicorp.wms.repository.GuiaRemisionRepository;
import com.alicorp.wms.repository.OrdenRepository;
import com.alicorp.wms.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GuiaConsultaService {
    private final OrdenRepository orders;
    private final GuiaRemisionRepository guides;
    private final ResourceAccess access;
    private final DespachoMapper mapper;
    private final GuiaPdfStorage storage;
    private static final Set<String> ROLES = Set.of("ADMINISTRADOR", "ENCARGADO_DE_ALMACEN", "OPERARIO_DE_DESPACHO", "CHOFER_DE_REPARTO");

    public GuiaRemisionResponseDTO consultar(Integer orderId) {
        GuiaRemisionResponseDTO response = mapper.toDto(authorizedGuide(orderId));
        response.setRutaPdf(null); // No exponer una ruta privada como enlace público.
        return response;
    }
    public Pdf descargar(Integer orderId) {
        GuiaRemision guide = authorizedGuide(orderId);
        byte[] content = storage.read(guide.getRutaPdf(), guide.getNumeroGrr());
        return new Pdf(guide.getNumeroGrr() + ".pdf", content);
    }
    private GuiaRemision authorizedGuide(Integer orderId) {
        String role = SecurityUtils.getCurrentUserDetails().map(u -> UserDetailsImpl.normalizeRole(u.getUsuario().getRol())).orElse("");
        if (!ROLES.contains(role)) throw new AccessDeniedException("Sin acceso a guías");
        var order = orders.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado"));
        access.requireOrder(order);
        var guide = guides.findByOrdenIdOrden(orderId).orElseThrow(() -> new ResourceNotFoundException("El pedido todavía no tiene guía"));
        if(role.equals("CHOFER_DE_REPARTO"))access.requireDriverGuide(order,guide);
        return guide;
    }
    public record Pdf(String filename, byte[] content) {}
}
