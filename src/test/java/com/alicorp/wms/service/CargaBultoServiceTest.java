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
class CargaBultoServiceTest {
 final CamionRepository trucks=mock(CamionRepository.class);final OrdenRepository orders=mock(OrdenRepository.class);final BultoConsolidadoRepository packages=mock(BultoConsolidadoRepository.class);final DetalleAsignacionCamionRepository links=mock(DetalleAsignacionCamionRepository.class);final CargaBultoRepository loads=mock(CargaBultoRepository.class);final ResourceAccess access=mock(ResourceAccess.class);
 final CargaBultoService service=new CargaBultoService(trucks,orders,packages,links,loads,access,mock(LogAuditoriaService.class));
 final Camion truck=Camion.builder().idCamion(3).build();final Orden order=Orden.builder().idOrden(1).numeroOrden("PRUEBA").estado("Camión Asignado").build();final BultoConsolidado pack=BultoConsolidado.builder().idBulto(2).codigoBulto("BULK-PRUEBA").orden(order).build();
 @BeforeEach void setup(){when(trucks.findForUpdate(3)).thenReturn(Optional.of(truck));when(orders.findForUpdate(1)).thenReturn(Optional.of(order));when(packages.findByCodigoBulto("BULK-PRUEBA")).thenReturn(Optional.of(pack));when(packages.findByOrdenIdOrden(1)).thenReturn(List.of(pack));when(links.findByOrdenIdOrden(1)).thenReturn(List.of(DetalleAsignacionCamion.builder().orden(order).asignacionCamion(AsignacionCamion.builder().camion(truck).build()).build()));}
 @Test void missingLoadBlocksDeparture(){assertThrows(BusinessException.class,()->service.exigirCompleta(1,3));}
 @Test void loadOnOtherTruckDoesNotAuthorizeDeparture(){when(loads.findById(2)).thenReturn(Optional.of(CargaBulto.builder().idCamion(4).build()));assertThrows(BusinessException.class,()->service.exigirCompleta(1,3));}
 @Test void completeLoadAllowsDeparture(){when(loads.findById(2)).thenReturn(Optional.of(CargaBulto.builder().idCamion(3).build()));assertDoesNotThrow(()->service.exigirCompleta(1,3));}
 @Test void repeatedPackageCannotBeLoadedTwice(){when(loads.existsById(2)).thenReturn(true);var dto=new CargaBultoRequestDTO();dto.setCodigoBulto("BULK-PRUEBA");assertThrows(BusinessException.class,()->service.cargar(3,dto,"",""));verify(loads,never()).save(any());}
 @Test void wrongTruckAssignmentRejected(){truck.setIdCamion(4);var dto=new CargaBultoRequestDTO();dto.setCodigoBulto("BULK-PRUEBA");assertThrows(BusinessException.class,()->service.cargar(3,dto,"",""));verify(loads,never()).save(any());}
}
