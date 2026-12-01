package com.alicorp.wms.security;
import java.util.Set;
import org.springframework.security.access.AccessDeniedException;
import com.alicorp.wms.exception.BusinessException;
public final class UserRolePolicy {
 private UserRolePolicy() {}
 private static final Set<String> OPERATIONAL=Set.of("REPRESENTANTE_DE_VENTAS","OPERARIO_DE_PICKING","OPERARIO_DE_CONSOLIDACION","OPERARIO_DE_DESPACHO","CHOFER_DE_REPARTO");
 public static String authorize(String actor,String requested){
  String role=UserDetailsImpl.normalizeRole(requested);
  if(!OPERATIONAL.contains(role)&&!Set.of("ADMINISTRADOR","ENCARGADO_DE_ALMACEN").contains(role)) throw new BusinessException("Rol no reconocido");
  String caller=UserDetailsImpl.normalizeRole(actor);
  if(caller.equals("ADMINISTRADOR") || (caller.equals("ENCARGADO_DE_ALMACEN") && OPERATIONAL.contains(role)))return role;
  throw new AccessDeniedException("No tienes permiso para asignar este rol");
 }
}
