package com.alicorp.wms.repository;

import com.alicorp.wms.entity.Orden;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrdenRepository extends JpaRepository<Orden, Integer> {
    @Query(value = "SELECT COUNT(*) FROM orden", nativeQuery = true)
    long countForNumberAllocation();

    long countByEstado(String estado);

    @Query("select count(o) from Orden o where o.estado in ('Despachado','En Tránsito')")
    long countInDelivery();

    @Query("select count(distinct d.orden.idOrden) from DetalleAsignacionCamion d where d.asignacionCamion.conductorAsignado.idUsuario = :id and d.orden.estado in ('Despachado','En Tránsito')")
    long countInDeliveryFor(@Param("id") Integer id);

    boolean existsByClienteIdClienteAndEstadoNotIn(Integer idCliente, Collection<String> estados);
    Optional<Orden> findByNumeroOrden(String numeroOrden);
    boolean existsByNumeroOrden(String numeroOrden);
    List<Orden> findByEstado(String estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Orden e where e.idOrden = :id")
    Optional<Orden> findForUpdate(@Param("id") Integer id);
}