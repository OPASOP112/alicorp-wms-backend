package com.alicorp.wms.service;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.ReporteProductividadMapper;
import com.alicorp.wms.entity.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class ReporteProductividadServiceTest {
 final ReporteProductividadRepository reports=mock(ReporteProductividadRepository.class);
 final UsuarioRepository users=mock(UsuarioRepository.class);
 final ReporteProductividadMapper mapper=mock(ReporteProductividadMapper.class);
 final ReporteProductividadService service=new ReporteProductividadService(reports,mock(ListaRecoleccionRepository.class),mock(IncidenciaRepository.class),mock(AsignacionPickingRepository.class),users,mapper);
 final LocalDate start=LocalDate.of(2026,10,1),end=LocalDate.of(2026,10,31);
 @Test void invertedDatesRejectedWithoutReadingOrWriting(){assertThrows(com.alicorp.wms.exception.BusinessException.class,()->service.generarOConsultarReporte(null,end,start));verifyNoInteractions(reports);}
 @Test void historyIsFilteredAndNotRegenerated(){var included=ReporteProductividad.builder().fechaInicio(start).fechaFin(end).build();var excluded=ReporteProductividad.builder().fechaInicio(start.minusDays(1)).fechaFin(end).build();when(reports.findAllByOrderByFechaGeneracionDesc()).thenReturn(List.of(included,excluded));when(mapper.toDtoList(List.of(included))).thenReturn(List.of());assertTrue(service.generarOConsultarReporte(null,start,end).isEmpty());verify(mapper).toDtoList(List.of(included));verify(reports,never()).save(any());}
 @Test void emptyHistoryDoesNotInventOperator(){when(reports.findAllByOrderByFechaGeneracionDesc()).thenReturn(List.of());when(mapper.toDtoList(List.of())).thenReturn(List.of());assertTrue(service.generarOConsultarReporte(null,start,end).isEmpty());verifyNoInteractions(users);verify(reports,never()).save(any());}
 @Test void nonPickingOperatorRejected(){when(users.findById(1)).thenReturn(Optional.of(Usuario.builder().rol("ADMINISTRADOR").build()));assertThrows(com.alicorp.wms.exception.BusinessException.class,()->service.generarOConsultarReporte(1,start,end));verify(reports,never()).save(any());}
}
