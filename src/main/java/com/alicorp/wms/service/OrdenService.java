package com.alicorp.wms.service;

import com.alicorp.wms.dto.DetalleOrdenRequestDTO;
import com.alicorp.wms.dto.OrdenRequestDTO;
import com.alicorp.wms.dto.OrdenResponseDTO;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.exception.BusinessException;
import com.alicorp.wms.exception.InsufficientStockException;
import com.alicorp.wms.exception.ResourceNotFoundException;
import com.alicorp.wms.mapper.OrdenMapper;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final com.alicorp.wms.security.ResourceAccess resourceAccess;
    private final DetalleOrdenRepository detalleOrdenRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;
    private final OrdenMapper ordenMapper;
    private final LogAuditoriaService logAuditoriaService;

    @Transactional
    public OrdenResponseDTO crearOrden(OrdenRequestDTO request, String ip, String dispositivo) {
        Cliente cliente = clienteRepository.findForUpdate(request.getIdCliente())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + request.getIdCliente()));

        if (!Boolean.TRUE.equals(cliente.getEstado())) throw new BusinessException("El cliente está inactivo");

        Integer idVendedor = resourceAccess.currentId();

        Usuario usuarioVentas = usuarioRepository.findById(idVendedor)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + idVendedor));

        if (request.getDetalles() == null || request.getDetalles().isEmpty()) {
            throw new BusinessException("La orden debe incluir al menos un detalle de producto");
        }

        String numeroOrden = generarNumeroOrdenUnico();

        Orden orden = Orden.builder()
                .numeroOrden(numeroOrden)
                .cliente(cliente)
                .usuarioVentas(usuarioVentas)
                .prioridad(request.getPrioridad() != null ? request.getPrioridad() : "Normal")
                .observaciones(request.getObservaciones())
                .montoTotal(BigDecimal.ZERO)
                .estado("Confirmado")
                .fechaOrden(LocalDateTime.now())
                .fechaConfirmacion(LocalDateTime.now())
                .build();

        orden = ordenRepository.save(orden);

        BigDecimal montoTotal = BigDecimal.ZERO;
        List<DetalleOrden> detallesGuardados = new ArrayList<>();

        for (DetalleOrdenRequestDTO det : request.getDetalles().stream()
                .sorted(java.util.Comparator.comparing(DetalleOrdenRequestDTO::getEffectiveProductoId, java.util.Comparator.nullsLast(Integer::compareTo))).toList()) {
            Integer idProducto = det.getEffectiveProductoId();
            if (idProducto == null) {
                throw new BusinessException("Cada detalle debe contener un producto con su ID");
            }
            if (det.getCantidad() == null || det.getCantidad() <= 0) {
                throw new BusinessException("La cantidad solicitada debe ser mayor a 0");
            }

            Producto producto = productoRepository.findForUpdate(idProducto)
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + idProducto));
            if (!Boolean.TRUE.equals(producto.getEstado()) || producto.getPrecio() == null || producto.getPrecio().signum() < 0) {
                throw new BusinessException("Producto inactivo o sin precio válido");
            }

            Inventario inventario = inventarioRepository.findForUpdate(producto.getIdProducto())
                    .orElseThrow(() -> new ResourceNotFoundException("Inventario no encontrado para el producto: " + producto.getNombre()));

            if (inventario.getStockDisponible() == null || inventario.getStockDisponible() < det.getCantidad()) {
                throw new InsufficientStockException("Stock insuficiente para el producto: " + producto.getNombre()
                        + ". Stock actual: " + inventario.getStockDisponible());
            }

            inventario.setStockDisponible(inventario.getStockDisponible() - det.getCantidad());
            int stockRes = inventario.getStockReservado() != null ? inventario.getStockReservado() : 0;
            if (stockRes < 0 || (long)stockRes + det.getCantidad() > Integer.MAX_VALUE) throw new BusinessException("Reserva de inventario inválida");
            inventario.setStockReservado(stockRes + det.getCantidad());
            inventarioRepository.save(inventario);

            DetalleOrden detalleOrden = DetalleOrden.builder()
                    .orden(orden)
                    .producto(producto)
                    .cantidadSolicitada(det.getCantidad())
                    .precioUnitario(producto.getPrecio())
                    .build();

            detallesGuardados.add(detalleOrdenRepository.save(detalleOrden));

            BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(det.getCantidad()));
            montoTotal = montoTotal.add(subtotal);
        }

        orden.setMontoTotal(montoTotal);
        orden = ordenRepository.save(orden);

        Integer autorId = SecurityUtils.getCurrentUserId().orElse(idVendedor);
        logAuditoriaService.registrar(autorId, "CREAR_ORDEN", "orden", orden.getIdOrden(),
                null, "Confirmado", ip, dispositivo, "Orden registrada: " + orden.getNumeroOrden());

        return ordenMapper.toDto(orden, detallesGuardados);
    }

    @Transactional
    public OrdenResponseDTO crearOrdenBorrador(OrdenRequestDTO request, String ip, String dispositivo) {
        Cliente cliente = clienteRepository.findForUpdate(request.getIdCliente())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + request.getIdCliente()));

        if (!Boolean.TRUE.equals(cliente.getEstado())) throw new BusinessException("El cliente está inactivo");

        Integer idVendedor = resourceAccess.currentId();

        Usuario usuarioVentas = usuarioRepository.findById(idVendedor)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + idVendedor));

        if (request.getDetalles() == null || request.getDetalles().isEmpty()) {
            throw new BusinessException("La orden debe incluir al menos un detalle de producto");
        }

        String numeroOrden = generarNumeroOrdenUnico();

        Orden orden = Orden.builder()
                .numeroOrden(numeroOrden)
                .cliente(cliente)
                .usuarioVentas(usuarioVentas)
                .prioridad(request.getPrioridad() != null ? request.getPrioridad() : "Normal")
                .observaciones(request.getObservaciones())
                .montoTotal(BigDecimal.ZERO)
                .estado("Borrador")
                .fechaOrden(LocalDateTime.now())
                .build();

        orden = ordenRepository.save(orden);

        BigDecimal montoTotal = BigDecimal.ZERO;
        List<DetalleOrden> detallesGuardados = new ArrayList<>();

        for (DetalleOrdenRequestDTO det : request.getDetalles().stream()
                .sorted(java.util.Comparator.comparing(DetalleOrdenRequestDTO::getEffectiveProductoId, java.util.Comparator.nullsLast(Integer::compareTo))).toList()) {
            Integer idProducto = det.getEffectiveProductoId();
            if (idProducto == null) {
                throw new BusinessException("Cada detalle debe contener un producto con su ID");
            }
            if (det.getCantidad() == null || det.getCantidad() <= 0) {
                throw new BusinessException("La cantidad solicitada debe ser mayor a 0");
            }

            Producto producto = productoRepository.findForUpdate(idProducto)
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + idProducto));
            if (!Boolean.TRUE.equals(producto.getEstado()) || producto.getPrecio() == null || producto.getPrecio().signum() < 0) {
                throw new BusinessException("Producto inactivo o sin precio válido");
            }

            DetalleOrden detalleOrden = DetalleOrden.builder()
                    .orden(orden)
                    .producto(producto)
                    .cantidadSolicitada(det.getCantidad())
                    .precioUnitario(producto.getPrecio())
                    .build();

            detallesGuardados.add(detalleOrdenRepository.save(detalleOrden));

            BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(det.getCantidad()));
            montoTotal = montoTotal.add(subtotal);
        }

        orden.setMontoTotal(montoTotal);
        orden = ordenRepository.save(orden);

        Integer autorId = SecurityUtils.getCurrentUserId().orElse(idVendedor);
        logAuditoriaService.registrar(autorId, "CREAR_ORDEN_BORRADOR", "orden", orden.getIdOrden(),
                null, "Borrador", ip, dispositivo, "Orden borrador registrada: " + orden.getNumeroOrden());

        return ordenMapper.toDto(orden, detallesGuardados);
    }

    /** Edit and confirmation share one transaction; only the owner can mutate a draft. */
    @Transactional
    public OrdenResponseDTO guardarBorrador(Integer id, OrdenRequestDTO request, boolean confirmar,
                                            String ip, String dispositivo) {
        Orden orden = ordenRepository.findForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + id));
        Integer actor = resourceAccess.currentId();
        if (orden.getUsuarioVentas() == null || !java.util.Objects.equals(actor, orden.getUsuarioVentas().getIdUsuario())) {
            throw new org.springframework.security.access.AccessDeniedException("Solo puedes modificar tus propios borradores");
        }
        if (!"Borrador".equals(orden.getEstado())) {
            throw new BusinessException("La orden ya no es un borrador. Consulta su estado antes de continuar");
        }
        if (request.getIdCliente() == null || request.getDetalles() == null || request.getDetalles().isEmpty()) {
            throw new BusinessException("Selecciona cliente y al menos un producto");
        }
        if ((request.getPrioridad() != null && request.getPrioridad().length() > 10)
                || (request.getObservaciones() != null && request.getObservaciones().length() > 255)) {
            throw new BusinessException("Prioridad admite 10 caracteres y observaciones 255");
        }
        Cliente cliente = clienteRepository.findForUpdate(request.getIdCliente())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
        if (!Boolean.TRUE.equals(cliente.getEstado())) throw new BusinessException("El cliente está inactivo");

        // Stable product order also defines inventory lock order across confirmations.
        java.util.SortedMap<Integer, Integer> cantidades = new java.util.TreeMap<>();
        for (DetalleOrdenRequestDTO d : request.getDetalles()) {
            if (d == null || d.getEffectiveProductoId() == null || d.getEffectiveProductoId() <= 0
                    || d.getCantidad() == null || d.getCantidad() <= 0) {
                throw new BusinessException("Cada producto requiere un ID y una cantidad positiva");
            }
            if (cantidades.putIfAbsent(d.getEffectiveProductoId(), d.getCantidad()) != null) {
                throw new BusinessException("No repitas el mismo producto en el detalle");
            }
        }
        List<DetalleOrden> nuevos = new ArrayList<>();
        java.util.Map<Inventario, Integer> reservas = new java.util.LinkedHashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (var item : cantidades.entrySet()) {
            Producto producto = productoRepository.findForUpdate(item.getKey())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + item.getKey()));
            if (!Boolean.TRUE.equals(producto.getEstado()) || producto.getPrecio() == null || producto.getPrecio().signum() < 0) {
                throw new BusinessException("Producto inactivo o sin precio válido: " + item.getKey());
            }
            if (confirmar) {
                Inventario inventario = inventarioRepository.findForUpdate(item.getKey())
                        .orElseThrow(() -> new ResourceNotFoundException("Inventario no encontrado: " + item.getKey()));
                Integer disponible = inventario.getStockDisponible();
                int reservado = inventario.getStockReservado() == null ? 0 : inventario.getStockReservado();
                if (disponible == null || disponible < item.getValue()) {
                    throw new InsufficientStockException("Stock insuficiente para el producto: " + producto.getNombre());
                }
                if (reservado < 0 || (long) reservado + item.getValue() > Integer.MAX_VALUE) {
                    throw new BusinessException("Reserva de inventario inválida");
                }
                reservas.put(inventario, item.getValue());
            }
            nuevos.add(DetalleOrden.builder().orden(orden).producto(producto)
                    .cantidadSolicitada(item.getValue()).precioUnitario(producto.getPrecio()).build());
            total = total.add(producto.getPrecio().multiply(BigDecimal.valueOf(item.getValue())));
        }
        if (total.compareTo(new BigDecimal("99999999.99")) > 0) throw new BusinessException("El total excede el importe permitido");
        // Validate every line before changing managed entities; rollback covers writes and audit.
        reservas.forEach((inventario, cantidad) -> {
            inventario.setStockDisponible(inventario.getStockDisponible() - cantidad);
            inventario.setStockReservado((inventario.getStockReservado() == null ? 0 : inventario.getStockReservado()) + cantidad);
            inventarioRepository.save(inventario);
        });
        detalleOrdenRepository.deleteAll(detalleOrdenRepository.findByOrdenIdOrden(id));
        detalleOrdenRepository.flush();
        List<DetalleOrden> guardados = detalleOrdenRepository.saveAll(nuevos);
        orden.setCliente(cliente);
        orden.setPrioridad(request.getPrioridad() == null ? "Normal" : request.getPrioridad());
        orden.setObservaciones(request.getObservaciones());
        orden.setMontoTotal(total);
        if (confirmar) {
            orden.setEstado("Confirmado");
            orden.setFechaConfirmacion(LocalDateTime.now());
        }
        ordenRepository.save(orden);
        logAuditoriaService.registrar(actor, confirmar ? "CONFIRMAR_BORRADOR" : "EDITAR_BORRADOR",
                "orden", id, "Borrador", orden.getEstado(), ip, dispositivo,
                "Borrador actualizado: " + orden.getNumeroOrden());
        return ordenMapper.toDto(orden, guardados);
    }

    @Transactional(readOnly = true)
    public List<OrdenResponseDTO> listarTodos() {
        return ordenRepository.findAll().stream().filter(resourceAccess::canReadOrder).map(orden -> {
            resourceAccess.requireOrder(orden);
        List<DetalleOrden> detalles = detalleOrdenRepository.findByOrdenIdOrden(orden.getIdOrden());
            return ordenMapper.toDto(orden, detalles);
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrdenResponseDTO obtenerPorId(Long id) {
        Orden orden = ordenRepository.findById(id.intValue())
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con ID: " + id));
        resourceAccess.requireOrder(orden);
        List<DetalleOrden> detalles = detalleOrdenRepository.findByOrdenIdOrden(orden.getIdOrden());
        return ordenMapper.toDto(orden, detalles);
    }

    private String generarNumeroOrdenUnico() {
        long count = ordenRepository.countForNumberAllocation() + 1;
        String numero = String.format("ORD-%04d-%08d", java.time.LocalDate.now().getYear(), count);
        while (ordenRepository.existsByNumeroOrden(numero)) {
            count++;
            numero = String.format("ORD-%04d-%08d", java.time.LocalDate.now().getYear(), count);
        }
        return numero;
    }
}

