package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.CamionMapper;
import com.alicorp.wms.security.ResourceAccess;
import com.alicorp.wms.exception.BusinessException;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class CamionMaintenanceServiceTest {
 final CamionRepository trucks=mock(CamionRepository.class);final UsuarioRepository users=mock(UsuarioRepository.class);final DetalleAsignacionCamionRepository assignments=mock(DetalleAsignacionCamionRepository.class);final CamionMapper mapper=mock(CamionMapper.class);final ResourceAccess access=mock(ResourceAccess.class);final LogAuditoriaService audit=mock(LogAuditoriaService.class);
 final CamionMaintenanceService service=new CamionMaintenanceService(trucks,users,assignments,mapper,access,audit);
 final Camion truck=Camion.builder().idCamion(1).placa("PRU-001").estado("Disponible").build();
 @BeforeEach void setup(){when(trucks.findForUpdate(1)).thenReturn(Optional.of(truck));}
 CamionRequestDTO dto(){return CamionRequestDTO.builder().placa("PRU-002").marca("PRUEBA").capacidadMaximaKg(new BigDecimal("100.00")).capacidadMaximaBultos(10).build();}
 @Test void updateKeepsIdentityStateAndHistory(){service.actualizar(1,dto(),"","");assertEquals(1,truck.getIdCamion());assertEquals("Disponible",truck.getEstado());assertEquals("PRU-002",truck.getPlaca());verify(assignments,never()).deleteAll();}
 @Test void openOrderBlocksBothActions(){when(assignments.findByAsignacionCamionCamionIdCamion(1)).thenReturn(List.of(DetalleAsignacionCamion.builder().orden(Orden.builder().estado("Camión Asignado").build()).build()));assertThrows(BusinessException.class,()->service.actualizar(1,dto(),"",""));assertThrows(BusinessException.class,()->service.desactivar(1,"",""));}
 @Test void inRouteCannotBeChanged(){truck.setEstado("En Ruta");assertThrows(BusinessException.class,()->service.actualizar(1,dto(),"",""));assertThrows(BusinessException.class,()->service.desactivar(1,"",""));}
 @Test void inactiveDriverRejected(){var dto=dto();dto.setIdConductor(4);when(users.findById(4)).thenReturn(Optional.of(Usuario.builder().estado(false).rol("CHOFER_DE_REPARTO").build()));assertThrows(BusinessException.class,()->service.actualizar(1,dto,"",""));}
 @Test void differentRoleCannotDrive(){var dto=dto();dto.setIdConductor(4);when(users.findById(4)).thenReturn(Optional.of(Usuario.builder().estado(true).rol("ADMINISTRADOR").build()));assertThrows(BusinessException.class,()->service.actualizar(1,dto,"",""));}
 @Test void duplicatePlateRejected(){when(trucks.findByPlaca("PRU-002")).thenReturn(Optional.of(Camion.builder().idCamion(2).build()));assertThrows(BusinessException.class,()->service.actualizar(1,dto(),"",""));}
 @Test void invalidCapacityRejected(){var dto=dto();dto.setCapacidadMaximaKg(new BigDecimal("0"));assertThrows(BusinessException.class,()->service.actualizar(1,dto,"",""));dto.setCapacidadMaximaKg(new BigDecimal("1.001"));assertThrows(BusinessException.class,()->service.actualizar(1,dto,"",""));}
 @Test void deactivationDoesNotDeleteRecord(){service.desactivar(1,"","");assertEquals("Inactivo",truck.getEstado());verify(trucks,never()).delete(any(Camion.class));}
}
