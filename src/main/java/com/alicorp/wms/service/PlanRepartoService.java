package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.exception.*;
import com.alicorp.wms.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
@Service @RequiredArgsConstructor
public class PlanRepartoService {
 private final ParadaRepartoRepository stops;
 private final CamionRepository trucks;
 private final OrdenRepository orders;
 private final RutaEntregaRepository routes;
 private final DetalleAsignacionCamionRepository assignments;
 private final ResourceAccess access;
 private final LogAuditoriaService audit;
 @Transactional
 public List<ParadaRepartoResponseDTO> planificar(PlanRepartoRequestDTO dto,String ip,String device){
  if(dto.getFechaRuta()==null||dto.getFechaRuta().isBefore(LocalDate.now()))throw new BusinessException("Selecciona una fecha de ruta actual o futura");
  var ids=dto.getOrdenesIds();
  if(ids==null||ids.isEmpty()||ids.size()>200||ids.stream().anyMatch(id->id==null||id<=0)||new HashSet<>(ids).size()!=ids.size())throw new BusinessException("Selecciona hasta 200 pedidos sin duplicados en el orden de las paradas");
  var truck=trucks.findForUpdate(dto.getIdCamion()).orElseThrow(()->new ResourceNotFoundException("Camión no encontrado"));
  if(!"Disponible".equals(truck.getEstado())&&!"En Ruta".equals(truck.getEstado()))throw new BusinessException("El camión no está habilitado para reparto");
  if(truck.getConductor()==null)throw new BusinessException("El camión no tiene conductor");
  CamionMaintenanceService.validateDriver(truck.getConductor());
  var linked=assignments.findByAsignacionCamionCamionIdCamion(truck.getIdCamion());
  Set<Integer> pending=new HashSet<>();
  for(var link:linked){var order=link.getOrden();if(order!=null&&eligible(order.getEstado())&&stops.findById(order.getIdOrden()).isEmpty())pending.add(order.getIdOrden());}
  if(!pending.equals(new HashSet<>(ids)))throw new BusinessException("Incluye exactamente los pedidos abiertos de este camión que aún no tienen una ruta planificada");
  for(var id:new TreeSet<>(ids)){
   var order=orders.findForUpdate(id).orElseThrow(()->new ResourceNotFoundException("Pedido no encontrado"));
   if(!eligible(order.getEstado())||stops.findById(id).isPresent())throw new BusinessException("El pedido cambió de estado o ya tiene una parada; actualiza la pantalla");
   var own=assignments.findByOrdenIdOrden(id);
   if(own.size()!=1||own.get(0).getAsignacionCamion()==null||own.get(0).getAsignacionCamion().getConductorAsignado()==null||!truck.getConductor().getIdUsuario().equals(own.get(0).getAsignacionCamion().getConductorAsignado().getIdUsuario())||own.get(0).getAsignacionCamion().getCamion()==null||!truck.getIdCamion().equals(own.get(0).getAsignacionCamion().getCamion().getIdCamion()))throw new BusinessException("El pedido no tiene una única asignación a este camión");
  }
  var existing=routes.findByRepartidorIdUsuario(truck.getConductor().getIdUsuario()).stream().filter(r->r.getCamion()!=null&&truck.getIdCamion().equals(r.getCamion().getIdCamion())&&dto.getFechaRuta().equals(r.getFechaRuta())&&"En Curso".equals(r.getEstado())).toList();
  if(existing.size()>1)throw new BusinessException("Existen rutas ambiguas para el camión y fecha");
  var route=existing.isEmpty()?routes.save(RutaEntrega.builder().camion(truck).repartidor(truck.getConductor()).fechaRuta(dto.getFechaRuta()).estado("En Curso").build()):existing.get(0);
  if(!stops.findByIdRutaOrderBySecuenciaAsc(route.getIdRuta()).isEmpty())throw new BusinessException("La secuencia de esta ruta ya fue planificada; se conserva su historial");
  int sequence=1;for(var id:ids)stops.save(ParadaReparto.builder().idOrden(id).idRuta(route.getIdRuta()).secuencia(sequence++).build());
  audit.registrar(access.currentId(),"PLANIFICAR_REPARTO","ruta_entrega",route.getIdRuta(),null,"En Curso",ip,device,"Secuencia manual de pedidos: "+ids);
  return stops.forRoute(route.getIdRuta());
 }
 @Transactional(readOnly=true)
 public List<PedidoRutaResponseDTO> planificables(Integer id){
  if(!trucks.existsById(id))throw new ResourceNotFoundException("Camión no encontrado");
  return assignments.findByAsignacionCamionCamionIdCamion(id).stream().map(DetalleAsignacionCamion::getOrden).filter(Objects::nonNull).filter(o->eligible(o.getEstado())&&stops.findById(o.getIdOrden()).isEmpty()).collect(java.util.stream.Collectors.toMap(Orden::getIdOrden,o->o,(a,b)->a,LinkedHashMap::new)).values().stream().map(o->new PedidoRutaResponseDTO(o.getIdOrden(),o.getNumeroOrden(),o.getCliente().getRazonSocial(),o.getCliente().getDireccion(),o.getEstado())).toList();
 }
 private boolean eligible(String state){return "Camión Asignado".equals(state)||"Despachado".equals(state)||"En Tránsito".equals(state);}
 @Transactional(readOnly=true)
 public List<ParadaRepartoResponseDTO> consultar(){
  String role=SecurityUtils.getCurrentUserDetails().map(u->UserDetailsImpl.normalizeRole(u.getUsuario().getRol())).orElse("");
  return "CHOFER_DE_REPARTO".equals(role)?stops.forDriver(access.currentId(),LocalDate.now()):stops.forManagers(LocalDate.now());
 }
}
