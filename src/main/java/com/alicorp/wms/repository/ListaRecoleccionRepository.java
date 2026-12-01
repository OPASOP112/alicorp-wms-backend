package com.alicorp.wms.repository;

import com.alicorp.wms.entity.ListaRecoleccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ListaRecoleccionRepository extends JpaRepository<ListaRecoleccion, Integer> {
    @Query("select t.orden.idOrden from ListaRecoleccion t where t.idLista = :id")
    Optional<Integer> findOrderId(@Param("id") Integer id);

    List<ListaRecoleccion> findByAsignacionIdAsignacion(Integer idAsignacion);
    List<ListaRecoleccion> findByOrdenIdOrden(Integer idOrden);
    List<ListaRecoleccion> findByAsignacionOperarioPickingIdUsuario(Integer idOperario);
    List<ListaRecoleccion> findByEstado(String estado);

    @Query("select count(t) from ListaRecoleccion t where t.estado <> 'Recolectado' and t.asignacion.estado <> 'Reasignado'")
    long countPendingAll();

    @Query(value = "SELECT COUNT(*) FROM lista_recoleccion WHERE id_asignacion = :id AND (estado IS NULL OR estado <> 'Recolectado')", nativeQuery = true)
    long countUnfinishedForAssignment(@Param("id") Integer id);

    @Query("select count(t) from ListaRecoleccion t where t.asignacion.operarioPicking.idUsuario = :id and t.estado <> 'Recolectado' and t.asignacion.estado <> 'Reasignado'")
    long countPendingFor(@Param("id") Integer id);
}
