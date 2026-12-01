package com.alicorp.wms.service;

import com.alicorp.wms.dto.EntregaConfirmacionRequestDTO;
import com.alicorp.wms.dto.EntregaResponseDTO;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.exception.BusinessException;
import com.alicorp.wms.exception.ResourceNotFoundException;
import com.alicorp.wms.mapper.EntregaMapper;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EntregaService {

    private final ParadaRepartoRepository plannedStops;
    private final EntregaRepository entregaRepository;
    private final DetalleAsignacionCamionRepository asignaciones;
    private final com.alicorp.wms.security.ResourceAccess resourceAccess;
    private final RutaEntregaRepository rutaEntregaRepository;
    private final OrdenRepository ordenRepository;
    private final CamionRepository camionRepository;
    private final UsuarioRepository usuarioRepository;
    private final EntregaMapper entregaMapper;
    private final LogAuditoriaService logAuditoriaService;

    @Transactional
    public EntregaResponseDTO confirmarEntrega(Integer idOrden,
                                               EntregaConfirmacionRequestDTO request,
                                               String ip,
                                               String dispositivo) {
        String tipo = request.getTipo() == null ? "" : request.getTipo().trim();
        if (!tipo.equalsIgnoreCase("Total") && !tipo.equalsIgnoreCase("Rechazada"))
            throw new BusinessException("Solo se admite entrega Total o Rechazada; la entrega parcial no está habilitada");
        boolean esEntregado = tipo.equalsIgnoreCase("Total");
        tipo = esEntregado ? "Total" : "Rechazada";
        if (esEntregado && (request.getDniReceptor() == null || !request.getDniReceptor().matches("[0-9]{8}")
                || request.getNombreReceptor() == null || request.getNombreReceptor().isBlank()))
            throw new BusinessException("La entrega total requiere DNI de 8 dígitos y nombre del receptor");
        if (!esEntregado && (request.getMotivoNoEntrega() == null || request.getMotivoNoEntrega().isBlank()))
            throw new BusinessException("El rechazo requiere motivo de no entrega");
        validarLongitud(request.getDniReceptor(),8); validarLongitud(request.getNombreReceptor(),100);
        validarLongitud(request.getUbicacionGps(),50); validarLongitud(request.getMotivoNoEntrega(),50);
        validarLongitud(request.getDescripcionNoEntrega(),255); validarLongitud(request.getFirmaDigital(),500);
        validarGps(request.getUbicacionGps());
        var detalles = asignaciones.findByOrdenIdOrden(idOrden);
        if (detalles.size()!=1 || detalles.get(0).getAsignacionCamion()==null
                || detalles.get(0).getAsignacionCamion().getCamion()==null)
            throw new BusinessException("La orden requiere una única asignación de camión");
        var asignacion=detalles.get(0).getAsignacionCamion();
        Camion camion=camionRepository.findForUpdate(asignacion.getCamion().getIdCamion())
                .orElseThrow(()->new ResourceNotFoundException("Camión asignado no encontrado"));
        Orden orden=ordenRepository.findForUpdate(idOrden)
                .orElseThrow(()->new ResourceNotFoundException("Orden no encontrada"));
        resourceAccess.requireOrder(orden);
        if ((!"Despachado".equalsIgnoreCase(orden.getEstado()) && !"En Tránsito".equalsIgnoreCase(orden.getEstado()))
                || entregaRepository.findByOrdenIdOrden(idOrden).isPresent())
            throw new BusinessException("La orden ya tiene una entrega registrada o no está despachada");
        Usuario repartidor=asignacion.getConductorAsignado();
        if(repartidor==null||camion.getConductor()==null||!repartidor.getIdUsuario().equals(camion.getConductor().getIdUsuario()))throw new BusinessException("El conductor actual no coincide con la asignación de reparto");
        if(repartidor==null || !Boolean.TRUE.equals(repartidor.getEstado())
                || !"CHOFER_DE_REPARTO".equals(com.alicorp.wms.security.UserDetailsImpl.normalizeRole(repartidor.getRol())))
            throw new BusinessException("El camión requiere un chofer de reparto activo");
        Integer idRepartidor=resourceAccess.currentId();
        var rutas=rutaEntregaRepository.findByRepartidorIdUsuario(repartidor.getIdUsuario()).stream()
                .filter(r->r.getCamion()!=null && camion.getIdCamion().equals(r.getCamion().getIdCamion())
                        && LocalDate.now().equals(r.getFechaRuta()) && "En Curso".equals(r.getEstado())).toList();
        if(rutas.size()>1) throw new BusinessException("Existen rutas ambiguas para el camión y conductor");
        RutaEntrega ruta;
        var stop=plannedStops.findById(idOrden);
        if(stop.isPresent()) {
            ruta=rutaEntregaRepository.findById(stop.get().getIdRuta()).orElseThrow(()->new BusinessException("Ruta planificada no encontrada"));
            if(!ruta.getCamion().getIdCamion().equals(camion.getIdCamion()) || !ruta.getRepartidor().getIdUsuario().equals(repartidor.getIdUsuario()))throw new BusinessException("La parada no coincide con el camión y conductor actuales");
            if(ruta.getFechaRuta().isAfter(LocalDate.now()))throw new BusinessException("La ruta está planificada para una fecha futura");
        } else if(rutas.isEmpty()) {
            ruta=rutaEntregaRepository.save(RutaEntrega.builder().camion(camion).repartidor(repartidor)
                    .fechaRuta(LocalDate.now()).turno(asignacion.getTurno()).estado("En Curso").build());
        } else ruta=rutas.get(0);
        String estadoEntrega=esEntregado ? "Entregado" : "No Entregado";
        Entrega entrega = Entrega.builder()
                .orden(orden)
                .ruta(ruta)
                .repartidor(repartidor)
                .tipo(tipo)
                .dniReceptor(request.getDniReceptor())
                .nombreReceptor(request.getNombreReceptor())
                .fechaEntrega(LocalDateTime.now())
                .ubicacionGps(request.getUbicacionGps())
                .motivoNoEntrega(request.getMotivoNoEntrega())
                .descripcionNoEntrega(request.getDescripcionNoEntrega())
                .firmaDigital(request.getFirmaDigital())
                .estado(estadoEntrega)
                .build();

        entrega = entregaRepository.save(entrega);

        String estadoAnterior = orden.getEstado();
        orden.setEstado(estadoEntrega);
        if (esEntregado) {
            orden.setFechaEntregaReal(LocalDateTime.now());
        }
        ordenRepository.save(orden);

        logAuditoriaService.registrar(idRepartidor, "CONFIRMAR_ENTREGA", "orden", idOrden,
                estadoAnterior, estadoEntrega, ip, dispositivo,
                "metodo=API;tipo=" + tipo + ";gps=" + (request.getUbicacionGps()==null||request.getUbicacionGps().isBlank()?"no informado":request.getUbicacionGps()) + ";conductor=" + repartidor.getUsername());

        return entregaMapper.toDto(entrega);
    }
    private void validarGps(String gps) {
        if(gps==null||gps.isBlank())return;
        try {
            String[] parts=gps.split(",",-1);if(parts.length!=2)throw new IllegalArgumentException();
            double latitude=Double.parseDouble(parts[0].trim()),longitude=Double.parseDouble(parts[1].trim());
            if(!Double.isFinite(latitude)||!Double.isFinite(longitude)||Math.abs(latitude)>90||Math.abs(longitude)>180)throw new IllegalArgumentException();
        } catch(IllegalArgumentException e){throw new BusinessException("GPS inválido: ingresa latitud,longitud dentro de sus rangos");}
    }
    private void validarLongitud(String value,int max) {
        if(value!=null && value.length()>max) throw new BusinessException("Un campo supera su longitud permitida: " + max);
    }
}
