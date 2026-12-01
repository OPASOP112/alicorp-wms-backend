package com.alicorp.wms.repository;

import com.alicorp.wms.entity.Camion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface CamionRepository extends JpaRepository<Camion, Integer>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Camion> {
    List<Camion> findByConductorIdUsuario(Integer idUsuario);
    Optional<Camion> findByPlaca(String placa);
    List<Camion> findByEstado(String estado);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Camion e where e.idCamion = :id")
    Optional<Camion> findForUpdate(@Param("id") Integer id);
}
