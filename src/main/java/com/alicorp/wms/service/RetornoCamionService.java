package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.CamionMapper;
import com.alicorp.wms.security.ResourceAccess;
import com.alicorp.wms.exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service @RequiredArgsConstructor
public class RetornoCamionService {
 private final CamionRepository trucks;
 private final UsuarioRepository users;
 private final OrdenRepository orders;
 private final DetalleAsignacionCamionRepository details;
 private final AsignacionCamionRepository assignments;
 private final RutaEntregaRepository routes;
 private final EntregaRepository deliveries;
 private final CamionMapper mapper;
 private final ResourceAccess access;
 private final LogAuditoriaService audit;
 @Transactional
 public CamionResponseDTO registrar(Integer id,RetornoCamionRequestDTO dto,String ip,String device){
  if(dto.getObservaciones()==null||dto.getObservaciones().isBlank()||dto.getObservaciones().length()>200)throw new BusinessException("Describe el retorno físico en un máximo de 200 caracteres");
  users.countActiveAdministratorsForUpdate();
  var truck=trucks.findForUpdate(id).orElseThrow(()->new ResourceNotFoundException("Camión no encontrado"));
  if(!"En Ruta".equals(truck.getEstado()))throw new BusinessException("Solo puede registrarse retorno de un camión en ruta; no repitas un retorno ya confirmado");
  var links=details.findByAsignacionCamionCamionIdCamion(id);if(links.isEmpty())throw new BusinessException("El camión no tiene pedidos de reparto para comprobar su retorno");
  var ids=new TreeSet<Integer>();for(var link:links){if(link.getOrden()==null)throw new BusinessException("Asignación de camión inconsistente");ids.add(link.getOrden().getIdOrden());}
  for(var oid:ids){
   var order=orders.findForUpdate(oid).orElseThrow(()->new ResourceNotFoundException("Pedido no encontrado"));
   if(!"Entregado".equals(order.getEstado()))throw new BusinessException("Todos los pedidos deben estar entregados. Los pedidos abiertos o rechazados bloquean el retorno; no se ha definido devolución de stock");
   var delivery=deliveries.findByOrdenIdOrden(oid).orElseThrow(()->new BusinessException("Falta la evidencia de entrega del pedido "+oid));
   if(!"Total".equals(delivery.getTipo())||!"Entregado".equals(delivery.getEstado()))throw new BusinessException("El retorno requiere entregas totales confirmadas");
  }
  for(var route:routes.findByCamionIdCamion(id)){if("En Curso".equals(route.getEstado())){route.setEstado("Completada");routes.save(route);}}
  for(var assignment:assignments.findByCamionIdCamion(id)){assignment.setEstado("Completado");assignments.save(assignment);}
  truck.setEstado("Disponible");trucks.save(truck);
  audit.registrar(access.currentId(),"REGISTRAR_RETORNO_CAMION","camion",id,"En Ruta","Disponible",ip,device,"Retorno físico confirmado: "+dto.getObservaciones().trim());
  return mapper.toDto(truck);
 }
}
