package com.alicorp.wms.repository;

import com.alicorp.wms.entity.DetalleOrden;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface DetalleOrdenRepository extends JpaRepository<DetalleOrden, Integer> {
    List<DetalleOrden> findByOrdenIdOrden(Integer idOrden);

    /**
     * Líneas de pedido usadas como demanda histórica para el pronóstico.
     * Excluye borradores y trae orden y producto para agregar sin cargas perezosas.
     */
    @Query("select d from DetalleOrden d join fetch d.orden o join fetch d.producto p "
            + "where upper(o.estado) <> 'BORRADOR' and o.fechaOrden >= :desde and o.fechaOrden < :hasta")
    List<DetalleOrden> findDemandaPorRango(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}
