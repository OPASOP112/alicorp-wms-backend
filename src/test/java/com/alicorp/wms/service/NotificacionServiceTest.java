package com.alicorp.wms.service;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.security.ResourceAccess;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class NotificacionServiceTest {
 final OrdenRepository orders=mock(OrdenRepository.class);final ListaRecoleccionRepository tasks=mock(ListaRecoleccionRepository.class);final ResourceAccess access=mock(ResourceAccess.class);final NotificacionService service=new NotificacionService(orders,tasks,access);
 @Test void pickerOnlyReceivesOwnPendingTasks(){when(tasks.countPendingFor(5)).thenReturn(3L);var result=service.pendientes("OPERARIO_DE_PICKING",5);assertEquals(1,result.size());assertEquals(3L,result.get(0).getCantidad());assertEquals("/picking/tareas",result.get(0).getRuta());verifyNoInteractions(orders);verify(tasks,never()).countPendingAll();}
 @Test void driverCountIsScopedToCurrentIdentity(){when(orders.countInDeliveryFor(8)).thenReturn(2L);var result=service.pendientes("CHOFER_DE_REPARTO",8);assertEquals(2L,result.get(0).getCantidad());verify(orders,never()).countInDelivery();}
 @Test void salesDoesNotReceiveWarehouseOrDriverData(){assertTrue(service.pendientes("REPRESENTANTE_DE_VENTAS",2).isEmpty());verifyNoInteractions(orders,tasks);}
 @Test void consolidationReceivesOnlyItsQueue(){when(orders.countByEstado("En Consolidación")).thenReturn(1L);var result=service.pendientes("OPERARIO_DE_CONSOLIDACION",6);assertEquals(1,result.size());assertEquals("consolidacion",result.get(0).getClave());verifyNoInteractions(tasks);}
 @Test void dispatcherIsNotifiedAsSoonAsPackagesAreReadyEvenBeforeTruckAssignment(){when(orders.countByEstado("Listo para Despacho")).thenReturn(2L);var result=service.pendientes("OPERARIO_DE_DESPACHO",7);assertEquals(1,result.size());assertEquals("bultos-listos",result.get(0).getClave());assertEquals(2L,result.get(0).getCantidad());}
}
