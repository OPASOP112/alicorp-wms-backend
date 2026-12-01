package com.alicorp.wms.service;

import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.*;
import com.alicorp.wms.exception.BusinessException;
import com.alicorp.wms.security.UserDetailsImpl;
import org.junit.jupiter.api.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DespachoServiceTest {
    final CamionRepository trucks = mock(CamionRepository.class);
    final BultoConsolidadoRepository packages = mock(BultoConsolidadoRepository.class);
    final GuiaRemisionRepository guides = mock(GuiaRemisionRepository.class);
    final AsignacionCamionRepository assignments = mock(AsignacionCamionRepository.class);
    final DetalleAsignacionCamionRepository links = mock(DetalleAsignacionCamionRepository.class);
    final OrdenRepository orders = mock(OrdenRepository.class);
    final DetalleOrdenRepository items = mock(DetalleOrdenRepository.class);
    final UsuarioRepository users = mock(UsuarioRepository.class);
    final InventarioRepository inventory = mock(InventarioRepository.class);
    final GuiaRemisionService guideService = mock(GuiaRemisionService.class);
    final DespachoMapper mapper = mock(DespachoMapper.class);
    final LogAuditoriaService audit = mock(LogAuditoriaService.class);
    final DespachoService service = new DespachoService(trucks, packages, guides, assignments, links,
            orders, items, users, inventory, guideService, mock(CamionMapper.class), mapper,
            mock(OrdenMapper.class), audit, mock(CargaBultoService.class));
    final Usuario driver = Usuario.builder().idUsuario(3).rol("CHOFER_DE_REPARTO").estado(true).build();
    final Camion truck = Camion.builder().idCamion(9).estado("Disponible").conductor(driver)
            .capacidadMaximaKg(new BigDecimal("10")).capacidadMaximaBultos(2).build();
    final Orden order = Orden.builder().idOrden(1).estado("Listo para Despacho").build();
    final AsignacionCamion assignment = AsignacionCamion.builder().camion(truck).conductorAsignado(driver).build();
    final DetalleAsignacionCamion link = DetalleAsignacionCamion.builder().orden(order).asignacionCamion(assignment).build();
    final Inventario stock = Inventario.builder().stockDisponible(8).stockReservado(2).build();

    @BeforeEach void setup() {
        var user = Usuario.builder().idUsuario(7).rol("ADMINISTRADOR").build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(new UserDetailsImpl(user), null, List.of()));
        when(users.findById(7)).thenReturn(Optional.of(user));
        when(trucks.findForUpdate(9)).thenReturn(Optional.of(truck));
        when(orders.findForUpdate(1)).thenReturn(Optional.of(order));
        when(packages.findByOrdenIdOrden(1)).thenReturn(List.of(bulto("2")));
        when(assignments.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toDto(any(AsignacionCamion.class))).thenReturn(new AsignacionCamionResponseDTO());
    }
    @AfterEach void clearSecurity() { SecurityContextHolder.clearContext(); }
    BultoConsolidado bulto(String weight) { return BultoConsolidado.builder().pesoTotal(new BigDecimal(weight)).build(); }
    AsignacionCamionRequestDTO request(Integer... ids) {
        return AsignacionCamionRequestDTO.builder().idCamion(9).ordenesIds(Arrays.asList(ids)).build();
    }
    void dispatchReady() {
        order.setEstado("Camión Asignado");
        when(links.findByOrdenIdOrden(1)).thenReturn(List.of(link));
        when(items.findByOrdenIdOrden(1)).thenReturn(List.of(DetalleOrden.builder()
                .producto(Producto.builder().idProducto(4).build()).cantidadSolicitada(2).build()));
        when(inventory.findForUpdate(4)).thenReturn(Optional.of(stock));
        when(guideService.generarGuiaRemision(order, truck)).thenReturn(GuiaRemision.builder().numeroGrr("PRUEBA").build());
    }
    @Test void exactCapacityAcceptedAndAssigned() {
        truck.setCapacidadMaximaKg(new BigDecimal("2")); truck.setCapacidadMaximaBultos(1);
        service.asignarCamion(request(1), "", "");
        assertEquals("Camión Asignado", order.getEstado()); verify(links).save(any());
    }
    @Test void duplicatedIdsRejectedBeforeWrites() {
        assertThrows(BusinessException.class, () -> service.asignarCamion(request(1,1), "", ""));
        verifyNoInteractions(assignments, inventory, guideService);
    }
    @Test void nullIdRejected() {
        assertThrows(BusinessException.class, () -> service.asignarCamion(request((Integer)null), "", ""));
        verifyNoInteractions(assignments);
    }
    @Test void existingCargoCountsAgainstWeight() {
        var previous = Orden.builder().idOrden(2).estado("Camión Asignado").build();
        when(links.findByAsignacionCamionCamionIdCamion(9)).thenReturn(List.of(
                DetalleAsignacionCamion.builder().orden(previous).asignacionCamion(assignment).build()));
        when(packages.findByOrdenIdOrden(2)).thenReturn(List.of(bulto("9")));
        assertThrows(BusinessException.class, () -> service.asignarCamion(request(1), "", ""));
        verify(assignments, never()).save(any());
    }
    @Test void packageCapacityExceeded() {
        truck.setCapacidadMaximaBultos(1);
        when(packages.findByOrdenIdOrden(1)).thenReturn(List.of(bulto("1"), bulto("1")));
        assertThrows(BusinessException.class, () -> service.asignarCamion(request(1), "", ""));
        verify(assignments, never()).save(any());
    }
    @Test void unknownWeightAndCapacityRejected() {
        when(packages.findByOrdenIdOrden(1)).thenReturn(List.of(new BultoConsolidado()));
        assertThrows(BusinessException.class, () -> service.asignarCamion(request(1), "", ""));
        truck.setCapacidadMaximaKg(null);
        assertThrows(BusinessException.class, () -> service.asignarCamion(request(1), "", ""));
        verify(assignments, never()).save(any());
    }
    @Test void existingAssignmentRejectedEvenWhenOrderStateWrong() {
        when(links.findByOrdenIdOrden(1)).thenReturn(List.of(link));
        assertThrows(BusinessException.class, () -> service.asignarCamion(request(1), "", ""));
        verify(assignments, never()).save(any());
    }
    @Test void absentOrAmbiguousAssignmentNeverSelectsAnotherTruck() {
        assertThrows(BusinessException.class, () -> service.salidaDespacho(1,"",""));
        when(links.findByOrdenIdOrden(1)).thenReturn(List.of(link, link));
        assertThrows(BusinessException.class, () -> service.salidaDespacho(1,"",""));
        verify(trucks, never()).findAll(); verifyNoInteractions(guideService, inventory);
    }
    @Test void inactiveOrWrongRoleDriverRejected() {
        dispatchReady(); driver.setEstado(false);
        assertThrows(BusinessException.class, () -> service.salidaDespacho(1,"",""));
        driver.setEstado(true); driver.setRol("ADMINISTRADOR");
        assertThrows(BusinessException.class, () -> service.salidaDespacho(1,"",""));
        verifyNoInteractions(guideService);
    }
    @Test void insufficientReserveRejectedWithoutGuideOrWrites() {
        dispatchReady(); stock.setStockReservado(1);
        assertThrows(BusinessException.class, () -> service.salidaDespacho(1,"",""));
        assertEquals(1, stock.getStockReservado()); verifyNoInteractions(guideService);
        verify(inventory, never()).save(any()); verify(orders, never()).save(any());
    }
    @Test void missingInventoryRejected() {
        dispatchReady(); when(inventory.findForUpdate(4)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> service.salidaDespacho(1,"",""));
        verifyNoInteractions(guideService);
    }
    @Test void duplicateProductLinesUseTotalQuantity() {
        dispatchReady(); var line=items.findByOrdenIdOrden(1).getFirst();
        when(items.findByOrdenIdOrden(1)).thenReturn(List.of(line,line));
        assertThrows(BusinessException.class, () -> service.salidaDespacho(1,"",""));
        verifyNoInteractions(guideService);
    }
    @Test void dispatchUsesAssignedTruckAndDeductsOnlyOnce() {
        dispatchReady(); service.salidaDespacho(1,"","");
        assertEquals(0,stock.getStockReservado()); assertEquals(8,stock.getStockDisponible());
        assertEquals("Despachado",order.getEstado()); assertEquals("En Ruta",truck.getEstado());
        assertThrows(BusinessException.class, () -> service.salidaDespacho(1,"",""));
        verify(guideService, times(1)).generarGuiaRemision(order,truck); verify(inventory,times(1)).save(stock);
        var locks = inOrder(trucks, orders, inventory);
        locks.verify(trucks).findForUpdate(9); locks.verify(orders).findForUpdate(1); locks.verify(inventory).findForUpdate(4);
    }
    @Test void pdfFailurePreventsReserveAndStateChanges() {
        dispatchReady();
        when(guideService.generarGuiaRemision(order, truck)).thenThrow(new BusinessException("PDF unavailable"));
        assertThrows(BusinessException.class, () -> service.salidaDespacho(1,"",""));
        assertEquals(2, stock.getStockReservado()); assertEquals("Camión Asignado", order.getEstado());
        assertEquals("Disponible", truck.getEstado());
        verify(inventory, never()).save(any()); verify(orders, never()).save(any()); verify(trucks, never()).save(any());
        verifyNoInteractions(audit);
    }
    @Test void existingGuidePreventsDoubleDeductionEvenWithStaleState() {
        dispatchReady(); when(guides.findByOrdenIdOrden(1)).thenReturn(Optional.of(new GuiaRemision()));
        assertThrows(BusinessException.class, () -> service.salidaDespacho(1,"",""));
        assertEquals(2,stock.getStockReservado()); verifyNoInteractions(guideService);
    }
}

