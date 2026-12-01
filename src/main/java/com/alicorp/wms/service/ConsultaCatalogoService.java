package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.mapper.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service @RequiredArgsConstructor @Transactional(readOnly=true)
public class ConsultaCatalogoService {
 private final ClienteRepository clients;private final ProductoRepository products;private final UsuarioRepository users;private final CamionRepository trucks;
 private final ClienteMapper clientMapper;private final ProductoMapper productMapper;private final UsuarioMapper userMapper;private final CamionMapper truckMapper;private final InventarioRepository inventories;
 static PageRequest page(int index,int size,String id){if(index<0||size<1||size>100)throw new BusinessException("Página inválida: índice desde 0 y tamaño entre 1 y 100");return PageRequest.of(index,size,Sort.by(id).ascending());}
 static <T> Specification<T> search(String query,String... fields){
  String text=query==null?"":query.trim().toLowerCase(Locale.ROOT);if(text.length()>100)throw new BusinessException("La búsqueda admite hasta 100 caracteres");
  String pattern="%"+text.replace("\\","\\\\").replace("%","\\%").replace("_","\\_")+"%";
  return (root,q,cb)->{if(text.isEmpty())return cb.conjunction();var terms=new ArrayList<jakarta.persistence.criteria.Predicate>();for(String field:fields)terms.add(cb.like(cb.lower(root.get(field)),pattern,'\\'));return cb.or(terms.toArray(jakarta.persistence.criteria.Predicate[]::new));};
 }
 public PaginaClienteResponseDTO clientes(String q,int index,int size){var result=clients.findAll(search(q,"nombre","apellido","razonSocial","ruc","dni","distrito","direccion"),page(index,size,"idCliente"));return new PaginaClienteResponseDTO(result.getContent().stream().map(clientMapper::toDto).toList(),index,size,result.getTotalElements(),result.getTotalPages());}
 public PaginaUsuarioResponseDTO usuarios(String q,int index,int size){var result=users.findAll(search(q,"nombre","apellido","username","email","dni","rol"),page(index,size,"idUsuario"));return new PaginaUsuarioResponseDTO(result.getContent().stream().map(userMapper::toDto).toList(),index,size,result.getTotalElements(),result.getTotalPages());}
 public PaginaCamionResponseDTO camiones(String q,int index,int size){var result=trucks.findAll(search(q,"placa","marca","modelo","estado"),page(index,size,"idCamion"));return new PaginaCamionResponseDTO(result.getContent().stream().map(truckMapper::toDto).toList(),index,size,result.getTotalElements(),result.getTotalPages());}
 public PaginaProductoResponseDTO productos(String q,int index,int size){
  var result=products.findAll(search(q,"codigoGtin","nombre","descripcion","categoria","unidadMedida"),page(index,size,"idProducto"));
  var inventory=new HashMap<Integer,Inventario>();if(!result.isEmpty())for(var inv:inventories.findByProductoIdProductoIn(result.getContent().stream().map(Producto::getIdProducto).toList()))inventory.put(inv.getProducto().getIdProducto(),inv);
  var content=result.getContent().stream().map(product->{var inv=inventory.get(product.getIdProducto());var dto=productMapper.toDto(product,inv);int available=inv!=null&&inv.getStockDisponible()!=null?inv.getStockDisponible():0;int reserved=inv!=null&&inv.getStockReservado()!=null?inv.getStockReservado():0;dto.setStockFisico(available+reserved);dto.setEstadoStock(ProductoService.calcularEstadoStock(available,product.getStockMinimo()==null?0:product.getStockMinimo()));return dto;}).toList();
  return new PaginaProductoResponseDTO(content,index,size,result.getTotalElements(),result.getTotalPages());
 }
}
