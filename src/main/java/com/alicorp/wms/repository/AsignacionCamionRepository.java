package com.alicorp.wms.repository;

import com.alicorp.wms.entity.AsignacionCamion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AsignacionCamionRepository extends JpaRepository<AsignacionCamion, Integer> {
    List<AsignacionCamion> findByCamionIdCamion(Integer idCamion);
    List<AsignacionCamion> findByEstado(String estado);
}
