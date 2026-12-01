package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.security.ResourceAccess;
import com.alicorp.wms.exception.BusinessException;
import org.junit.jupiter.api.*;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class ScanVerificationServiceTest {
 final OrdenRepository orders=mock(OrdenRepository.class);
 final DetalleOrdenRepository details=mock(DetalleOrdenRepository.class);
 final VerificacionConsolidacionRepository records=mock(VerificacionConsolidacionRepository.class);
 final ResourceAccess access=mock(ResourceAccess.class);
 final LogAuditoriaService audit=mock(LogAuditoriaService.class);
 final VerificacionConsolidacionService service=new VerificacionConsolidacionService(orders,details,records,access,audit);
 final Orden order=Orden.builder().idOrden(1).estado("En Consolidación").build();
 final VerificacionConsolidacion record=VerificacionConsolidacion.builder().idOrden(1).idProducto(2).cantidadVerificada(0).build();
 @BeforeEach void setup(){when(orders.findForUpdate(1)).thenReturn(Optional.of(order));when(details.findByOrdenIdOrden(1)).thenReturn(List.of(DetalleOrden.builder().producto(Producto.builder().idProducto(2).codigoGtin("0123").nombre("PRUEBA").build()).cantidadSolicitada(3).build()));when(records.findByIdOrdenAndIdProducto(1,2)).thenReturn(Optional.of(record));when(access.currentId()).thenReturn(7);}
 ConsolidacionScanRequestDTO request(int expected,int count,String code){var dto=new ConsolidacionScanRequestDTO();dto.setCantidadEsperada(expected);dto.setCantidad(count);dto.setCodigo(code);return dto;}
 @Test void batchConfirmationPersistsQuantityAndRecordsManualAudit(){service.escanear(1,request(0,3,"0123"),"","");assertEquals(3,record.getCantidadVerificada());assertEquals(7,record.getIdUsuario());verify(audit).registrar(7,"CONFIRMAR_CONSOLIDACION","orden",1,"0","3","","","Confirmación manual del producto 2; cantidad verificada");service.exigirCompleta(1);}
 @Test void wrongCodeRejected(){assertThrows(BusinessException.class,()->service.escanear(1,request(0,1,"999"),"",""));verify(records,never()).save(any());}
 @Test void repeatCannotDoubleCount(){service.escanear(1,request(0,1,"0123"),"","");assertThrows(BusinessException.class,()->service.escanear(1,request(0,1,"0123"),"",""));assertEquals(1,record.getCantidadVerificada());}
 @Test void excessQuantityRejected(){assertThrows(BusinessException.class,()->service.escanear(1,request(0,4,"0123"),"",""));assertEquals(0,record.getCantidadVerificada());}
 @Test void incompleteVerificationBlocksPackaging(){record.setCantidadVerificada(2);assertThrows(BusinessException.class,()->service.exigirCompleta(1));}
}
