package com.alicorp.wms.service;

import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.exception.*;
import com.alicorp.wms.mapper.CamionMapper;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CamionMaintenanceService {
 private final CamionRepository trucks;
 private final UsuarioRepository users;
 private final DetalleAsignacionCamionRepository assignments;
 private final CamionMapper mapper;
 private final ResourceAccess access;
 private final LogAuditoriaService audit;

 public static void validate(CamionRequestDTO dto) {
  if(dto.getPlaca()==null || !dto.getPlaca().matches("[A-Z0-9]{3}-[0-9]{3}")) throw new BusinessException("La placa debe tener formato ABC-123");
  if((dto.getMarca()!=null&&dto.getMarca().length()>50)||(dto.getModelo()!=null&&dto.getModelo().length()>50)) throw new BusinessException("Marca y modelo admiten hasta 50 caracteres");
  var weight=dto.getCapacidadMaximaKg();
  if(weight!=null&&(weight.signum()<=0 || weight.scale()>2 || weight.compareTo(new java.math.BigDecimal("99999999.99"))>0)) throw new BusinessException("Capacidad en kg inválida; usa un valor positivo con hasta dos decimales");
  if(dto.getCapacidadMaximaBultos()!=null&&dto.getCapacidadMaximaBultos()<=0) throw new BusinessException("La capacidad de bultos debe ser positiva");
 }
 public static void validateDriver(Usuario driver) {
  if(!Boolean.TRUE.equals(driver.getEstado()) || !"CHOFER_DE_REPARTO".equals(UserDetailsImpl.normalizeRole(driver.getRol()))) throw new BusinessException("Selecciona un conductor activo con rol de reparto");
 }
 private Camion available(Integer id) {
  var truck=trucks.findForUpdate(id).orElseThrow(()->new ResourceNotFoundException("Camión no encontrado"));
  if(!"Disponible".equals(truck.getEstado())) throw new BusinessException("Solo puede mantenerse un camión disponible; no se cambia el estado de una ruta desde el catálogo");
  boolean open=assignments.findByAsignacionCamionCamionIdCamion(id).stream().anyMatch(a->a.getOrden()==null || !("Entregado".equals(a.getOrden().getEstado()) || "No Entregado".equals(a.getOrden().getEstado()) || "NoEntregado".equals(a.getOrden().getEstado()) || "Cancelado".equals(a.getOrden().getEstado())));
  if(open) throw new BusinessException("El camión tiene pedidos abiertos; no puede modificarse ni desactivarse");
  return truck;
 }
 @Transactional
 public CamionResponseDTO actualizar(Integer id,CamionRequestDTO dto,String ip,String device) {
  // Same lock order as user maintenance: users, then truck. Reload driver after lock.
  users.countActiveAdministratorsForUpdate();
  validate(dto);var truck=available(id);
  trucks.findByPlaca(dto.getPlaca()).filter(other->!id.equals(other.getIdCamion())).ifPresent(other->{throw new BusinessException("Placa registrada por otro camión");});
  Usuario driver=null;
  if(dto.getIdConductor()!=null){driver=users.findById(dto.getIdConductor()).orElseThrow(()->new ResourceNotFoundException("Conductor no encontrado"));validateDriver(driver);}
  truck.setPlaca(dto.getPlaca());truck.setMarca(dto.getMarca());truck.setModelo(dto.getModelo());truck.setCapacidadMaximaKg(dto.getCapacidadMaximaKg());truck.setCapacidadMaximaBultos(dto.getCapacidadMaximaBultos());truck.setConductor(driver);trucks.save(truck);
  audit.registrar(access.currentId(),"EDITAR_CAMION","camion",id,"Disponible","Disponible",ip,device,"Metadatos actualizados sin alterar asignaciones ni historial");
  return mapper.toDto(truck);
 }
 @Transactional
 public CamionResponseDTO desactivar(Integer id,String ip,String device) {
  users.countActiveAdministratorsForUpdate();var truck=available(id);truck.setEstado("Inactivo");trucks.save(truck);
  audit.registrar(access.currentId(),"DESACTIVAR_CAMION","camion",id,"Disponible","Inactivo",ip,device,"Registro e historial conservados");return mapper.toDto(truck);
 }
}
