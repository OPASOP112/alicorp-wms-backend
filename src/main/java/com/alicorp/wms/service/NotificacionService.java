package com.alicorp.wms.service;
import com.alicorp.wms.dto.NotificacionResponseDTO;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service @RequiredArgsConstructor
public class NotificacionService {
 private final OrdenRepository orders;
 private final ListaRecoleccionRepository tasks;
 private final ResourceAccess access;
 @Transactional(readOnly=true)
 public List<NotificacionResponseDTO> pendientes(){
  String role=SecurityUtils.getCurrentUserDetails().map(u->UserDetailsImpl.normalizeRole(u.getUsuario().getRol())).orElse("");
  return pendientes(role,access.currentId());
 }
 List<NotificacionResponseDTO> pendientes(String role,Integer actor){
  var result=new ArrayList<NotificacionResponseDTO>();boolean admin="ADMINISTRADOR".equals(role);
  if(admin||"ENCARGADO_DE_ALMACEN".equals(role)){
   add(result,"asignar-picking","Pedidos por asignar a picking","/almacen/asignaciones",orders.countByEstado("Confirmado"));
   add(result,"asignar-camion","Pedidos listos para asignar a camión","/almacen/asignacion-camion",orders.countByEstado("Listo para Despacho"));
  }
  if(admin||"OPERARIO_DE_PICKING".equals(role))add(result,"picking","Tareas de picking pendientes","/picking/tareas",admin?tasks.countPendingAll():tasks.countPendingFor(actor));
  if(admin||"OPERARIO_DE_CONSOLIDACION".equals(role))add(result,"consolidacion","Pedidos por consolidar","/consolidacion/ordenes",orders.countByEstado("En Consolidación"));
  if("OPERARIO_DE_DESPACHO".equals(role))add(result,"bultos-listos","Pedidos con bultos listos pendientes de asignación de camión","/despacho/ordenes",orders.countByEstado("Listo para Despacho"));
  if(admin||"OPERARIO_DE_DESPACHO".equals(role))add(result,"despacho","Pedidos asignados pendientes de carga y salida","/despacho/ordenes",orders.countByEstado("Camión Asignado"));
  if(admin||"CHOFER_DE_REPARTO".equals(role))add(result,"reparto","Pedidos pendientes de entrega","/reparto/entregas",admin?orders.countInDelivery():orders.countInDeliveryFor(actor));
  return result;
 }
 private void add(List<NotificacionResponseDTO> target,String key,String message,String route,long count){if(count>0)target.add(new NotificacionResponseDTO(key,message,route,count));}
}
