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
public class VerificacionConsolidacionService {
 private final OrdenRepository orders;
 private final DetalleOrdenRepository details;
 private final VerificacionConsolidacionRepository verification;
 private final ResourceAccess access;
 private final LogAuditoriaService audit;

 @Transactional(readOnly=true)
 public List<VerificacionProductoResponseDTO> consultar(Integer id){
  if(!orders.existsById(id))throw new ResourceNotFoundException("Orden no encontrada");
  return rows(id);
 }
 private List<VerificacionProductoResponseDTO> rows(Integer id){
  Map<Integer,VerificacionProductoResponseDTO> result=new TreeMap<>();
  for(var detail:details.findByOrdenIdOrden(id)){
   var product=detail.getProducto();
   var row=result.computeIfAbsent(product.getIdProducto(),key->{var dto=new VerificacionProductoResponseDTO();dto.setIdProducto(key);dto.setNombreProducto(product.getNombre());dto.setCodigoGtin(product.getCodigoGtin());dto.setCantidadSolicitada(0);dto.setCantidadVerificada(verification.findByIdOrdenAndIdProducto(id,key).map(VerificacionConsolidacion::getCantidadVerificada).orElse(0));return dto;});
   row.setCantidadSolicitada(Math.addExact(row.getCantidadSolicitada(),detail.getCantidadSolicitada()));
  }
  return new ArrayList<>(result.values());
 }
 @Transactional
 public List<VerificacionProductoResponseDTO> escanear(Integer id,ConsolidacionScanRequestDTO request,String ip,String device){
  Orden order=orders.findForUpdate(id).orElseThrow(()->new ResourceNotFoundException("Orden no encontrada"));
  if(!List.of("En Consolidación","Listo para Consolidar").contains(order.getEstado()))throw new BusinessException("La orden no está en consolidación");
  var row=rows(id).stream().filter(r->request.getCodigo()!=null&&request.getCodigo().trim().equals(r.getCodigoGtin())).findFirst().orElseThrow(()->new BusinessException("El código no pertenece a este pedido"));
  int current=row.getCantidadVerificada();
  if(request.getCantidadEsperada()==null||request.getCantidadEsperada()!=current)throw new BusinessException("La verificación cambió; actualiza antes de volver a escanear");
  if(request.getCantidad()==null||request.getCantidad()<=0||(long)current+request.getCantidad()>row.getCantidadSolicitada())throw new BusinessException("La cantidad supera lo pendiente de verificar");
  var record=verification.findByIdOrdenAndIdProducto(id,row.getIdProducto()).orElseGet(()->VerificacionConsolidacion.builder().idOrden(id).idProducto(row.getIdProducto()).build());
  record.setCantidadVerificada(current+request.getCantidad());record.setIdUsuario(access.currentId());record.setFechaVerificacion(LocalDateTime.now());verification.save(record);
  audit.registrar(access.currentId(),"CONFIRMAR_CONSOLIDACION","orden",id,String.valueOf(current),String.valueOf(record.getCantidadVerificada()),ip,device,"Confirmación manual del producto "+row.getIdProducto()+"; cantidad verificada");
  return rows(id);
 }
 /** Caller holds the order write lock in the packaging transaction. */
 public void exigirCompleta(Integer id){
  var rows=rows(id);
  if(rows.isEmpty()||rows.stream().anyMatch(r->!r.getCantidadSolicitada().equals(r.getCantidadVerificada())))throw new BusinessException("Verifica todos los productos y cantidades antes de empaquetar");
 }
}
