package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.ProductoMapper;
import com.alicorp.wms.exception.*;
import com.alicorp.wms.security.ResourceAccess;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.BeanUtils;
import java.util.*;
import java.math.BigDecimal;
@Service @RequiredArgsConstructor
public class ProductoMaintenanceService {
 private final ProductoRepository products;
 private final InventarioRepository inventories;
 private final ProductoMapper mapper;
 private final ResourceAccess access;
 private final LogAuditoriaService audit;
 private Inventario inventory(Integer id){
  var inventory=inventories.findForUpdate(id).orElseThrow(()->new BusinessException("El producto no tiene inventario registrado"));
  if(inventory.getStockReservado()!=null&&inventory.getStockReservado()!=0)throw new BusinessException("El producto tiene reservas; no puede editarse o desactivarse mientras estén pendientes");
  return inventory;
 }
 private ProductoResponseDTO response(Producto product,Inventario inventory){
  var dto=mapper.toDto(product,inventory);
  int stock=inventory.getStockDisponible()==null?0:inventory.getStockDisponible();
  dto.setStockFisico(stock+(inventory.getStockReservado()==null?0:inventory.getStockReservado()));
  dto.setEstadoStock(ProductoService.calcularEstadoStock(stock,product.getStockMinimo()==null?0:product.getStockMinimo()));return dto;
 }
 @Transactional
 public ProductoResponseDTO actualizar(Integer id,ProductoDTO dto,String ip,String device){
  var product=products.findForUpdate(id).orElseThrow(()->new ResourceNotFoundException("Producto no encontrado"));
  if(!Boolean.TRUE.equals(product.getEstado()))throw new BusinessException("El producto está inactivo");
  var inventory=inventory(id);
  if(dto.getEstado()!=null&&!Boolean.TRUE.equals(dto.getEstado()))throw new BusinessException("Usa la desactivación para cambiar el estado");
  if(dto.getStockDisponible()!=null&&!Objects.equals(dto.getStockDisponible(),inventory.getStockDisponible()))throw new BusinessException("El stock cambió o se intentó ajustarlo; actualiza la consulta. Este formulario no ajusta inventario");
  text(dto.getCodigoGtin(),50,true);text(dto.getNombre(),150,true);text(dto.getDescripcion(),255,false);text(dto.getCategoria(),50,false);text(dto.getUnidadMedida(),20,false);
  text(dto.getUbicacionPasillo(),10,false);text(dto.getUbicacionEstante(),10,false);text(dto.getUbicacionNivel(),10,false);
  decimal(dto.getPrecio(),true);decimal(dto.getPeso(),false);
  if(dto.getStockMinimo()==null||dto.getStockMinimo()<0)throw new BusinessException("El stock mínimo debe ser un entero no negativo");
  products.findByCodigoGtin(dto.getCodigoGtin()).filter(p->!id.equals(p.getIdProducto())).ifPresent(p->{throw new BusinessException("El código pertenece a otro producto");});
  BeanUtils.copyProperties(dto,product,"idProducto","estado","fechaCreacion");
  inventory.setUbicacionPasillo(dto.getUbicacionPasillo());inventory.setUbicacionEstante(dto.getUbicacionEstante());inventory.setUbicacionNivel(dto.getUbicacionNivel());
  products.save(product);inventories.save(inventory);
  audit.registrar(access.currentId(),"EDITAR_PRODUCTO","producto",id,"Activo","Activo",ip,device,"Datos y ubicación actualizados; stock conservado");return response(product,inventory);
 }
 @Transactional
 public ProductoResponseDTO desactivar(Integer id,String ip,String device){
  var product=products.findForUpdate(id).orElseThrow(()->new ResourceNotFoundException("Producto no encontrado"));
  if(!Boolean.TRUE.equals(product.getEstado()))throw new BusinessException("El producto ya está inactivo");
  var inventory=inventory(id);product.setEstado(false);products.save(product);
  audit.registrar(access.currentId(),"DESACTIVAR_PRODUCTO","producto",id,"Activo","Inactivo",ip,device,"Registro e inventario conservados");return response(product,inventory);
 }
 private void text(String value,int max,boolean required){if((required&&(value==null||value.isBlank()))||(value!=null&&value.length()>max))throw new BusinessException("Revisa campos obligatorios y longitudes del producto");}
 private void decimal(BigDecimal value,boolean required){if(value==null){if(required)throw new BusinessException("El precio es obligatorio");return;}if(value.signum()<0||value.stripTrailingZeros().scale()>2||value.compareTo(new BigDecimal("99999999.99"))>0)throw new BusinessException("Precio y peso deben ser no negativos, con máximo dos decimales");}
}
