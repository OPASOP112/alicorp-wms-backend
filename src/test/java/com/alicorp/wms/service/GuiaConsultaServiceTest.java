package com.alicorp.wms.service;
import com.alicorp.wms.dto.GuiaRemisionResponseDTO;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.exception.ResourceNotFoundException;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.DespachoMapper;
import com.alicorp.wms.security.*;
import org.junit.jupiter.api.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GuiaConsultaServiceTest {
    final OrdenRepository orders=mock(OrdenRepository.class);
    final GuiaRemisionRepository guides=mock(GuiaRemisionRepository.class);
    final DetalleAsignacionCamionRepository links=mock(DetalleAsignacionCamionRepository.class);
    final ResourceAccess access=new ResourceAccess(mock(AsignacionPickingRepository.class),links);
    final DespachoMapper mapper=mock(DespachoMapper.class);
    final GuiaPdfStorage storage=mock(GuiaPdfStorage.class);
    final GuiaConsultaService service=new GuiaConsultaService(orders,guides,access,mapper,storage);
    final Orden order=Orden.builder().idOrden(1).build();
    final Usuario driver=Usuario.builder().idUsuario(3).rol("CHOFER_DE_REPARTO").estado(true).build();
    final Camion truck=Camion.builder().idCamion(9).conductor(driver).build();
    final GuiaRemision guide=GuiaRemision.builder().orden(order).camion(truck).numeroGrr("GRR-2026-000001").rutaPdf("internal.pdf").build();
    void login(String role,int id) { SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(new UserDetailsImpl(Usuario.builder().idUsuario(id).rol(role).build()),null,List.of())); }
    @BeforeEach void setup() {
        when(orders.findById(1)).thenReturn(Optional.of(order)); when(guides.findByOrdenIdOrden(1)).thenReturn(Optional.of(guide));
        when(mapper.toDto(guide)).thenReturn(GuiaRemisionResponseDTO.builder().numeroGrr(guide.getNumeroGrr()).rutaPdf("internal.pdf").build());
        when(links.findByOrdenIdOrden(1)).thenReturn(List.of(DetalleAsignacionCamion.builder().orden(order).asignacionCamion(AsignacionCamion.builder().camion(truck).conductorAsignado(driver).build()).build()));
    }
    @AfterEach void cleanup() { SecurityContextHolder.clearContext(); }
    @Test void authorizedOfficeRolesCanReadWithoutLeakingPath() {
        for(String role:List.of("ADMINISTRADOR","ENCARGADO_DE_ALMACEN","OPERARIO_DE_DESPACHO")) {
            login(role,7); assertNull(service.consultar(1).getRutaPdf());
        }
    }
    @Test void ownDriverCanDownload() {
        login("CHOFER_DE_REPARTO",3); byte[] bytes={1,2}; when(storage.read("internal.pdf",guide.getNumeroGrr())).thenReturn(bytes);
        assertArrayEquals(bytes,service.descargar(1).content()); assertEquals("GRR-2026-000001.pdf",service.descargar(1).filename());
    }
    @Test void otherDriverCannotReadOrDownload() {
        login("CHOFER_DE_REPARTO",4);
        assertThrows(AccessDeniedException.class, () -> service.consultar(1));
        assertThrows(AccessDeniedException.class, () -> service.descargar(1));
        verifyNoInteractions(storage,guides);
    }
    @Test void guideMustBelongToSameDriverEvenWhenOrderAllowed() {
        login("CHOFER_DE_REPARTO",3);
        guide.setCamion(Camion.builder().idCamion(10).conductor(Usuario.builder().idUsuario(4).build()).build());
        assertThrows(AccessDeniedException.class, () -> service.descargar(1)); verifyNoInteractions(storage);
    }
    @Test void unrelatedRolesRejectedBeforeReadingResources() {
        for(String role:List.of("REPRESENTANTE_DE_VENTAS","OPERARIO_DE_PICKING","OPERARIO_DE_CONSOLIDACION","")) {
            login(role,3); assertThrows(AccessDeniedException.class, () -> service.descargar(1));
        }
        verifyNoInteractions(orders,guides,storage);
    }
    @Test void missingGuideReturns404ForAuthorizedUser() {
        login("ADMINISTRADOR",7); when(guides.findByOrdenIdOrden(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.consultar(1)); verifyNoInteractions(storage);
    }
 @Test void originalDriverKeepsPdfAfterTruckChangesDriver(){truck.setConductor(Usuario.builder().idUsuario(4).rol("CHOFER_DE_REPARTO").build());login("CHOFER_DE_REPARTO",3);when(storage.read("internal.pdf",guide.getNumeroGrr())).thenReturn(new byte[]{1});assertEquals(1,service.descargar(1).content().length);login("CHOFER_DE_REPARTO",4);assertThrows(AccessDeniedException.class,()->service.descargar(1));}
}
