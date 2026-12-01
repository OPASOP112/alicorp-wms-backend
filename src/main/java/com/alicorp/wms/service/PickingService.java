package com.alicorp.wms.service;

import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.exception.BusinessException;
import com.alicorp.wms.exception.ResourceNotFoundException;
import com.alicorp.wms.mapper.IncidenciaMapper;
import com.alicorp.wms.mapper.PickingMapper;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PickingService {

    private final AsignacionPickingRepository asignacionPickingRepository;
    private final com.alicorp.wms.security.ResourceAccess resourceAccess;
    private final ListaRecoleccionRepository listaRecoleccionRepository;
    private final IncidenciaRepository incidenciaRepository;
    private final DetalleIncidenciaRepository detalleIncidenciaRepository;
    private final OrdenRepository ordenRepository;
    private final DetalleOrdenRepository detalleOrdenRepository;
    private final UsuarioRepository usuarioRepository;
    private final InventarioRepository inventarioRepository;
    private final ProductoRepository productoRepository;
    private final PickingMapper pickingMapper;
    private final IncidenciaMapper incidenciaMapper;
    private final LogAuditoriaService logAuditoriaService;

    @Transactional
    public AsignacionPickingResponseDTO asignarPicking(Integer idOrden,
                                                        AsignacionPickingRequestDTO request,
                                                        String ip,
                                                        String dispositivo) {
        Orden orden = ordenRepository.findForUpdate(idOrden)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con ID: " + idOrden));

        if (!"Confirmado".equalsIgnoreCase(orden.getEstado())) {
            throw new BusinessException("Solo se pueden asignar a picking órdenes en estado 'Confirmado'. Estado actual: " + orden.getEstado());
        }

        Usuario operario = usuarioRepository.findById(request.getIdOperarioPicking())
                .orElseThrow(() -> new ResourceNotFoundException("Operario de picking no encontrado con ID: " + request.getIdOperarioPicking()));

        if (!Boolean.TRUE.equals(operario.getEstado()) || !"OPERARIO_DE_PICKING".equals(
                com.alicorp.wms.security.UserDetailsImpl.normalizeRole(operario.getRol()))) {
            throw new BusinessException("Selecciona un operario de picking activo");
        }
        if (asignacionPickingRepository.findByOrdenIdOrden(idOrden).isPresent()) {
            throw new BusinessException("La orden ya tiene una asignación de picking");
        }
        Integer idEncargado = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new BusinessException("Encargado no autenticado"));
        Usuario encargado = usuarioRepository.findById(idEncargado)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario encargado no encontrado con ID: " + idEncargado));

        AsignacionPicking asignacion = AsignacionPicking.builder()
                .orden(orden)
                .operarioPicking(operario)
                .encargado(encargado)
                .fechaAsignacion(LocalDateTime.now())
                .estado("Asignado")
                .build();

        asignacion = asignacionPickingRepository.save(asignacion);

        String estadoAnterior = orden.getEstado();
        orden.setEstado("Asignado a Picking");
        ordenRepository.save(orden);

        List<DetalleOrden> detalles = detalleOrdenRepository.findByOrdenIdOrden(idOrden);
        List<ListaRecoleccion> itemsGenerados = new ArrayList<>();

        for (DetalleOrden det : detalles) {
            Producto prod = det.getProducto();
            Inventario inv = inventarioRepository.findByProductoIdProducto(prod.getIdProducto()).orElseThrow(() -> new BusinessException("No hay inventario para el producto de esta tarea"));

            ListaRecoleccion item = ListaRecoleccion.builder()
                    .asignacion(asignacion)
                    .orden(orden)
                    .producto(prod)
                    .cantidadSolicitada(det.getCantidadSolicitada())
                    .cantidadRecolectada(0)
                    .ubicacionPasillo(inv.getUbicacionPasillo())
                    .ubicacionEstante(inv.getUbicacionEstante())
                    .ubicacionNivel(inv.getUbicacionNivel())
                    .estado("Pendiente")
                    .fechaInicio(LocalDateTime.now())
                    .build();

            itemsGenerados.add(listaRecoleccionRepository.save(item));
        }

        logAuditoriaService.registrar(idEncargado, "ASIGNAR_PICKING", "orden", idOrden,
                estadoAnterior, "Asignado a Picking", ip, dispositivo, "Asignado a operario: " + operario.getUsername());

        AsignacionPickingResponseDTO responseDTO = pickingMapper.toDto(asignacion);
        responseDTO.setItems(pickingMapper.toDtoList(itemsGenerados));
        return responseDTO;
    }

    @Transactional(readOnly = true)
    public AsignacionPickingResponseDTO consultarAsignacion(Integer idOrden) {
        AsignacionPicking assignment = asignacionPickingRepository.findByOrdenIdOrden(idOrden)
                .orElseThrow(() -> new ResourceNotFoundException("Asignación no encontrada"));
        return assignmentResponse(assignment);
    }

    private AsignacionPickingResponseDTO assignmentResponse(AsignacionPicking assignment) {
        AsignacionPickingResponseDTO response = pickingMapper.toDto(assignment);
        response.setItems(pickingMapper.toDtoList(listaRecoleccionRepository.findByAsignacionIdAsignacion(assignment.getIdAsignacion())));
        return response;
    }

    @Transactional
    public AsignacionPickingResponseDTO reasignarPicking(Integer idOrden, AsignacionPickingRequestDTO request,
                                                         String ip, String dispositivo) {
        Orden orden = ordenRepository.findForUpdate(idOrden)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada"));
        if (!"Asignado a Picking".equals(orden.getEstado())) throw new BusinessException("Solo se reasigna picking pendiente");
        AsignacionPicking assignment = asignacionPickingRepository.findByOrdenIdOrden(idOrden)
                .orElseThrow(() -> new ResourceNotFoundException("Asignación no encontrada"));
        List<ListaRecoleccion> tasks = listaRecoleccionRepository.findByAsignacionIdAsignacion(assignment.getIdAsignacion());
        if (!"Asignado".equals(assignment.getEstado()) || tasks.isEmpty() || tasks.stream().anyMatch(t ->
                !"Pendiente".equals(t.getEstado()) || (t.getCantidadRecolectada() != null && t.getCantidadRecolectada() != 0)
                || t.getFechaFin() != null) || !incidenciaRepository.findByOrdenIdOrden(idOrden).isEmpty()) {
            throw new BusinessException("El trabajo ya comenzó o tiene incidencias; no se puede reasignar");
        }
        Usuario nuevo = usuarioRepository.findById(request.getIdOperarioPicking())
                .orElseThrow(() -> new ResourceNotFoundException("Operario no encontrado"));
        if (!Boolean.TRUE.equals(nuevo.getEstado()) || !"OPERARIO_DE_PICKING".equals(
                com.alicorp.wms.security.UserDetailsImpl.normalizeRole(nuevo.getRol()))) {
            throw new BusinessException("Selecciona un operario de picking activo");
        }
        Integer anterior = assignment.getOperarioPicking().getIdUsuario();
        if (java.util.Objects.equals(anterior, nuevo.getIdUsuario())) throw new BusinessException("El operario ya está asignado");
        Integer actor = resourceAccess.currentId();
        assignment.setOperarioPicking(nuevo);
        asignacionPickingRepository.save(assignment);
        logAuditoriaService.registrar(actor, "REASIGNAR_PICKING", "orden", idOrden,
                "Operario " + anterior, "Operario " + nuevo.getIdUsuario(), ip, dispositivo,
                "Asignación " + assignment.getIdAsignacion() + "; tareas conservadas; autor " + actor);
        return assignmentResponse(assignment);
    }

    @Transactional(readOnly = true)
    public List<ListaRecoleccionResponseDTO> listarTareas() {
        return pickingMapper.toDtoList(listaRecoleccionRepository.findAll().stream().filter(resourceAccess::canReadTask).toList());
    }

    @Transactional
    public ListaRecoleccionResponseDTO escanear(Integer idTarea, PickingScanRequestDTO request, String ip, String dispositivo) {
        Integer orderId = listaRecoleccionRepository.findOrderId(idTarea).orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada"));
        Orden orden = ordenRepository.findForUpdate(orderId).orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada"));
        ListaRecoleccion tarea = listaRecoleccionRepository.findById(idTarea).orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada"));
        resourceAccess.requireTask(tarea);
        if (!("Asignado a Picking".equals(orden.getEstado()) || "En Picking".equals(orden.getEstado())) || "Recolectado".equals(tarea.getEstado())) throw new BusinessException("La tarea no admite nuevas lecturas");
        if (request.getCodigo() == null || !request.getCodigo().trim().equals(tarea.getProducto().getCodigoGtin())) throw new BusinessException("El código no corresponde al producto de esta tarea");
        int actual = tarea.getCantidadRecolectada() == null ? 0 : tarea.getCantidadRecolectada();
        if (request.getCantidadEsperada() == null || request.getCantidadEsperada() != actual) throw new BusinessException("La cantidad cambió. Actualiza la tarea antes de volver a escanear");
        if (request.getCantidad() == null || request.getCantidad() <= 0 || (long)actual + request.getCantidad() > tarea.getCantidadSolicitada()) throw new BusinessException("La lectura supera la cantidad pendiente o tiene una cantidad inválida");
        if (actual == 0) tarea.setFechaInicio(LocalDateTime.now());
        tarea.setCantidadRecolectada(actual + request.getCantidad());
        AsignacionPicking assignment = tarea.getAsignacion();
        assignment.setEstado("En proceso"); asignacionPickingRepository.save(assignment);
        orden.setEstado("En Picking"); ordenRepository.save(orden);
        listaRecoleccionRepository.save(tarea);
        logAuditoriaService.registrar(resourceAccess.currentId(), "CONFIRMAR_RECOLECCION_PICKING", "lista_recoleccion", idTarea,
                String.valueOf(actual), String.valueOf(tarea.getCantidadRecolectada()), ip, dispositivo,
                "Cantidad confirmada manualmente para producto " + tarea.getProducto().getIdProducto());
        return pickingMapper.toDto(tarea);
    }

    @Transactional(readOnly = true)
    public List<IncidenciaResponseDTO> incidenciasPendientes() {
        return incidenciaRepository.findAll().stream().filter(i -> "Picking".equals(i.getEtapa()) && !"Resuelta".equals(i.getEstado())).map(i -> {
            var dto = incidenciaMapper.toDto(i);
            dto.setDetalles(incidenciaMapper.toDetalleDtoList(detalleIncidenciaRepository.findByIncidenciaIdIncidencia(i.getIdIncidencia())));
            return dto;
        }).toList();
    }

    @Transactional
    public IncidenciaResponseDTO resolverIncidencia(Integer id, ResolucionIncidenciaRequestDTO request, String ip, String dispositivo) {
        Integer orderId = incidenciaRepository.findOrderId(id).orElseThrow(() -> new ResourceNotFoundException("Incidencia no encontrada"));
        ordenRepository.findForUpdate(orderId).orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada"));
        Incidencia incidence = incidenciaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Incidencia no encontrada"));
        if (!"Picking".equals(incidence.getEtapa()) || "Resuelta".equals(incidence.getEstado())) throw new BusinessException("La incidencia no admite resolución");
        if (request.getObservaciones() == null || request.getObservaciones().isBlank() || request.getObservaciones().length() > 255) throw new BusinessException("Documenta la solución en un máximo de255caracteres");
        Integer actor = resourceAccess.currentId();
        Usuario usuario = usuarioRepository.findById(actor).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        String before = incidence.getEstado();
        incidence.setEstado("Resuelta"); incidence.setUsuarioResuelve(usuario); incidence.setFechaResolucion(LocalDateTime.now());
        String previous = incidence.getObservaciones();
        incidence.setObservaciones(request.getObservaciones().trim()); incidenciaRepository.save(incidence);
        logAuditoriaService.registrar(actor, "RESOLVER_INCIDENCIA", "incidencia", id, before, "Resuelta", ip, dispositivo,
                previous == null ? "Resolución documentada; cantidades y stock sin cambios" : previous);
        return incidenciaMapper.toDto(incidence);
    }

    @Transactional
    public ListaRecoleccionResponseDTO finalizarTarea(Integer idTarea, String ip, String dispositivo) {
        // Scalar lookup avoids loading a stale task/order before waiting for the parent lock.
        Integer orderId = listaRecoleccionRepository.findOrderId(idTarea)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada: " + idTarea));
        Orden orden = ordenRepository.findForUpdate(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + orderId));
        ListaRecoleccion tarea = listaRecoleccionRepository.findById(idTarea)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada: " + idTarea));
        resourceAccess.requireTask(tarea);
        if ("Recolectado".equalsIgnoreCase(tarea.getEstado())) {
            throw new BusinessException("La tarea ya fue finalizada");
        }

        if (!"Asignado a Picking".equalsIgnoreCase(orden.getEstado()) && !"En Picking".equalsIgnoreCase(orden.getEstado())) {
            throw new BusinessException("La orden debe estar en estado 'Asignado a Picking' para realizar la recolección. Estado actual: " + orden.getEstado());
        }

        if (tarea.getCantidadRecolectada() == null || !tarea.getCantidadRecolectada().equals(tarea.getCantidadSolicitada())) {
            throw new BusinessException("Completa las cantidades mediante confirmación antes de finalizar");
        }
        if (incidenciaRepository.findByOrdenIdOrden(orderId).stream().anyMatch(i -> "Picking".equals(i.getEtapa()) && !"Resuelta".equals(i.getEstado()))) {
            throw new BusinessException("Hay incidencias pendientes de resolución por almacén");
        }
        AsignacionPicking asignacion = tarea.getAsignacion();
        if ("Asignado".equalsIgnoreCase(asignacion.getEstado())) {
            asignacion.setEstado("En proceso");
            asignacionPickingRepository.save(asignacion);
        }

        String estadoAnterior = tarea.getEstado();
        tarea.setEstado("Recolectado");
        tarea.setFechaFin(LocalDateTime.now());
        tarea = listaRecoleccionRepository.save(tarea);

        Integer idOperario = SecurityUtils.getCurrentUserId().orElse(null);
        logAuditoriaService.registrar(idOperario, "FINALIZAR_TAREA_PICKING", "lista_recoleccion", idTarea,
                estadoAnterior, "Recolectado", ip, dispositivo,
                "Cantidad confirmada manualmente para orden " + orden.getNumeroOrden() + ": " + tarea.getProducto().getNombre());

        // Flush this task before counting only its assignment through a covering index.
        // A full entity scan can otherwise deadlock with a task from another order.
        listaRecoleccionRepository.flush();
        boolean todasListas = listaRecoleccionRepository.countUnfinishedForAssignment(asignacion.getIdAsignacion()) == 0;


        if (todasListas) {
            asignacion.setEstado("Completado");
            asignacion.setFechaFinalizacion(LocalDateTime.now());
            asignacionPickingRepository.save(asignacion);

            String ordenAnterior = orden.getEstado();
            orden.setEstado("En Consolidación");
            ordenRepository.save(orden);

            logAuditoriaService.registrar(idOperario, "PICKING_COMPLETADO", "orden", orden.getIdOrden(),
                    ordenAnterior, "En Consolidación", ip, dispositivo, "Todas las tareas de picking completadas. Orden lista para consolidación.");
        }

        return pickingMapper.toDto(tarea);
    }

    @Transactional
    public IncidenciaResponseDTO registrarIncidencia(Integer idTarea, IncidenciaRequestDTO request,
                                                     String ip, String dispositivo) {
        Integer orderId = listaRecoleccionRepository.findOrderId(idTarea)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada"));
        ordenRepository.findForUpdate(orderId).orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada"));
        ListaRecoleccion tarea = listaRecoleccionRepository.findById(idTarea)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada"));
        resourceAccess.requireTask(tarea);

        Integer idUsuarioReporta = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new BusinessException("Usuario no autenticado"));
        Usuario usuarioReporta = usuarioRepository.findById(idUsuarioReporta)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + idUsuarioReporta));

        Incidencia incidencia = Incidencia.builder()
                .orden(tarea.getOrden())
                .usuarioReporta(usuarioReporta)
                .etapa("Picking")
                .tipoIncidenciaGeneral(request.getTipoIncidenciaGeneral())
                .descripcion(request.getDescripcion())
                .fechaRegistro(LocalDateTime.now())
                .estado("Registrada")
                .observaciones(request.getObservaciones())
                .build();

        incidencia = incidenciaRepository.save(incidencia);

        List<DetalleIncidencia> detallesGuardados = new ArrayList<>();
        if (request.getDetalles() != null && !request.getDetalles().isEmpty()) {
            for (DetalleIncidenciaRequestDTO detReq : request.getDetalles()) {
                if (!java.util.Objects.equals(detReq.getIdProducto(), tarea.getProducto().getIdProducto())) throw new BusinessException("La incidencia debe corresponder al producto de la tarea");
                Producto prod = tarea.getProducto();

                DetalleIncidencia det = DetalleIncidencia.builder()
                        .incidencia(incidencia)
                        .producto(prod)
                        .tipoIncidencia(detReq.getTipoIncidencia())
                        .descripcionDetalle(detReq.getDescripcionDetalle())
                        .build();

                detallesGuardados.add(detalleIncidenciaRepository.save(det));
            }
        } else {
            DetalleIncidencia det = DetalleIncidencia.builder()
                    .incidencia(incidencia)
                    .producto(tarea.getProducto())
                    .tipoIncidencia(request.getTipoIncidenciaGeneral())
                    .descripcionDetalle(request.getDescripcion())
                    .build();
            detallesGuardados.add(detalleIncidenciaRepository.save(det));
        }

        logAuditoriaService.registrar(idUsuarioReporta, "REGISTRAR_INCIDENCIA", "incidencia",
                incidencia.getIdIncidencia(), null, "Registrada", ip, dispositivo,
                "Incidencia en tarea ID: " + idTarea + " - " + request.getTipoIncidenciaGeneral());

        IncidenciaResponseDTO response = incidenciaMapper.toDto(incidencia);
        response.setDetalles(incidenciaMapper.toDetalleDtoList(detallesGuardados));
        return response;
    }
}

