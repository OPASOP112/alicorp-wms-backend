package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.*;
import com.alicorp.wms.security.*;
import com.alicorp.wms.exception.BusinessException;
import org.junit.jupiter.api.*;
import java.util.*;
import java.math.BigDecimal;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class WorkflowConcurrencyGuardsTest {
 final OrdenRepository orders=mock(OrdenRepository.class);
 final ListaRecoleccionRepository tasks=mock(ListaRecoleccionRepository.class);
 final AsignacionPickingRepository assignments=mock(AsignacionPickingRepository.class);
 final UsuarioRepository users=mock(UsuarioRepository.class);
 final ResourceAccess access=mock(ResourceAccess.class);
 final PickingMapper mapper=mock(PickingMapper.class);
 final LogAuditoriaService audit=mock(LogAuditoriaService.class);
 final BultoConsolidadoRepository packages=mock(BultoConsolidadoRepository.class);
 final DetalleOrdenRepository details=mock(DetalleOrdenRepository.class);
 final PickingService picking=new PickingService(assignments,access,tasks,mock(IncidenciaRepository.class),mock(DetalleIncidenciaRepository.class),orders,details,users,mock(InventarioRepository.class),mock(ProductoRepository.class),mapper,mock(IncidenciaMapper.class),audit);
 final BultoConsolidadoService packing=new BultoConsolidadoService(packages,orders,details,users,mock(BultoConsolidadoMapper.class),audit,mock(VerificacionConsolidacionService.class));
 final Orden order=Orden.builder().idOrden(1).estado("Asignado a Picking").build();
 final AsignacionPicking assignment=AsignacionPicking.builder().idAsignacion(2).estado("Asignado").build();
 final ListaRecoleccion task=ListaRecoleccion.builder().idLista(3).orden(order).asignacion(assignment).producto(Producto.builder().nombre("PRUEBA").build()).estado("Pendiente").cantidadSolicitada(1).cantidadRecolectada(1).build();
 @BeforeEach void setup(){when(orders.findForUpdate(1)).thenReturn(Optional.of(order));when(tasks.findOrderId(3)).thenReturn(Optional.of(1));when(tasks.findById(3)).thenReturn(Optional.of(task));when(tasks.save(any())).thenAnswer(i->i.getArgument(0));when(tasks.findByAsignacionIdAsignacion(2)).thenReturn(List.of(task));}
 @Test void taskIsLoadedAfterParentLock(){picking.finalizarTarea(3,"","");var sequence=inOrder(tasks,orders);sequence.verify(tasks).findOrderId(3);sequence.verify(orders).findForUpdate(1);sequence.verify(tasks).findById(3);assertEquals("En Consolidación",order.getEstado());}
 @Test void repeatedCompletionDoesNotWriteAgain(){picking.finalizarTarea(3,"","");assertThrows(BusinessException.class,()->picking.finalizarTarea(3,"",""));verify(tasks,times(1)).save(task);}
 @Test void alreadyCompletedTaskDoesNotProduceAudit(){task.setEstado("Recolectado");assertThrows(BusinessException.class,()->picking.finalizarTarea(3,"",""));verifyNoInteractions(audit);}
 @Test void unfinishedSiblingKeepsOrderInPicking(){when(tasks.countUnfinishedForAssignment(2)).thenReturn(1L);picking.finalizarTarea(3,"","");assertEquals("Asignado a Picking",order.getEstado());}
 @Test void wrongOrderStateCannotFinish(){order.setEstado("Despachado");assertThrows(BusinessException.class,()->picking.finalizarTarea(3,"",""));verify(tasks,never()).save(any());}
 @Test void inactivePickerCannotBeAssigned(){order.setEstado("Confirmado");when(users.findById(7)).thenReturn(Optional.of(Usuario.builder().estado(false).rol("OPERARIO_DE_PICKING").build()));var request=new AsignacionPickingRequestDTO();request.setIdOperarioPicking(7);assertThrows(BusinessException.class,()->picking.asignarPicking(1,request,"",""));verify(assignments,never()).save(any());}
 @Test void existingAssignmentCannotBeDuplicated(){order.setEstado("Confirmado");when(users.findById(7)).thenReturn(Optional.of(Usuario.builder().estado(true).rol("OPERARIO_DE_PICKING").build()));when(assignments.findByOrdenIdOrden(1)).thenReturn(Optional.of(assignment));var request=new AsignacionPickingRequestDTO();request.setIdOperarioPicking(7);assertThrows(BusinessException.class,()->picking.asignarPicking(1,request,"",""));verify(assignments,never()).save(any());}
 @Test void existingPackageCannotBeDuplicated(){order.setEstado("En Consolidación");when(packages.findByOrdenIdOrden(1)).thenReturn(List.of(new BultoConsolidado()));assertThrows(BusinessException.class,()->packing.empaquetar(1,null,"",""));verify(packages,never()).save(any());}
 @Test void measuredWeightRequired(){order.setEstado("En Consolidación");assertThrows(BusinessException.class,()->packing.empaquetar(1,null,"",""));verify(packages,never()).save(any());}
 @Test void alreadyPackedOrderCannotPackAgain(){order.setEstado("Listo para Despacho");assertThrows(BusinessException.class,()->packing.empaquetar(1,null,"",""));verify(packages,never()).save(any());}
}
