package com.alicorp.wms.service;

import com.alicorp.wms.dto.*;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.OrdenMapper;
import com.alicorp.wms.security.ResourceAccess;
import com.alicorp.wms.exception.*;
import org.junit.jupiter.api.*;
import org.springframework.security.access.AccessDeniedException;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrdenBorradorServiceTest {
    final OrdenRepository orders = mock(OrdenRepository.class);
    final ResourceAccess access = mock(ResourceAccess.class);
    final DetalleOrdenRepository details = mock(DetalleOrdenRepository.class);
    final ClienteRepository customers = mock(ClienteRepository.class);
    final ProductoRepository products = mock(ProductoRepository.class);
    final InventarioRepository stocks = mock(InventarioRepository.class);
    final OrdenMapper mapper = mock(OrdenMapper.class);
    final LogAuditoriaService audit = mock(LogAuditoriaService.class);
    final OrdenService service = new OrdenService(orders, access, details, customers,
            mock(UsuarioRepository.class), products, stocks, mapper, audit);
    final Usuario owner = Usuario.builder().idUsuario(7).build();
    final Orden order = Orden.builder().idOrden(2).numeroOrden("PRUEBA-BORRADOR")
            .usuarioVentas(owner).estado("Borrador").build();
    final Producto product = Producto.builder().idProducto(3).nombre("PRUEBA").estado(true).precio(new BigDecimal("5.00")).build();
    final Inventario stock = Inventario.builder().producto(product).stockDisponible(10).stockReservado(2).build();
    @BeforeEach void setup() {
        when(access.currentId()).thenReturn(7);
        when(orders.findForUpdate(2)).thenReturn(Optional.of(order));
        when(customers.findForUpdate(1)).thenReturn(Optional.of(Cliente.builder().idCliente(1).estado(true).build()));
        when(products.findForUpdate(3)).thenReturn(Optional.of(product));
        when(stocks.findForUpdate(3)).thenReturn(Optional.of(stock));
        when(details.saveAll(any())).thenAnswer(i -> i.getArgument(0));
    }
    OrdenRequestDTO request() {
        var r = new OrdenRequestDTO(); r.setIdCliente(1); r.setIdUsuarioVentas(999);
        var d = new DetalleOrdenRequestDTO(); d.setIdProducto(3); d.setCantidad(2);
        r.setDetalles(List.of(d)); r.setObservaciones("PRUEBA editada"); return r;
    }
    @Test void editPreservesIdentityNumberAndStock() {
        service.guardarBorrador(2, request(), false, "", "");
        assertEquals("Borrador", order.getEstado()); assertSame(owner, order.getUsuarioVentas());
        assertEquals("PRUEBA-BORRADOR", order.getNumeroOrden());
        assertEquals(new BigDecimal("10.00"), order.getMontoTotal()); assertNull(order.getFechaConfirmacion());
        verifyNoInteractions(stocks); verify(details).deleteAll(any()); verify(details).saveAll(any());
        verify(audit).registrar(eq(7), eq("EDITAR_BORRADOR"), eq("orden"), eq(2), eq("Borrador"), eq("Borrador"), any(), any(), any());
    }
    @Test void confirmationReservesExactlyOnce() {
        service.guardarBorrador(2, request(), true, "", "");
        assertEquals("Confirmado", order.getEstado()); assertNotNull(order.getFechaConfirmacion());
        assertEquals(8, stock.getStockDisponible()); assertEquals(4, stock.getStockReservado());
        assertThrows(BusinessException.class, () -> service.guardarBorrador(2, request(), true, "", ""));
        verify(stocks, times(1)).save(stock); verify(details, times(1)).saveAll(any());
    }
    @Test void nonOwnerCannotEditOrConfirmEvenWithForgedSeller() {
        when(access.currentId()).thenReturn(8);
        for (boolean confirm : List.of(false, true)) assertThrows(AccessDeniedException.class,
                () -> service.guardarBorrador(2, request(), confirm, "", ""));
        verifyNoInteractions(stocks, details, audit);
    }
    @Test void nonDraftCannotBeEdited() {
        order.setEstado("En Picking");
        assertThrows(BusinessException.class, () -> service.guardarBorrador(2, request(), false, "", ""));
        verifyNoInteractions(stocks, details, audit);
    }
    @Test void insufficientStockDoesNotReplaceDraft() {
        stock.setStockDisponible(1);
        assertThrows(InsufficientStockException.class, () -> service.guardarBorrador(2, request(), true, "", ""));
        assertEquals("Borrador", order.getEstado()); assertEquals(2, stock.getStockReservado());
        verify(details, never()).deleteAll(any()); verify(stocks, never()).save(any()); verifyNoInteractions(audit);
    }
    @Test void draftMaySaveWithoutAvailableStock() {
        stock.setStockDisponible(0); service.guardarBorrador(2, request(), false, "", "");
        verifyNoInteractions(stocks); assertEquals("Borrador", order.getEstado());
    }
    @Test void duplicateProductRejected() {
        var r = request(); r.setDetalles(List.of(r.getDetalles().get(0), r.getDetalles().get(0)));
        assertThrows(BusinessException.class, () -> service.guardarBorrador(2, r, true, "", ""));
        verifyNoInteractions(stocks, details);
    }
    @Test void inactiveProductRejected() {
        product.setEstado(false);
        assertThrows(BusinessException.class, () -> service.guardarBorrador(2, request(), false, "", ""));
        verifyNoInteractions(stocks, details);
    }
    @Test void inactiveCustomerRejected() {
        when(customers.findForUpdate(1)).thenReturn(Optional.of(Cliente.builder().estado(false).build()));
        assertThrows(BusinessException.class, () -> service.guardarBorrador(2, request(), true, "", ""));
        verifyNoInteractions(stocks, details);
    }
    @Test void invalidQuantityAndTextRejected() {
        var r = request(); r.getDetalles().get(0).setCantidad(0);
        assertThrows(BusinessException.class, () -> service.guardarBorrador(2, r, true, "", ""));
        r.getDetalles().get(0).setCantidad(2); r.setObservaciones("x".repeat(256));
        assertThrows(BusinessException.class, () -> service.guardarBorrador(2, r, false, "", ""));
        verifyNoInteractions(stocks, details);
    }
    @Test void allLinesValidatedBeforeReservingAnyStock() {
        var r = request(); var second = new DetalleOrdenRequestDTO(); second.setIdProducto(4); second.setCantidad(2);
        r.setDetalles(List.of(second, r.getDetalles().get(0)));
        when(products.findForUpdate(4)).thenReturn(Optional.of(Producto.builder().idProducto(4).nombre("PRUEBA 2").estado(true).precio(BigDecimal.ONE).build()));
        when(stocks.findForUpdate(4)).thenReturn(Optional.of(Inventario.builder().stockDisponible(0).stockReservado(0).build()));
        assertThrows(InsufficientStockException.class, () -> service.guardarBorrador(2, r, true, "", ""));
        var sequence = inOrder(stocks); sequence.verify(stocks).findForUpdate(3); sequence.verify(stocks).findForUpdate(4);
        assertEquals(10, stock.getStockDisponible()); verify(stocks, never()).save(any()); verifyNoInteractions(details);
    }
    @Test void missingDraftReturnsNotFound() {
        when(orders.findForUpdate(2)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.guardarBorrador(2, request(), false, "", ""));
    }
}
