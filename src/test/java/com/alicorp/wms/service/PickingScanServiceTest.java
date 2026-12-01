package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.*;
import com.alicorp.wms.security.*;
import com.alicorp.wms.exception.BusinessException;
import org.springframework.security.access.AccessDeniedException;
import org.junit.jupiter.api.*;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class PickingScanServiceTest {
 final OrdenRepository orders=mock(OrdenRepository.class);
 final ListaRecoleccionRepository tasks=mock(ListaRecoleccionRepository.class);
 final AsignacionPickingRepository assignments=mock(AsignacionPickingRepository.class);
 final IncidenciaRepository incidents=mock(IncidenciaRepository.class);
 final UsuarioRepository users=mock(UsuarioRepository.class);
 final InventarioRepository inventory=mock(InventarioRepository.class);
 final ResourceAccess access=mock(ResourceAccess.class);
 final LogAuditoriaService audit=mock(LogAuditoriaService.class);
 final PickingService service=new PickingService(assignments,access,tasks,incidents,mock(DetalleIncidenciaRepository.class),orders,mock(DetalleOrdenRepository.class),users,inventory,mock(ProductoRepository.class),mock(PickingMapper.class),mock(IncidenciaMapper.class),audit);
 final Orden order=Orden.builder().idOrden(1).estado("Asignado a Picking").build();
 final AsignacionPicking assignment=AsignacionPicking.builder().idAsignacion(2).estado("Asignado").build();
 final ListaRecoleccion task=ListaRecoleccion.builder().idLista(3).orden(order).asignacion(assignment).producto(Producto.builder().idProducto(4).codigoGtin("0123").estado(true).build()).cantidadSolicitada(2).cantidadRecolectada(0).estado("Pendiente").build();
 @BeforeEach void setup(){when(tasks.findOrderId(3)).thenReturn(Optional.of(1));when(orders.findForUpdate(1)).thenReturn(Optional.of(order));when(tasks.findById(3)).thenReturn(Optional.of(task));when(tasks.save(any())).thenAnswer(i->i.getArgument(0));when(tasks.findByAsignacionIdAsignacion(2)).thenReturn(List.of(task));when(access.currentId()).thenReturn(7);}
 PickingScanRequestDTO scan(int expected,int count,String code){var dto=new PickingScanRequestDTO();dto.setCantidadEsperada(expected);dto.setCantidad(count);dto.setCodigo(code);return dto;}
 @Test void correctCodePersistsActualQuantityWithoutChangingStock(){service.escanear(3,scan(0,1,"0123"),"","");assertEquals(1,task.getCantidadRecolectada());assertEquals("En Picking",order.getEstado());assertNotNull(task.getFechaInicio());verifyNoInteractions(inventory);}
 @Test void wrongCodeNeverChangesQuantity(){assertThrows(BusinessException.class,()->service.escanear(3,scan(0,1,"999"),"",""));assertEquals(0,task.getCantidadRecolectada());verify(tasks,never()).save(any());}
 @Test void repeatedExpectedQuantityCannotIncrementTwice(){service.escanear(3,scan(0,1,"0123"),"","");assertThrows(BusinessException.class,()->service.escanear(3,scan(0,1,"0123"),"",""));assertEquals(1,task.getCantidadRecolectada());}
 @Test void overcollectionBlocked(){assertThrows(BusinessException.class,()->service.escanear(3,scan(0,3,"0123"),"",""));assertEquals(0,task.getCantidadRecolectada());}
 @Test void incompleteTaskCannotFinish(){assertThrows(BusinessException.class,()->service.finalizarTarea(3,"",""));assertEquals(0,task.getCantidadRecolectada());verify(tasks,never()).save(any());}
 @Test void fullTaskCanFinishAfterScan(){service.escanear(3,scan(0,2,"0123"),"","");service.finalizarTarea(3,"","");assertEquals("Recolectado",task.getEstado());assertEquals("En Consolidación",order.getEstado());}
 @Test void openIncidentBlocksCompletion(){task.setCantidadRecolectada(2);when(incidents.findByOrdenIdOrden(1)).thenReturn(List.of(Incidencia.builder().etapa("Picking").estado("Registrada").build()));assertThrows(BusinessException.class,()->service.finalizarTarea(3,"",""));assertEquals("Pendiente",task.getEstado());}
 @Test void resolvedIncidentDoesNotBlockVerifiedCompletion(){task.setCantidadRecolectada(2);when(incidents.findByOrdenIdOrden(1)).thenReturn(List.of(Incidencia.builder().etapa("Picking").estado("Resuelta").build()));service.finalizarTarea(3,"","");assertEquals("Recolectado",task.getEstado());}
 @Test void otherOwnersTaskDeniedBeforeWrite(){doThrow(new AccessDeniedException("denied")).when(access).requireTask(task);assertThrows(AccessDeniedException.class,()->service.escanear(3,scan(0,1,"0123"),"",""));verify(tasks,never()).save(any());}
 @Test void resolutionDoesNotCollectOrAdjustStock(){var incident=Incidencia.builder().idIncidencia(8).orden(order).etapa("Picking").estado("Registrada").build();when(incidents.findOrderId(8)).thenReturn(Optional.of(1));when(incidents.findById(8)).thenReturn(Optional.of(incident));when(users.findById(7)).thenReturn(Optional.of(Usuario.builder().idUsuario(7).build()));var dto=new ResolucionIncidenciaRequestDTO();dto.setObservaciones("Producto físico revisado y reemplazado");service.resolverIncidencia(8,dto,"","");assertEquals("Resuelta",incident.getEstado());assertEquals(7,incident.getUsuarioResuelve().getIdUsuario());assertEquals(0,task.getCantidadRecolectada());verifyNoInteractions(inventory);assertThrows(BusinessException.class,()->service.resolverIncidencia(8,dto,"",""));}
}
