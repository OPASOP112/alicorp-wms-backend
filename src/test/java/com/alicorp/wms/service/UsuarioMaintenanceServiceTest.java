package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.UsuarioMapper;
import com.alicorp.wms.security.ResourceAccess;
import com.alicorp.wms.exception.BusinessException;
import org.springframework.security.access.AccessDeniedException;
import org.junit.jupiter.api.*;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class UsuarioMaintenanceServiceTest {
 final UsuarioRepository users=mock(UsuarioRepository.class);
 final AsignacionPickingRepository assignments=mock(AsignacionPickingRepository.class);
 final CamionRepository trucks=mock(CamionRepository.class);
 final UsuarioMapper mapper=mock(UsuarioMapper.class);
 final ResourceAccess access=mock(ResourceAccess.class);
 final LogAuditoriaService audit=mock(LogAuditoriaService.class);
 final UsuarioMaintenanceService service=new UsuarioMaintenanceService(users,assignments,trucks,mapper,access,audit);
 final Usuario actor=Usuario.builder().idUsuario(1).rol("ADMINISTRADOR").estado(true).build();
 final Usuario target=Usuario.builder().idUsuario(2).rol("OPERARIO_DE_PICKING").estado(true).username("prueba").contrasenaHash("unchanged-test-value").build();
 @BeforeEach void setup(){when(access.currentId()).thenReturn(1);when(users.findById(1)).thenReturn(Optional.of(actor));when(users.findById(2)).thenReturn(Optional.of(target));when(users.countActiveAdministratorsForUpdate()).thenReturn(2L);}
 UsuarioUpdateDTO dto(){var dto=new UsuarioUpdateDTO();dto.setNombre("PRUEBA");dto.setApellido("Editado");dto.setDni("12345678");dto.setEmail("prueba@example.invalid");dto.setRol("OPERARIO_DE_PICKING");return dto;}
 @Test void metadataPreservesIdentityCredentialsAndRole(){service.actualizar(2,dto(),"","");assertEquals("PRUEBA",target.getNombre());assertEquals(2,target.getIdUsuario());assertEquals("prueba",target.getUsername());assertEquals("unchanged-test-value",target.getContrasenaHash());assertTrue(target.getEstado());}
 @Test void warehouseCannotModifyExistingAdministrator(){actor.setRol("ENCARGADO_DE_ALMACEN");target.setRol("ADMINISTRADOR");assertThrows(AccessDeniedException.class,()->service.actualizar(2,dto(),"",""));}
 @Test void warehouseCannotPromoteToAdministrator(){actor.setRol("ENCARGADO_DE_ALMACEN");var dto=dto();dto.setRol("ADMINISTRADOR");assertThrows(AccessDeniedException.class,()->service.actualizar(2,dto,"",""));}
 @Test void ownAccountCannotBeDeactivated(){assertThrows(BusinessException.class,()->service.desactivar(1,"",""));assertTrue(actor.getEstado());}
 @Test void lastAdministratorCannotBeDeactivatedOrDemoted(){target.setRol("ADMINISTRADOR");when(users.countActiveAdministratorsForUpdate()).thenReturn(1L);assertThrows(BusinessException.class,()->service.desactivar(2,"",""));assertThrows(BusinessException.class,()->service.actualizar(2,dto(),"",""));}
 @Test void pendingPickingBlocksDeactivationAndRoleChange(){when(assignments.findByOperarioPickingIdUsuario(2)).thenReturn(List.of(AsignacionPicking.builder().estado("Pendiente").build()));assertThrows(BusinessException.class,()->service.desactivar(2,"",""));var dto=dto();dto.setRol("REPRESENTANTE_DE_VENTAS");assertThrows(BusinessException.class,()->service.actualizar(2,dto,"",""));}
 @Test void unknownAssignmentStateBlocksSafely(){when(assignments.findByOperarioPickingIdUsuario(2)).thenReturn(List.of(AsignacionPicking.builder().build()));assertThrows(BusinessException.class,()->service.desactivar(2,"",""));}
 @Test void linkedTruckBlocksDeactivation(){when(trucks.findByConductorIdUsuario(2)).thenReturn(List.of(new Camion()));assertThrows(BusinessException.class,()->service.desactivar(2,"",""));}
 @Test void duplicateIdentityRejected(){when(users.findByDni("12345678")).thenReturn(Optional.of(actor));assertThrows(BusinessException.class,()->service.actualizar(2,dto(),"",""));}
 @Test void deactivationRetainsHistoricalAccount(){service.desactivar(2,"","");assertFalse(target.getEstado());assertEquals("prueba",target.getUsername());verify(users,never()).delete(any(Usuario.class));verify(audit).registrar(eq(1),eq("DESACTIVAR_USUARIO"),eq("usuario"),eq(2),any(),any(),any(),any(),any());}
}
