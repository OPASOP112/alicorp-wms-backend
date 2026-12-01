package com.alicorp.wms.security;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class UserRolePolicyTest {
 @Test void verifiesEveryRolePair(){String[] roles={"ADMINISTRADOR","ENCARGADO_DE_ALMACEN","REPRESENTANTE_DE_VENTAS","OPERARIO_DE_PICKING","OPERARIO_DE_CONSOLIDACION","OPERARIO_DE_DESPACHO","CHOFER_DE_REPARTO"};for(int a=0;a<roles.length;a++)for(int r=0;r<roles.length;r++){String actor=roles[a],target=roles[r];if(a==0||(a==1&&r>=2))assertEquals(target,UserRolePolicy.authorize(actor,target));else assertThrows(org.springframework.security.access.AccessDeniedException.class,()->UserRolePolicy.authorize(actor,target));}}
 @Test void unknownRoleRejected(){assertThrows(com.alicorp.wms.exception.BusinessException.class,()->UserRolePolicy.authorize("ADMINISTRADOR","SUPERADMIN"));}
 @Test void acceptsKnownAccentedRole(){assertEquals("ENCARGADO_DE_ALMACEN",UserRolePolicy.authorize("Administrador","Encargado de Almacén"));}
 @Test void unauthenticatedDenied(){assertThrows(org.springframework.security.access.AccessDeniedException.class,()->UserRolePolicy.authorize("","CHOFER_DE_REPARTO"));}
}
