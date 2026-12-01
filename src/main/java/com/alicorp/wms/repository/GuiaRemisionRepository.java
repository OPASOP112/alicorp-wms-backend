package com.alicorp.wms.repository;

import com.alicorp.wms.entity.GuiaRemision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface GuiaRemisionRepository extends JpaRepository<GuiaRemision, Integer> {
    @Query(value = "SELECT COUNT(*) FROM guia_remision", nativeQuery = true)
    long countForNumberAllocation();

    Optional<GuiaRemision> findByNumeroGrr(String numeroGrr);
    boolean existsByNumeroGrr(String numeroGrr);
    Optional<GuiaRemision> findByOrdenIdOrden(Integer idOrden);
}
