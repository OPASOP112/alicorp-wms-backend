package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.ClienteMapper;
import com.alicorp.wms.security.ResourceAccess;
import com.alicorp.wms.exception.*;
import java.util.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClienteMaintenanceServiceTest {
 final ClienteRepository customers=mock(ClienteRepository.class);
 final OrdenRepository orders=mock(OrdenRepository.class);
 final ClienteMapper mapper=mock(ClienteMapper.class);
 final ResourceAccess access=mock(ResourceAccess.class);
 final LogAuditoriaService audit=mock(LogAuditoriaService.class);
 final ClienteMaintenanceService service=new ClienteMaintenanceService(customers,orders,mapper,access,audit);
 final Cliente customer=Cliente.builder().idCliente(1).estado(true).nombre("Anterior").fechaRegistro(java.time.LocalDateTime.now()).build();
 @BeforeEach void setup(){when(customers.findForUpdate(1)).thenReturn(Optional.of(customer));when(access.currentId()).thenReturn(7);}
 ClienteDTO dto(){var dto=new ClienteDTO();dto.setIdCliente(999);dto.setRuc("20123456789");dto.setDni("12345678");dto.setNombre("Nuevo");dto.setApellido("PRUEBA");dto.setRazonSocial("PRUEBA");dto.setDireccion("PRUEBA");dto.setTelefono("999999999");dto.setEstado(true);return dto;}
 @Test void updatesWithoutChangingIdentityDateOrState(){var date=customer.getFechaRegistro();service.actualizar(1,dto(),"","");assertEquals(1,customer.getIdCliente());assertEquals(date,customer.getFechaRegistro());assertTrue(customer.getEstado());assertEquals("Nuevo",customer.getNombre());verify(customers).save(customer);verify(audit).registrar(eq(7),eq("EDITAR_CLIENTE"),eq("cliente"),eq(1),any(),any(),any(),any(),any());}
 @Test void refusesAnotherCustomersRuc(){when(customers.findByRuc(any())).thenReturn(Optional.of(Cliente.builder().idCliente(2).build()));assertThrows(BusinessException.class,()->service.actualizar(1,dto(),"",""));verify(customers,never()).save(any());}
 @Test void unchangedRucIsAllowed(){when(customers.findByRuc(any())).thenReturn(Optional.of(customer));service.actualizar(1,dto(),"","");verify(customers).save(customer);}
 @Test void refusesAnotherCustomersDni(){when(customers.findByDni(any())).thenReturn(Optional.of(Cliente.builder().idCliente(2).build()));assertThrows(BusinessException.class,()->service.actualizar(1,dto(),"",""));}
 @Test void updateCannotDeactivate(){var dto=dto();dto.setEstado(false);assertThrows(BusinessException.class,()->service.actualizar(1,dto,"",""));}
 @Test void refusesInactiveCustomer(){customer.setEstado(false);assertThrows(BusinessException.class,()->service.actualizar(1,dto(),"",""));}
 @Test void invalidDigitsOrLengthsRejected(){var dto=dto();dto.setRuc("abcdefghijk");assertThrows(BusinessException.class,()->service.actualizar(1,dto,"",""));dto.setRuc("20123456789");dto.setNombre("x".repeat(101));assertThrows(BusinessException.class,()->service.actualizar(1,dto,"",""));}
 @Test void openOrdersBlockDeactivation(){when(orders.existsByClienteIdClienteAndEstadoNotIn(eq(1),any())).thenReturn(true);assertThrows(BusinessException.class,()->service.desactivar(1,"",""));assertTrue(customer.getEstado());verifyNoInteractions(audit);}
 @Test void deactivationPreservesRecordAndAuditsOnce(){service.desactivar(1,"","");assertFalse(customer.getEstado());assertEquals(1,customer.getIdCliente());assertThrows(BusinessException.class,()->service.desactivar(1,"",""));verify(customers,times(1)).save(customer);verify(customers,never()).delete(any(Cliente.class));verify(audit).registrar(eq(7),eq("DESACTIVAR_CLIENTE"),eq("cliente"),eq(1),eq("Activo"),eq("Inactivo"),any(),any(),any());}
 @Test void missingCustomerReturnsNotFound(){when(customers.findForUpdate(1)).thenReturn(Optional.empty());assertThrows(ResourceNotFoundException.class,()->service.desactivar(1,"",""));}
}
