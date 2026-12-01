package com.alicorp.wms.security;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import org.junit.jupiter.api.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class ResourceAccessTest {
 private final AsignacionPickingRepository picking=mock(AsignacionPickingRepository.class);
 private final DetalleAsignacionCamionRepository trucks=mock(DetalleAsignacionCamionRepository.class);
 private final ResourceAccess access=new ResourceAccess(picking,trucks);
 private Usuario user(int id,String role){ Usuario u=new Usuario();u.setIdUsuario(id);u.setRol(role);return u; }
 private void login(int id,String role){var details=new UserDetailsImpl(user(id,role));SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(details,null,details.getAuthorities()));}
 @AfterEach void clear(){SecurityContextHolder.clearContext();}
 @Test void sellerOnlyReadsOwnOrders(){login(7,"REPRESENTANTE_DE_VENTAS");Orden o=new Orden();o.setUsuarioVentas(user(7,""));assertTrue(access.canReadOrder(o));o.setUsuarioVentas(user(8,""));assertThrows(AccessDeniedException.class,()->access.requireOrder(o));}
 @Test void operatorOnlyMutatesOwnTasks(){login(7,"OPERARIO_DE_PICKING");var a=new AsignacionPicking();a.setOperarioPicking(user(8,""));var t=new ListaRecoleccion();t.setAsignacion(a);assertThrows(AccessDeniedException.class,()->access.requireTask(t));a.setOperarioPicking(user(7,""));assertDoesNotThrow(()->access.requireTask(t));}
 @Test void driverCannotReadUnassignedOrder(){login(7,"CHOFER_DE_REPARTO");Orden o=new Orden();o.setIdOrden(3);when(trucks.findByOrdenIdOrden(3)).thenReturn(List.of());assertFalse(access.canReadOrder(o));}
 @Test void warehouseReadsOrders(){login(7,"ENCARGADO_DE_ALMACEN");assertTrue(access.canReadOrder(new Orden()));}
 @Test void unauthenticatedDenied(){assertThrows(AccessDeniedException.class,access::currentId);}
 @Test void truckDriverChangeDoesNotTransferHistoricalOrderOwnership(){var original=user(7,"CHOFER_DE_REPARTO");var next=user(8,"CHOFER_DE_REPARTO");var order=Orden.builder().idOrden(3).build();var truck=Camion.builder().idCamion(9).conductor(next).build();var assignment=AsignacionCamion.builder().camion(truck).conductorAsignado(original).build();when(trucks.findByOrdenIdOrden(3)).thenReturn(List.of(DetalleAsignacionCamion.builder().asignacionCamion(assignment).build()));login(7,"CHOFER_DE_REPARTO");assertTrue(access.canReadOrder(order));login(8,"CHOFER_DE_REPARTO");assertFalse(access.canReadOrder(order));}
}
