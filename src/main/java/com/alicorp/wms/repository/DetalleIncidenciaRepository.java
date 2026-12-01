package com.alicorp.wms.repository;

import com.alicorp.wms.entity.DetalleIncidencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DetalleIncidenciaRepository extends JpaRepository<DetalleIncidencia, Integer> {
    List<DetalleIncidencia> findByIncidenciaIdIncidencia(Integer idIncidencia);
}
