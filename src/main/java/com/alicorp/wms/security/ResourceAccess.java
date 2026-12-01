package com.alicorp.wms.security;

import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.AsignacionPickingRepository;
import com.alicorp.wms.repository.DetalleAsignacionCamionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class ResourceAccess {
    private final AsignacionPickingRepository picking;
    private final DetalleAsignacionCamionRepository trucks;

    public Integer currentId() {
        return SecurityUtils.getCurrentUserId().orElseThrow(() -> new AccessDeniedException("Sesión requerida"));
    }
    private String role() {
        return SecurityUtils.getCurrentUserDetails()
            .map(user -> UserDetailsImpl.normalizeRole(user.getUsuario().getRol())).orElse("");
    }
    public boolean canReadOrder(Orden order) {
        Integer id = currentId();
        return switch (role()) {
            case "ADMINISTRADOR", "ENCARGADO_DE_ALMACEN", "OPERARIO_DE_CONSOLIDACION", "OPERARIO_DE_DESPACHO" -> true;
            case "REPRESENTANTE_DE_VENTAS" -> order.getUsuarioVentas() != null && Objects.equals(order.getUsuarioVentas().getIdUsuario(), id);
            case "OPERARIO_DE_PICKING" -> picking.findByOperarioPickingIdUsuario(id).stream()
                .anyMatch(a -> a.getOrden() != null && Objects.equals(a.getOrden().getIdOrden(), order.getIdOrden()));
            case "CHOFER_DE_REPARTO" -> {
                var assignments = trucks.findByOrdenIdOrden(order.getIdOrden());
                yield !assignments.isEmpty() && assignments.stream().allMatch(a -> a.getAsignacionCamion() != null
                    && a.getAsignacionCamion().getCamion() != null
                    && a.getAsignacionCamion().getConductorAsignado() != null
                    && Objects.equals(a.getAsignacionCamion().getConductorAsignado().getIdUsuario(), id));
            }
            default -> false;
        };
    }
    public void requireDriverGuide(Orden order,GuiaRemision guide){
        var links=trucks.findByOrdenIdOrden(order.getIdOrden());
        if(links.size()!=1||links.get(0).getAsignacionCamion()==null||guide.getCamion()==null)throw new AccessDeniedException("La guía no tiene una asignación inequívoca");
        var assignment=links.get(0).getAsignacionCamion();
        if(assignment.getConductorAsignado()==null||!Objects.equals(assignment.getConductorAsignado().getIdUsuario(),currentId())||assignment.getCamion()==null||guide.getCamion().getIdCamion()==null||!Objects.equals(guide.getCamion().getIdCamion(),assignment.getCamion().getIdCamion()))throw new AccessDeniedException("La guía no corresponde a la asignación histórica del conductor");
    }
    public void requireOrder(Orden order) {
        if (!canReadOrder(order)) throw new AccessDeniedException("La orden no pertenece a tu ámbito de trabajo");
    }
    public boolean canReadTask(ListaRecoleccion task) {
        Integer id = currentId();
        if (role().equals("ADMINISTRADOR") || role().equals("ENCARGADO_DE_ALMACEN")) return true;
        return role().equals("OPERARIO_DE_PICKING") && task.getAsignacion() != null
            && task.getAsignacion().getOperarioPicking() != null
            && Objects.equals(task.getAsignacion().getOperarioPicking().getIdUsuario(), id);
    }
    public void requireTask(ListaRecoleccion task) {
        if (!canReadTask(task)) throw new AccessDeniedException("La tarea no pertenece a tu ámbito de trabajo");
    }
}
