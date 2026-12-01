package com.alicorp.wms.repository;

import com.alicorp.wms.entity.DetalleAsignacionCamion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DetalleAsignacionCamionRepository extends JpaRepository<DetalleAsignacionCamion, Integer> {
    List<DetalleAsignacionCamion> findByAsignacionCamionIdAsignacionCamion(Integer idAsignacionCamion);
    List<DetalleAsignacionCamion> findByOrdenIdOrden(Integer idOrden);
    List<DetalleAsignacionCamion> findByAsignacionCamionCamionIdCamion(Integer idCamion);
}
