package com.alicorp.wms.service;
import com.alicorp.wms.entity.*;
import java.math.*;
import java.time.*;
import java.util.*;
public final class ProductivityMetrics {
 private ProductivityMetrics() {}
 public record Result(int orders,int units,int incidents,BigDecimal averageMinutes) {}
 private static boolean within(LocalDateTime date,LocalDate from,LocalDate to){return date!=null&&!date.toLocalDate().isBefore(from)&&!date.toLocalDate().isAfter(to);}
 private static boolean owns(Usuario user,Integer id){return user!=null&&Objects.equals(user.getIdUsuario(),id);}
 public static Result calculate(Integer operator,LocalDate from,LocalDate to,List<AsignacionPicking> assignments,List<ListaRecoleccion> tasks,List<Incidencia> incidents){
  Map<Integer,AsignacionPicking> completed=new HashMap<>();
  for(var a:assignments) if(owns(a.getOperarioPicking(),operator)&&"Completado".equalsIgnoreCase(a.getEstado())&&within(a.getFechaFinalizacion(),from,to)&&a.getOrden()!=null&&a.getOrden().getIdOrden()!=null) completed.merge(a.getOrden().getIdOrden(),a,(old,next)->old.getFechaFinalizacion().isAfter(next.getFechaFinalizacion())?old:next);
  int units=tasks.stream().filter(t->t.getAsignacion()!=null&&owns(t.getAsignacion().getOperarioPicking(),operator)&&"Recolectado".equalsIgnoreCase(t.getEstado())&&within(t.getFechaFin(),from,to)).mapToInt(t->t.getCantidadRecolectada()==null?0:Math.max(0,t.getCantidadRecolectada())).sum();
  int count=(int)incidents.stream().filter(i->owns(i.getUsuarioReporta(),operator)&&"Picking".equalsIgnoreCase(i.getEtapa())&&within(i.getFechaRegistro(),from,to)).count();
  var durations=completed.values().stream().filter(a->a.getFechaAsignacion()!=null&&!a.getFechaFinalizacion().isBefore(a.getFechaAsignacion())).map(a->BigDecimal.valueOf(Duration.between(a.getFechaAsignacion(),a.getFechaFinalizacion()).toMillis()).divide(BigDecimal.valueOf(60000),8,RoundingMode.HALF_UP)).toList();
  BigDecimal average=durations.isEmpty()?null:durations.stream().reduce(BigDecimal.ZERO,BigDecimal::add).divide(BigDecimal.valueOf(durations.size()),2,RoundingMode.HALF_UP);
  return new Result(completed.size(),units,count,average);
 }
}
