package com.alicorp.wms.repository;

import com.alicorp.wms.entity.Incidencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidenciaRepository extends JpaRepository<Incidencia, Integer> {
    @org.springframework.data.jpa.repository.Query("select i.orden.idOrden from Incidencia i where i.idIncidencia = :id")
    java.util.Optional<Integer> findOrderId(@org.springframework.data.repository.query.Param("id") Integer id);
    List<Incidencia> findByOrdenIdOrden(Integer idOrden);
    List<Incidencia> findByEstado(String estado);
}
