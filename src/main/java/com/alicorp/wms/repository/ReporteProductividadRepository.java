package com.alicorp.wms.repository;

import com.alicorp.wms.entity.ReporteProductividad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReporteProductividadRepository extends JpaRepository<ReporteProductividad, Integer> {
    List<ReporteProductividad> findByIdOperario(Integer idOperario);
    List<ReporteProductividad> findAllByOrderByFechaGeneracionDesc();
}
