package com.alicorp.wms.repository;

import com.alicorp.wms.entity.AsignacionPicking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AsignacionPickingRepository extends JpaRepository<AsignacionPicking, Integer> {
    List<AsignacionPicking> findByOperarioPickingIdUsuario(Integer idUsuario);
    Optional<AsignacionPicking> findByOrdenIdOrden(Integer idOrden);
    List<AsignacionPicking> findByEstado(String estado);
}
