package com.alicorp.wms.service;
import com.alicorp.wms.entity.*;
import java.time.*;
import java.util.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ProductivityMetricsTest {
 final LocalDate day=LocalDate.of(2026,10,31);
 Usuario user(int id){return Usuario.builder().idUsuario(id).build();}
 AsignacionPicking assignment(int owner,int order,int minutes){return AsignacionPicking.builder().operarioPicking(user(owner)).orden(Orden.builder().idOrden(order).build()).estado("Completado").fechaAsignacion(day.atTime(10,0)).fechaFinalizacion(day.atTime(10,0).plusMinutes(minutes)).build();}
 @Test void countsOrdersNotTasksAndFiltersOwnerPeriodAndStage(){
  var a=assignment(1,1,10);var b=assignment(1,2,20);var other=assignment(2,3,99);var old=assignment(1,4,15);old.setFechaFinalizacion(day.minusDays(1).atTime(10,15));
  var t=ListaRecoleccion.builder().asignacion(a).estado("Recolectado").fechaFin(day.atTime(10,10)).cantidadRecolectada(3).build();
  var t2=ListaRecoleccion.builder().asignacion(other).estado("Recolectado").fechaFin(day.atTime(10,10)).cantidadRecolectada(100).build();
  var i=Incidencia.builder().usuarioReporta(user(1)).etapa("Picking").fechaRegistro(day.atStartOfDay()).build();
  var wrong=Incidencia.builder().usuarioReporta(user(1)).etapa("Entrega").fechaRegistro(day.atTime(12,0)).build();
  var result=ProductivityMetrics.calculate(1,day,day,List.of(a,b,other,old),List.of(t,t2),List.of(i,wrong));
  assertEquals(2,result.orders());assertEquals(3,result.units());assertEquals(1,result.incidents());assertEquals(new BigDecimal("15.00"),result.averageMinutes());
 }
 @Test void noDataHasNoInventedAverage(){var r=ProductivityMetrics.calculate(1,day,day,List.of(),List.of(),List.of());assertEquals(0,r.orders());assertNull(r.averageMinutes());}
 @Test void ignoresInvalidDurationsButCountsCompletedOrder(){var a=assignment(1,1,10);a.setFechaAsignacion(null);var r=ProductivityMetrics.calculate(1,day,day,List.of(a),List.of(),List.of());assertEquals(1,r.orders());assertNull(r.averageMinutes());}
 @Test void deduplicatesOrdersAndIncludesFinalDay(){var a=assignment(1,1,5);var b=assignment(1,1,10);var r=ProductivityMetrics.calculate(1,day,day,List.of(a,b),List.of(),List.of());assertEquals(1,r.orders());assertEquals(new BigDecimal("10.00"),r.averageMinutes());}
 @Test void excludesNegativeDuration(){var a=assignment(1,1,-1);var r=ProductivityMetrics.calculate(1,day,day,List.of(a),List.of(),List.of());assertNull(r.averageMinutes());}
}
