package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.EntregaMapper;
import com.alicorp.wms.security.ResourceAccess;
import com.alicorp.wms.exception.BusinessException;
import org.junit.jupiter.api.*;
import org.springframework.security.access.AccessDeniedException;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntregaServiceTest {
 final EntregaRepository deliveries=mock(EntregaRepository.class);
 final DetalleAsignacionCamionRepository links=mock(DetalleAsignacionCamionRepository.class);
 final ResourceAccess access=mock(ResourceAccess.class);
 final RutaEntregaRepository routes=mock(RutaEntregaRepository.class);
 final OrdenRepository orders=mock(OrdenRepository.class);
 final CamionRepository trucks=mock(CamionRepository.class);
 final LogAuditoriaService audit=mock(LogAuditoriaService.class);
 final EntregaService service=new EntregaService(mock(ParadaRepartoRepository.class),deliveries,links,access,routes,orders,trucks,mock(UsuarioRepository.class),mock(EntregaMapper.class),audit);
 final Usuario driver=Usuario.builder().idUsuario(8).rol("CHOFER_DE_REPARTO").estado(true).username("prueba").build();
 final Camion truck=Camion.builder().idCamion(9).conductor(driver).build();
 final Orden order=Orden.builder().idOrden(1).estado("Despachado").build();
 EntregaConfirmacionRequestDTO total(){return EntregaConfirmacionRequestDTO.builder().tipo("Total").dniReceptor("12345678").nombreReceptor("PRUEBA").build();}
 @BeforeEach void setup(){
  when(links.findByOrdenIdOrden(1)).thenReturn(List.of(DetalleAsignacionCamion.builder().asignacionCamion(AsignacionCamion.builder().camion(truck).conductorAsignado(driver).turno("Mañana").build()).build()));
  when(trucks.findForUpdate(9)).thenReturn(Optional.of(truck));
  when(orders.findForUpdate(1)).thenReturn(Optional.of(order));
  when(access.currentId()).thenReturn(7);
  when(routes.save(any())).thenAnswer(i->i.getArgument(0));
  when(deliveries.save(any())).thenAnswer(i->i.getArgument(0));
 }
 @Test void partialAndUnknownNeverWrite(){for(String type:List.of("Parcial","otro","")){var request=total();request.setTipo(type);assertThrows(BusinessException.class,()->service.confirmarEntrega(1,request,"",""));}verifyNoInteractions(deliveries,routes);}
 @Test void totalRequiresReceiver(){var r=total();r.setDniReceptor("123");assertThrows(BusinessException.class,()->service.confirmarEntrega(1,r,"",""));r.setDniReceptor("12345678");r.setNombreReceptor(" ");assertThrows(BusinessException.class,()->service.confirmarEntrega(1,r,"",""));verifyNoInteractions(deliveries);}
 @Test void rejectRequiresReason(){assertThrows(BusinessException.class,()->service.confirmarEntrega(1,EntregaConfirmacionRequestDTO.builder().tipo("Rechazada").build(),"",""));verifyNoInteractions(deliveries);}
 @Test void choosesAssignedTruckAndActualDriverEvenForAdmin(){service.confirmarEntrega(1,total(),"","");var captor=org.mockito.ArgumentCaptor.forClass(Entrega.class);verify(deliveries).save(captor.capture());assertSame(truck,captor.getValue().getRuta().getCamion());assertSame(driver,captor.getValue().getRepartidor());assertEquals("Entregado",order.getEstado());assertNotNull(order.getFechaEntregaReal());verify(trucks,never()).findAll();}
 @Test void rejectionDoesNotSetDeliveryDate(){service.confirmarEntrega(1,EntregaConfirmacionRequestDTO.builder().tipo("Rechazada").motivoNoEntrega("Cliente ausente").build(),"","");assertEquals("No Entregado",order.getEstado());assertNull(order.getFechaEntregaReal());}
 @Test void repeatedRequestDoesNotCreateSecondDelivery(){service.confirmarEntrega(1,total(),"","");assertThrows(BusinessException.class,()->service.confirmarEntrega(1,total(),"",""));verify(deliveries,times(1)).save(any());}
 @Test void existingDeliveryBlocksStaleOrderState(){when(deliveries.findByOrdenIdOrden(1)).thenReturn(Optional.of(new Entrega()));assertThrows(BusinessException.class,()->service.confirmarEntrega(1,total(),"",""));verify(deliveries,never()).save(any());}
 @Test void ownershipDeniedBeforeWrites(){doThrow(new AccessDeniedException("denied")).when(access).requireOrder(order);assertThrows(AccessDeniedException.class,()->service.confirmarEntrega(1,total(),"",""));verify(deliveries,never()).save(any());verify(routes,never()).save(any());}
 @Test void inactiveDriverBlocked(){driver.setEstado(false);assertThrows(BusinessException.class,()->service.confirmarEntrega(1,total(),"",""));verify(deliveries,never()).save(any());}
 @Test void missingAssignmentBlocked(){when(links.findByOrdenIdOrden(1)).thenReturn(List.of());assertThrows(BusinessException.class,()->service.confirmarEntrega(1,total(),"",""));verify(trucks,never()).findAll();}
 @Test void invalidCoordinatesRejectedBeforeMutation(){for(String coordinates:List.of("NaN,0","91,0","0,181","1,2,3","texto")){var dto=total();dto.setUbicacionGps(coordinates);assertThrows(BusinessException.class,()->service.confirmarEntrega(1,dto,"",""));}verifyNoInteractions(deliveries);}
 @Test void optionalGpsIsPreservedAndIncludedInAudit(){var dto=total();dto.setUbicacionGps("-12.046400,-77.042800");service.confirmarEntrega(1,dto,"","");var captured=org.mockito.ArgumentCaptor.forClass(Entrega.class);verify(deliveries).save(captured.capture());assertEquals(dto.getUbicacionGps(),captured.getValue().getUbicacionGps());verify(audit).registrar(any(),eq("CONFIRMAR_ENTREGA"),eq("orden"),eq(1),any(),any(),any(),any(),contains("metodo=API;tipo=Total;gps=-12.046400,-77.042800"));}
}
