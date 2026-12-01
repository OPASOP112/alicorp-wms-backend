package com.alicorp.wms.service;

import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.exception.BusinessException;
import com.alicorp.wms.exception.ResourceNotFoundException;
import com.alicorp.wms.mapper.CamionMapper;
import com.alicorp.wms.mapper.DespachoMapper;
import com.alicorp.wms.mapper.OrdenMapper;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.math.BigDecimal;
import com.alicorp.wms.security.UserDetailsImpl;

@Slf4j
@Service
@RequiredArgsConstructor
public class DespachoService {

    private final CamionRepository camionRepository;
    private final BultoConsolidadoRepository bultoRepository;
    private final GuiaRemisionRepository guiaRepository;
    private final AsignacionCamionRepository asignacionCamionRepository;
    private final DetalleAsignacionCamionRepository detalleAsignacionCamionRepository;
    private final OrdenRepository ordenRepository;
    private final DetalleOrdenRepository detalleOrdenRepository;
    private final UsuarioRepository usuarioRepository;
    private final InventarioRepository inventarioRepository;
    private final GuiaRemisionService guiaRemisionService;
    private final CamionMapper camionMapper;
    private final DespachoMapper despachoMapper;
    private final OrdenMapper ordenMapper;
    private final LogAuditoriaService logAuditoriaService;
    private final CargaBultoService loads;

    @Transactional(readOnly = true)
    public List<CamionResponseDTO> listarCamiones() {
        return camionMapper.toDtoList(camionRepository.findAll());
    }

    @Transactional
    public CamionResponseDTO crearCamion(CamionRequestDTO request, String ip, String dispositivo) {
        usuarioRepository.countActiveAdministratorsForUpdate();
        CamionMaintenanceService.validate(request);
        if (camionRepository.findByPlaca(request.getPlaca()).isPresent()) {
            throw new BusinessException("Ya existe un camión registrado con la placa: " + request.getPlaca());
        }

        Usuario conductor = null;
        if (request.getIdConductor() != null) {
            conductor = usuarioRepository.findById(request.getIdConductor())
                    .orElseThrow(() -> new ResourceNotFoundException("Conductor no encontrado con ID: " + request.getIdConductor()));
        }

        if (conductor != null) CamionMaintenanceService.validateDriver(conductor);
        Camion camion = Camion.builder()
                .placa(request.getPlaca())
                .marca(request.getMarca())
                .modelo(request.getModelo())
                .capacidadMaximaKg(request.getCapacidadMaximaKg())
                .capacidadMaximaBultos(request.getCapacidadMaximaBultos())
                .conductor(conductor)
                .estado("Disponible")
                .fechaRegistro(LocalDateTime.now())
                .build();

        camion = camionRepository.save(camion);

        Integer autorId = SecurityUtils.getCurrentUserId().orElse(null);
        logAuditoriaService.registrar(autorId, "CREAR_CAMION", "camion", camion.getIdCamion(),
                null, "Disponible", ip, dispositivo, "Camión registrado: " + camion.getPlaca());

        return camionMapper.toDto(camion);
    }

    @Transactional
    public AsignacionCamionResponseDTO asignarCamion(AsignacionCamionRequestDTO request, String ip, String dispositivo) {
        if (request.getOrdenesIds() == null || request.getOrdenesIds().isEmpty()
                || request.getOrdenesIds().stream().anyMatch(id -> id == null || id <= 0)
                || new HashSet<>(request.getOrdenesIds()).size() != request.getOrdenesIds().size()) {
            throw new BusinessException("Seleccione órdenes válidas sin duplicados");
        }
        // Orden de bloqueo común: camión, órdenes ordenadas, inventarios ordenados.
        Camion camion = camionRepository.findForUpdate(request.getIdCamion())
                .orElseThrow(() -> new ResourceNotFoundException("Camión no encontrado"));
        validarConductor(camion);
        if (!"Disponible".equalsIgnoreCase(camion.getEstado())) {
            throw new BusinessException("El camión no está disponible para nuevas asignaciones");
        }
        List<Orden> nuevas = new ArrayList<>();
        for (Integer id : new TreeSet<>(request.getOrdenesIds())) {
            Orden orden = ordenRepository.findForUpdate(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + id));
            if (!"Listo para Despacho".equalsIgnoreCase(orden.getEstado())
                    || !detalleAsignacionCamionRepository.findByOrdenIdOrden(id).isEmpty()) {
                throw new BusinessException("La orden " + id + " debe estar lista para despacho y sin asignación previa");
            }
            nuevas.add(orden);
        }
        Map<Integer, Orden> carga = new LinkedHashMap<>();
        for (DetalleAsignacionCamion detalle : detalleAsignacionCamionRepository
                .findByAsignacionCamionCamionIdCamion(camion.getIdCamion())) {
            Orden orden = detalle.getOrden();
            if (estaAsignada(orden)) {
                if (carga.putIfAbsent(orden.getIdOrden(), orden) != null) {
                    throw new BusinessException("El camión tiene asignaciones duplicadas; revise su carga");
                }
            }
        }
        nuevas.forEach(orden -> carga.put(orden.getIdOrden(), orden));
        validarCapacidad(camion, carga.values());

