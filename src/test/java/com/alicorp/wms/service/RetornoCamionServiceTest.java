package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.CamionMapper;
import com.alicorp.wms.security.ResourceAccess;
import com.alicorp.wms.exception.BusinessException;
import org.junit.jupiter.api.*;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class RetornoCamionServiceTest {
 final CamionRepository trucks=mock(CamionRepository.class);final UsuarioRepository users=mock(UsuarioRepository.class);final OrdenRepository orders=mock(OrdenRepository.class);final DetalleAsignacionCamionRepository details=mock(DetalleAsignacionCamionRepository.class);final AsignacionCamionRepository assignments=mock(AsignacionCamionRepository.class);final RutaEntregaRepository routes=mock(RutaEntregaRepository.class);final EntregaRepository deliveries=mock(EntregaRepository.class);final LogAuditoriaService audit=mock(LogAuditoriaService.class);
 final RetornoCamionService service=new RetornoCamionService(trucks,users,orders,details,assignments,routes,deliveries,mock(CamionMapper.class),mock(ResourceAccess.class),audit);
 final Camion truck=Camion.builder().idCamion(1).estado("En Ruta").build();final Orden order=Orden.builder().idOrden(2).estado("Entregado").build();
 final RutaEntrega route=RutaEntrega.builder().idRuta(3).estado("En Curso").build();final AsignacionCamion assignment=AsignacionCamion.builder().idAsignacionCamion(4).estado("Asignado").build();
 @BeforeEach void setup(){when(trucks.findForUpdate(1)).thenReturn(Optional.of(truck));when(details.findByAsignacionCamionCamionIdCamion(1)).thenReturn(List.of(DetalleAsignacionCamion.builder().orden(order).build()));when(orders.findForUpdate(2)).thenReturn(Optional.of(order));when(deliveries.findByOrdenIdOrden(2)).thenReturn(Optional.of(Entrega.builder().tipo("Total").estado("Entregado").build()));when(routes.findByCamionIdCamion(1)).thenReturn(List.of(route));when(assignments.findByCamionIdCamion(1)).thenReturn(List.of(assignment));}
 RetornoCamionRequestDTO dto(){var dto=new RetornoCamionRequestDTO();dto.setObservaciones("PRUEBA retorno físico registrado");return dto;}
 @Test void totalDeliveriesCloseRouteAndMakeTruckAvailableWithoutChangingOrder(){service.registrar(1,dto(),"","");assertEquals("Disponible",truck.getEstado());assertEquals("Completada",route.getEstado());assertEquals("Completado",assignment.getEstado());assertEquals("Entregado",order.getEstado());verify(orders,never()).save(any());}
 @Test void openAndRejectedOrdersBlockReturn(){for(String state:List.of("Despachado","Camión Asignado","No Entregado")){order.setEstado(state);assertThrows(BusinessException.class,()->service.registrar(1,dto(),"",""));}assertEquals("En Ruta",truck.getEstado());verify(trucks,never()).save(any());}
 @Test void deliveredStateWithoutEvidenceCannotAuthorizeReturn(){when(deliveries.findByOrdenIdOrden(2)).thenReturn(Optional.empty());assertThrows(BusinessException.class,()->service.registrar(1,dto(),"",""));}
 @Test void partialOrRejectedEvidenceCannotAuthorizeReturn(){when(deliveries.findByOrdenIdOrden(2)).thenReturn(Optional.of(Entrega.builder().tipo("Rechazada").estado("No Entregado").build()));assertThrows(BusinessException.class,()->service.registrar(1,dto(),"",""));}
 @Test void repeatedReturnDoesNotCreateAnotherSuccess(){service.registrar(1,dto(),"","");assertThrows(BusinessException.class,()->service.registrar(1,dto(),"",""));verify(trucks,times(1)).save(truck);}
 @Test void descriptionRequired(){var dto=dto();dto.setObservaciones(" ");assertThrows(BusinessException.class,()->service.registrar(1,dto,"",""));verifyNoInteractions(trucks);}
}
