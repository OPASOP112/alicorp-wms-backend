package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.exception.*;
import com.alicorp.wms.security.ResourceAccess;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.LocalDateTime;
@Service @RequiredArgsConstructor
public class CargaBultoService {
 private final CamionRepository trucks;
 private final OrdenRepository orders;
 private final BultoConsolidadoRepository packages;
 private final DetalleAsignacionCamionRepository links;
 private final CargaBultoRepository loads;
 private final ResourceAccess access;
 private final LogAuditoriaService audit;
 private boolean assigned(Orden order){return "Camión Asignado".equals(order.getEstado())||"Asignado a Camión".equals(order.getEstado());}
 @Transactional(readOnly=true)
 public List<CargaBultoResponseDTO> consultar(Integer id){
  if(!trucks.existsById(id))throw new ResourceNotFoundException("Camión no encontrado");
  List<CargaBultoResponseDTO> result=new ArrayList<>();Set<Integer> seen=new HashSet<>();
  for(var link:links.findByAsignacionCamionCamionIdCamion(id)){
   Orden order=link.getOrden();if(!assigned(order))continue;
   for(var pack:packages.findByOrdenIdOrden(order.getIdOrden())){
    if(!seen.add(pack.getIdBulto()))continue;
    var load=loads.findById(pack.getIdBulto()).filter(l->id.equals(l.getIdCamion()));
    var row=new CargaBultoResponseDTO();row.setIdBulto(pack.getIdBulto());row.setIdOrden(order.getIdOrden());row.setNumeroOrden(order.getNumeroOrden());row.setCodigoBulto(pack.getCodigoBulto());row.setIdCamion(id);row.setCargado(load.isPresent());row.setFechaCarga(load.map(CargaBulto::getFechaCarga).orElse(null));result.add(row);
   }
  }
  return result;
 }
 @Transactional
 public CargaBultoResponseDTO cargar(Integer id,CargaBultoRequestDTO request,String ip,String device){
  trucks.findForUpdate(id).orElseThrow(()->new ResourceNotFoundException("Camión no encontrado"));
  var pack=packages.findByCodigoBulto(request.getCodigoBulto().trim()).orElseThrow(()->new BusinessException("Código de bulto no encontrado"));
  Orden order=orders.findForUpdate(pack.getOrden().getIdOrden()).orElseThrow(()->new ResourceNotFoundException("Orden no encontrada"));
  var assignment=links.findByOrdenIdOrden(order.getIdOrden());
  if(!assigned(order)||assignment.size()!=1||assignment.get(0).getAsignacionCamion()==null||assignment.get(0).getAsignacionCamion().getCamion()==null||!id.equals(assignment.get(0).getAsignacionCamion().getCamion().getIdCamion()))throw new BusinessException("El bulto no está pendiente de carga en este camión");
  if(loads.existsById(pack.getIdBulto()))throw new BusinessException("El bulto ya fue cargado; actualiza el manifiesto");
  loads.save(CargaBulto.builder().idBulto(pack.getIdBulto()).idCamion(id).idUsuario(access.currentId()).fechaCarga(LocalDateTime.now()).build());
  audit.registrar(access.currentId(),"CARGAR_BULTO","bulto_consolidado",pack.getIdBulto(),"Pendiente","Cargado",ip,device,"Camión "+id+"; orden "+order.getIdOrden());
  return consultar(id).stream().filter(r->r.getIdBulto().equals(pack.getIdBulto())).findFirst().orElseThrow(()->new BusinessException("No se pudo comprobar la carga"));
 }
 /** Caller holds truck, then order write locks in departure transaction. */
 public void exigirCompleta(Integer orderId,Integer truckId){
  var list=packages.findByOrdenIdOrden(orderId);
  if(list.isEmpty()||list.stream().anyMatch(p->loads.findById(p.getIdBulto()).filter(l->truckId.equals(l.getIdCamion())).isEmpty()))throw new BusinessException("Faltan bultos por cargar en el camión asignado");
 }
}
