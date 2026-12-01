package com.alicorp.wms.service;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.ProductoMapper;
import com.alicorp.wms.security.ResourceAccess;
import com.alicorp.wms.exception.BusinessException;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class ProductoMaintenanceServiceTest {
 final ProductoRepository products=mock(ProductoRepository.class);final InventarioRepository inventories=mock(InventarioRepository.class);final ProductoMapper mapper=mock(ProductoMapper.class);final ResourceAccess access=mock(ResourceAccess.class);final LogAuditoriaService audit=mock(LogAuditoriaService.class);
 final ProductoMaintenanceService service=new ProductoMaintenanceService(products,inventories,mapper,access,audit);
 final Producto product=Producto.builder().idProducto(1).nombre("PRUEBA").estado(true).build();final Inventario inventory=Inventario.builder().stockDisponible(10).stockReservado(0).build();
 @BeforeEach void setup(){when(products.findForUpdate(1)).thenReturn(Optional.of(product));when(inventories.findForUpdate(1)).thenReturn(Optional.of(inventory));when(mapper.toDto(product,inventory)).thenReturn(new ProductoResponseDTO());}
 ProductoDTO dto(){var dto=new ProductoDTO();dto.setIdProducto(999);dto.setCodigoGtin("PRUEBA-CODIGO");dto.setNombre("PRUEBA EDITADO");dto.setPrecio(new BigDecimal("5.00"));dto.setStockMinimo(2);dto.setStockDisponible(10);dto.setEstado(true);return dto;}
 @Test void editsMetadataWithoutStockOrIdentityChanges(){service.actualizar(1,dto(),"","");assertEquals(1,product.getIdProducto());assertEquals(10,inventory.getStockDisponible());assertEquals(0,inventory.getStockReservado());assertEquals("PRUEBA EDITADO",product.getNombre());}
 @Test void updateCannotAdjustStock(){var dto=dto();dto.setStockDisponible(11);assertThrows(BusinessException.class,()->service.actualizar(1,dto,"",""));verify(products,never()).save(any());}
 @Test void reservationBlocksUpdateAndDeactivation(){inventory.setStockReservado(1);assertThrows(BusinessException.class,()->service.actualizar(1,dto(),"",""));assertThrows(BusinessException.class,()->service.desactivar(1,"",""));assertTrue(product.getEstado());}
 @Test void uniqueCodeProtected(){when(products.findByCodigoGtin(any())).thenReturn(Optional.of(Producto.builder().idProducto(2).build()));assertThrows(BusinessException.class,()->service.actualizar(1,dto(),"",""));}
 @Test void invalidPrecisionRejected(){var dto=dto();dto.setPrecio(new BigDecimal("1.001"));assertThrows(BusinessException.class,()->service.actualizar(1,dto,"",""));}
 @Test void deactivationKeepsInventory(){service.desactivar(1,"","");assertFalse(product.getEstado());assertEquals(10,inventory.getStockDisponible());verify(inventories,never()).save(any());verify(products,never()).delete(any(Producto.class));}
 @Test void updateCannotChangeStatus(){var dto=dto();dto.setEstado(false);assertThrows(BusinessException.class,()->service.actualizar(1,dto,"",""));}
 @Test void inactiveProductCannotBeEdited(){product.setEstado(false);assertThrows(BusinessException.class,()->service.actualizar(1,dto(),"",""));}
}
