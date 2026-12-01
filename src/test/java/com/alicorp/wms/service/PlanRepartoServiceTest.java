package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.security.ResourceAccess;
import com.alicorp.wms.exception.BusinessException;
import org.junit.jupiter.api.*;
import java.time.LocalDate;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class PlanRepartoServiceTest {
 final ParadaRepartoRepository stops=mock(ParadaRepartoRepository.class);final CamionRepository trucks=mock(CamionRepository.class);final OrdenRepository orders=mock(OrdenRepository.class);final RutaEntregaRepository routes=mock(RutaEntregaRepository.class);final DetalleAsignacionCamionRepository assignments=mock(DetalleAsignacionCamionRepository.class);final ResourceAccess access=mock(ResourceAccess.class);final LogAuditoriaService audit=mock(LogAuditoriaService.class);
 final PlanRepartoService service=new PlanRepartoService(stops,trucks,orders,routes,assignments,access,audit);
 final Usuario driver=Usuario.builder().idUsuario(8).estado(true).rol("CHOFER_DE_REPARTO").build();
 final Camion truck=Camion.builder().idCamion(2).estado("En Ruta").conductor(driver).build();
 final Orden one=Orden.builder().idOrden(1).estado("Despachado").build();final Orden two=Orden.builder().idOrden(3).estado("Camión Asignado").build();
 DetalleAsignacionCamion link(Orden order){return DetalleAsignacionCamion.builder().orden(order).asignacionCamion(AsignacionCamion.builder().camion(truck).conductorAsignado(driver).build()).build();}
 @BeforeEach void setup(){when(trucks.findForUpdate(2)).thenReturn(Optional.of(truck));when(orders.findForUpdate(1)).thenReturn(Optional.of(one));when(orders.findForUpdate(3)).thenReturn(Optional.of(two));when(assignments.findByAsignacionCamionCamionIdCamion(2)).thenReturn(List.of(link(one),link(two)));when(assignments.findByOrdenIdOrden(1)).thenReturn(List.of(link(one)));when(assignments.findByOrdenIdOrden(3)).thenReturn(List.of(link(two)));when(routes.save(any())).thenAnswer(i->{var r=(RutaEntrega)i.getArgument(0);r.setIdRuta(9);return r;});}
 PlanRepartoRequestDTO dto(){var dto=new PlanRepartoRequestDTO();dto.setIdCamion(2);dto.setFechaRuta(LocalDate.now());dto.setOrdenesIds(List.of(3,1));return dto;}
 @Test void sequenceIsManualAndPreservesStockAndOrderStates(){service.planificar(dto(),"","");var saved=org.mockito.ArgumentCaptor.forClass(ParadaReparto.class);verify(stops,times(2)).save(saved.capture());assertEquals(3,saved.getAllValues().get(0).getIdOrden());assertEquals(1,saved.getAllValues().get(0).getSecuencia());assertEquals(1,saved.getAllValues().get(1).getIdOrden());assertEquals(2,saved.getAllValues().get(1).getSecuencia());assertEquals("Despachado",one.getEstado());verify(orders,never()).save(any());}
 @Test void missingTruckOrderRejected(){var dto=dto();dto.setOrdenesIds(List.of(1));assertThrows(BusinessException.class,()->service.planificar(dto,"",""));verify(stops,never()).save(any());}
 @Test void duplicateAndForeignOrdersRejected(){for(var ids:List.of(List.of(1,1),List.of(3,99))){var dto=dto();dto.setOrdenesIds(ids);assertThrows(BusinessException.class,()->service.planificar(dto,"",""));}}
 @Test void pastDateRejected(){var dto=dto();dto.setFechaRuta(LocalDate.now().minusDays(1));assertThrows(BusinessException.class,()->service.planificar(dto,"",""));verifyNoInteractions(trucks);}
 @Test void disabledDriverRejected(){driver.setEstado(false);assertThrows(BusinessException.class,()->service.planificar(dto(),"",""));}
 @Test void alreadyPlannedOrderRejected(){when(stops.findById(1)).thenReturn(Optional.of(ParadaReparto.builder().idOrden(1).build()));assertThrows(BusinessException.class,()->service.planificar(dto(),"",""));}
 @Test void ambiguousAssignmentRejected(){when(assignments.findByOrdenIdOrden(1)).thenReturn(List.of(link(one),link(one)));assertThrows(BusinessException.class,()->service.planificar(dto(),"",""));verify(stops,never()).save(any());}
}
