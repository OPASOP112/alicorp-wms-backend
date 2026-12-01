package com.alicorp.wms.service;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.exception.BusinessException;
import com.alicorp.wms.repository.GuiaRemisionRepository;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GuiaRemisionServiceTest {
    final GuiaRemisionRepository repo=mock(GuiaRemisionRepository.class);
    final GuiaPdfStorage storage=mock(GuiaPdfStorage.class);
    final GuiaRemisionService service=new GuiaRemisionService(repo,storage);
    final Orden order=Orden.builder().idOrden(1).numeroOrden("PRUEBA").build();
    final Camion truck=Camion.builder().placa("P95-001").conductor(Usuario.builder().nombre("PRUEBA").apellido("PRUEBA").dni("00000000").build()).build();
    @Test void persistenceIsNotAttemptedWhenPdfFails() {
        when(storage.save(anyString(),any())).thenThrow(new BusinessException("storage failure"));
        assertThrows(BusinessException.class, () -> service.generarGuiaRemision(order,truck)); verify(repo,never()).save(any());
    }
    @Test void generatedPdfIsAcademicAndUsesRealGuideData() throws Exception {
        when(storage.save(anyString(),any())).thenReturn("stored.pdf"); when(repo.save(any())).thenAnswer(i->i.getArgument(0));
        var result=service.generarGuiaRemision(order,truck);
        var pdf=ArgumentCaptor.forClass(byte[].class); verify(storage).save(eq(result.getNumeroGrr()),pdf.capture());
        PdfReader reader=new PdfReader(pdf.getValue());
        try {
            String content=new PdfTextExtractor(reader).getTextFromPage(1);
            assertTrue(content.contains("SIN VALIDEZ TRIBUTARIA")); assertTrue(content.contains("PRUEBA"));
            assertTrue(content.contains("P95-001")); assertFalse(content.contains("ESTADO SUNAT"));
            assertTrue(result.getNumeroGrr().startsWith("GRR-"+java.time.LocalDate.now().getYear()+"-"));
        } finally { reader.close(); }
    }
}
