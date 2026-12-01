package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.*;
import com.alicorp.wms.security.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.exception.BusinessException;
import org.junit.jupiter.api.*;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class PickingReassignmentTest {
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
 final ListaRecoleccion task=ListaRecoleccion.builder().idLista(3).orden(order).asignacion(assignment).producto(Producto.builder().nombre("PRUEBA").build()).estado("Pendiente").cantidadSolicitada(1).build();
 @BeforeEach void setup(){when(orders.findForUpdate(1)).thenReturn(Optional.of(order));when(tasks.findOrderId(3)).thenReturn(Optional.of(1));when(tasks.findById(3)).thenReturn(Optional.of(task));when(tasks.save(any())).thenAnswer(i->i.getArgument(0));when(tasks.findByAsignacionIdAsignacion(2)).thenReturn(List.of(task));}


 final Usuario oldPicker=Usuario.builder().idUsuario(7).build();
 final Usuario newPicker=Usuario.builder().idUsuario(8).estado(true).rol("OPERARIO_DE_PICKING").build();
 @BeforeEach void reassignmentSetup(){assignment.setOrden(order);assignment.setOperarioPicking(oldPicker);when(assignments.findByOrdenIdOrden(1)).thenReturn(Optional.of(assignment));when(users.findById(8)).thenReturn(Optional.of(newPicker));when(mapper.toDto(assignment)).thenReturn(new AsignacionPickingResponseDTO());when(access.currentId()).thenReturn(99);}
 AsignacionPickingRequestDTO request(){var request=new AsignacionPickingRequestDTO();request.setIdOperarioPicking(8);return request;}
 @Test void reassignPreservesTaskAndAssignmentIdentity(){picking.reasignarPicking(1,request(),"","");assertSame(newPicker,assignment.getOperarioPicking());assertSame(assignment,task.getAsignacion());assertEquals(3,task.getIdLista());verify(tasks,never()).save(any());verify(assignments).save(assignment);verify(audit).registrar(eq(99),eq("REASIGNAR_PICKING"),eq("orden"),eq(1),eq("Operario 7"),eq("Operario 8"),any(),any(),any());}
 @Test void repeatedSameTargetRejected(){picking.reasignarPicking(1,request(),"","");assertThrows(BusinessException.class,()->picking.reasignarPicking(1,request(),"",""));verify(assignments,times(1)).save(assignment);}
 @Test void collectedQuantityBlocksTransfer(){task.setCantidadRecolectada(1);assertThrows(BusinessException.class,()->picking.reasignarPicking(1,request(),"",""));assertSame(oldPicker,assignment.getOperarioPicking());}
 @Test void completedTaskBlocksTransfer(){task.setEstado("Recolectado");assertThrows(BusinessException.class,()->picking.reasignarPicking(1,request(),"",""));}
 @Test void startedAssignmentBlocksTransfer(){assignment.setEstado("En proceso");assertThrows(BusinessException.class,()->picking.reasignarPicking(1,request(),"",""));}
 @Test void inactiveTargetBlocked(){newPicker.setEstado(false);assertThrows(BusinessException.class,()->picking.reasignarPicking(1,request(),"",""));}
 @Test void wrongRoleBlocked(){newPicker.setRol("ADMINISTRADOR");assertThrows(BusinessException.class,()->picking.reasignarPicking(1,request(),"",""));}
 @Test void existingDateAloneDoesNotImplyWorkStarted(){task.setFechaInicio(java.time.LocalDateTime.now().minusDays(1));picking.reasignarPicking(1,request(),"","");assertSame(newPicker,assignment.getOperarioPicking());}
}