        Integer idEncargado = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new BusinessException("Encargado no autenticado"));
        Usuario encargado = usuarioRepository.findById(idEncargado)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + idEncargado));

        AsignacionCamion asignacion = AsignacionCamion.builder()
                .camion(camion)
                .conductorAsignado(camion.getConductor())
                .encargado(encargado)
                .fechaAsignacion(LocalDateTime.now())
                .turno(request.getTurno() != null ? request.getTurno() : "Mañana")
                .ruta(request.getRuta() != null ? request.getRuta() : "Ruta Lima Metropolitana")
                .estado("Asignado")
                .observaciones(request.getObservaciones())
                .build();

        asignacion = asignacionCamionRepository.save(asignacion);

        List<OrdenResponseDTO> ordenesAsignadas = new ArrayList<>();

        for (Orden orden : nuevas) {
            Integer idOrden = orden.getIdOrden();

            DetalleAsignacionCamion det = DetalleAsignacionCamion.builder()
                    .asignacionCamion(asignacion)
                    .orden(orden)
                    .build();

            detalleAsignacionCamionRepository.save(det);

            String estadoAnterior = orden.getEstado();
            orden.setEstado("Camión Asignado");
            ordenRepository.save(orden);

            logAuditoriaService.registrar(idEncargado, "ASIGNAR_A_CAMION", "orden", idOrden,
                    estadoAnterior, "Camión Asignado", ip, dispositivo, "Asignado al camión placa: " + camion.getPlaca());

            List<DetalleOrden> items = detalleOrdenRepository.findByOrdenIdOrden(idOrden);
            ordenesAsignadas.add(ordenMapper.toDto(orden, items));
        }

        AsignacionCamionResponseDTO response = despachoMapper.toDto(asignacion);
        response.setOrdenesAsignadas(ordenesAsignadas);
        return response;
    }

    @Transactional
    public GuiaRemisionResponseDTO salidaDespacho(Integer idOrden, String ip, String dispositivo) {
        List<DetalleAsignacionCamion> detalles = detalleAsignacionCamionRepository.findByOrdenIdOrden(idOrden);
        if (detalles.size() != 1 || detalles.get(0).getAsignacionCamion() == null
                || detalles.get(0).getAsignacionCamion().getCamion() == null) {
            throw new BusinessException("La orden debe tener una única asignación de camión");
        }
        Integer idCamion = detalles.get(0).getAsignacionCamion().getCamion().getIdCamion();
        Camion camion = camionRepository.findForUpdate(idCamion)
                .orElseThrow(() -> new ResourceNotFoundException("Camión asignado no encontrado"));
        Orden orden = ordenRepository.findForUpdate(idOrden)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + idOrden));
        if (!estaAsignada(orden) || guiaRepository.findByOrdenIdOrden(idOrden).isPresent()) {
            throw new BusinessException("La orden ya fue despachada o no tiene estado Camión Asignado");
        }
        validarConductor(camion);
        var originalDriver=detalles.get(0).getAsignacionCamion().getConductorAsignado();
        if(originalDriver==null||!originalDriver.getIdUsuario().equals(camion.getConductor().getIdUsuario()))throw new BusinessException("El conductor actual no coincide con la asignación histórica");
        // Un camión puede tener varias órdenes y registrar su salida una a una.
        if (!"Disponible".equalsIgnoreCase(camion.getEstado()) && !"En Ruta".equalsIgnoreCase(camion.getEstado())) {
            throw new BusinessException("El camión asignado no puede realizar la salida");
        }
        Map<Integer, Long> cantidades = new TreeMap<>();
        loads.exigirCompleta(idOrden, idCamion);
        List<DetalleOrden> itemsOrden = detalleOrdenRepository.findByOrdenIdOrden(idOrden);
        if (itemsOrden.isEmpty()) throw new BusinessException("La orden no tiene productos");
        for (DetalleOrden det : itemsOrden) {
            if (det.getProducto() == null || det.getProducto().getIdProducto() == null
                    || det.getCantidadSolicitada() == null || det.getCantidadSolicitada() <= 0) {
                throw new BusinessException("La orden contiene cantidades o productos inválidos");
            }
            cantidades.merge(det.getProducto().getIdProducto(), det.getCantidadSolicitada().longValue(), Long::sum);
        }
        Map<Integer, Inventario> inventarios = new LinkedHashMap<>();
        for (var item : cantidades.entrySet()) {
            Inventario inv = inventarioRepository.findForUpdate(item.getKey())
                    .orElseThrow(() -> new BusinessException("Inventario no encontrado para producto " + item.getKey()));
            if (inv.getStockReservado() == null || inv.getStockReservado() < item.getValue()) {
                throw new BusinessException("Reserva insuficiente para producto " + item.getKey());
            }
            inventarios.put(item.getKey(), inv);
        }
        // Validar todo antes de emitir la guía o modificar reservas.
        GuiaRemision guia = guiaRemisionService.generarGuiaRemision(orden, camion);
        cantidades.forEach((producto, cantidad) -> {
            Inventario inv = inventarios.get(producto);
            inv.setStockReservado(Math.toIntExact(inv.getStockReservado() - cantidad));
            inventarioRepository.save(inv);
        });

        String estadoAnterior = orden.getEstado();
        orden.setEstado("Despachado");
        ordenRepository.save(orden);

        camion.setEstado("En Ruta");
        camionRepository.save(camion);

        Integer autorId = SecurityUtils.getCurrentUserId().orElse(null);
        logAuditoriaService.registrar(autorId, "SALIDA_DESPACHO", "orden", idOrden,
                estadoAnterior, "Despachado", ip, dispositivo,
                "Guía emitida: " + guia.getNumeroGrr() + ". Stock reservado deducido definitivamente.");

        return despachoMapper.toDto(guia);
    }

    private boolean estaAsignada(Orden orden) {
        return "Camión Asignado".equalsIgnoreCase(orden.getEstado())
                || "Asignado a Camión".equalsIgnoreCase(orden.getEstado());
    }

    private void validarConductor(Camion camion) {
        Usuario conductor = camion.getConductor();
        if (conductor == null || !Boolean.TRUE.equals(conductor.getEstado())
                || !"CHOFER_DE_REPARTO".equals(UserDetailsImpl.normalizeRole(conductor.getRol()))) {
            throw new BusinessException("El camión requiere un chofer de reparto activo");
        }
    }

    private void validarCapacidad(Camion camion, Collection<Orden> ordenes) {
        if (camion.getCapacidadMaximaKg() == null || camion.getCapacidadMaximaKg().signum() <= 0
                || camion.getCapacidadMaximaBultos() == null || camion.getCapacidadMaximaBultos() <= 0) {
            throw new BusinessException("El camión requiere capacidades de peso y bultos mayores que cero");
        }
        BigDecimal peso = BigDecimal.ZERO;
        long cantidad = 0;
        for (Orden orden : ordenes) {
            List<BultoConsolidado> bultos = bultoRepository.findByOrdenIdOrden(orden.getIdOrden());
            if (bultos.isEmpty()) throw new BusinessException("La orden " + orden.getIdOrden() + " no tiene bultos consolidados");
            for (BultoConsolidado bulto : bultos) {
                if (bulto.getPesoTotal() == null || bulto.getPesoTotal().signum() <= 0) {
                    throw new BusinessException("La orden " + orden.getIdOrden() + " contiene bultos sin peso válido");
                }
                peso = peso.add(bulto.getPesoTotal());
                cantidad++;
            }
        }
        if (peso.compareTo(camion.getCapacidadMaximaKg()) > 0 || cantidad > camion.getCapacidadMaximaBultos()) {
            throw new BusinessException("La carga total supera la capacidad de peso o bultos del camión");
        }
    }
}
