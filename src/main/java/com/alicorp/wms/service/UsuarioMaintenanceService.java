package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.UsuarioMapper;
import com.alicorp.wms.security.*;
import com.alicorp.wms.exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service @RequiredArgsConstructor
public class UsuarioMaintenanceService {
 private final UsuarioRepository users;
 private final AsignacionPickingRepository assignments;
 private final CamionRepository trucks;
 private final UsuarioMapper mapper;
 private final ResourceAccess access;
 private final LogAuditoriaService audit;
 private Usuario actor(){var user=users.findById(access.currentId()).orElseThrow(()->new ResourceNotFoundException("Usuario no encontrado"));if(!Boolean.TRUE.equals(user.getEstado()))throw new org.springframework.security.access.AccessDeniedException("La cuenta ya no está activa");return user;}
 private void dependencies(Integer id){
  if(assignments.findByOperarioPickingIdUsuario(id).stream().anyMatch(a->!("Completado".equals(a.getEstado()) || "Cancelado".equals(a.getEstado()) || "Reasignado".equals(a.getEstado()))))throw new BusinessException("El usuario tiene picking abierto; reasígnalo o complétalo antes de cambiar su rol o desactivarlo");
  if(!trucks.findByConductorIdUsuario(id).isEmpty())throw new BusinessException("El usuario figura como conductor de un camión; retira primero esa relación sin cargas abiertas");
 }
 @Transactional
 public UsuarioResponseDTO actualizar(Integer id,UsuarioUpdateDTO dto,String ip,String device){
  long admins=users.countActiveAdministratorsForUpdate();Usuario actor=actor();
  var target=users.findById(id).orElseThrow(()->new ResourceNotFoundException("Usuario no encontrado"));
  if(!Boolean.TRUE.equals(target.getEstado()))throw new BusinessException("El usuario está inactivo");
  UserRolePolicy.authorize(actor.getRol(),target.getRol());
  String next=UserRolePolicy.authorize(actor.getRol(),dto.getRol());String previous=UserDetailsImpl.normalizeRole(target.getRol());
  if(!previous.equals(next)){
   if(id.equals(actor.getIdUsuario()))throw new BusinessException("No puedes cambiar tu propio rol desde esta sesión");
   if("ADMINISTRADOR".equals(previous)&&admins<=1)throw new BusinessException("Debe conservarse un administrador activo");
   dependencies(id);
  }
  if(dto.getNombre()==null||dto.getNombre().isBlank()||dto.getNombre().length()>100||dto.getApellido()==null||dto.getApellido().isBlank()||dto.getApellido().length()>100||dto.getDni()==null||!dto.getDni().matches("[0-9]{8}")||dto.getEmail()==null||dto.getEmail().isBlank()||dto.getEmail().length()>150)throw new BusinessException("Revisa los datos obligatorios del usuario");
  users.findByDni(dto.getDni()).filter(u->!id.equals(u.getIdUsuario())).ifPresent(u->{throw new BusinessException("DNI registrado por otro usuario");});
  users.findByEmail(dto.getEmail()).filter(u->!id.equals(u.getIdUsuario())).ifPresent(u->{throw new BusinessException("Correo registrado por otro usuario");});
  target.setNombre(dto.getNombre().trim());target.setApellido(dto.getApellido().trim());target.setDni(dto.getDni());target.setEmail(dto.getEmail().trim());target.setRol(next);users.save(target);
  audit.registrar(actor.getIdUsuario(),"EDITAR_USUARIO","usuario",id,previous,next,ip,device,"Datos actualizados; credenciales y registro histórico conservados");return mapper.toDto(target);
 }
 @Transactional
 public UsuarioResponseDTO desactivar(Integer id,String ip,String device){
  long admins=users.countActiveAdministratorsForUpdate();Usuario actor=actor();
  var target=users.findById(id).orElseThrow(()->new ResourceNotFoundException("Usuario no encontrado"));
  UserRolePolicy.authorize(actor.getRol(),target.getRol());
  if(id.equals(actor.getIdUsuario()))throw new BusinessException("No puedes desactivar tu propia cuenta");
  if(!Boolean.TRUE.equals(target.getEstado()))throw new BusinessException("El usuario ya está inactivo");
  if("ADMINISTRADOR".equals(UserDetailsImpl.normalizeRole(target.getRol()))&&admins<=1)throw new BusinessException("Debe conservarse un administrador activo");
  dependencies(id);target.setEstado(false);users.save(target);
  audit.registrar(actor.getIdUsuario(),"DESACTIVAR_USUARIO","usuario",id,"Activo","Inactivo",ip,device,"Historial conservado; accesos posteriores rechazados");return mapper.toDto(target);
 }
}
