package com.alicorp.wms.repository;

import com.alicorp.wms.entity.RutaEntrega;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RutaEntregaRepository extends JpaRepository<RutaEntrega, Integer> {
    List<RutaEntrega> findByRepartidorIdUsuario(Integer idRepartidor);
    List<RutaEntrega> findByCamionIdCamion(Integer idCamion);
    List<RutaEntrega> findByEstado(String estado);
}
