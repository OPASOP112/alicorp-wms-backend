package com.alicorp.wms.service;
import com.alicorp.wms.controller.DespachoController;
import com.alicorp.wms.dto.GuiaRemisionResponseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class GuiaControllerTest {
    @Test void downloadHasSafeHeadersAndExactBytes() {
        var service=mock(GuiaConsultaService.class); var controller=new DespachoController(mock(CargaBultoService.class),mock(DespachoService.class),service);
        byte[] bytes="%PDF-1.4 test".getBytes(); when(service.descargar(1)).thenReturn(new GuiaConsultaService.Pdf("GRR-2026-000001.pdf",bytes));
        var response=controller.descargarGuia(1);
        assertEquals(MediaType.APPLICATION_PDF,response.getHeaders().getContentType());
        assertEquals("no-store",response.getHeaders().getCacheControl());
        assertEquals("attachment",response.getHeaders().getContentDisposition().getType());
        assertEquals("GRR-2026-000001.pdf",response.getHeaders().getContentDisposition().getFilename());
        assertArrayEquals(bytes,response.getBody()); assertEquals(bytes.length,response.getHeaders().getContentLength());
    }
    @Test void metadataIsNotCached() {
        var service=mock(GuiaConsultaService.class); var controller=new DespachoController(mock(CargaBultoService.class),mock(DespachoService.class),service);
        when(service.consultar(1)).thenReturn(new GuiaRemisionResponseDTO());
        assertEquals("no-store",controller.consultarGuia(1).getHeaders().getCacheControl());
    }
}
