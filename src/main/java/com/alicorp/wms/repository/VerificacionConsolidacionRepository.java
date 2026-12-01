package com.alicorp.wms.repository;
import com.alicorp.wms.entity.VerificacionConsolidacion;
public interface VerificacionConsolidacionRepository extends org.springframework.data.jpa.repository.JpaRepository<VerificacionConsolidacion,Integer> {
java.util.Optional<VerificacionConsolidacion> findByIdOrdenAndIdProducto(Integer idOrden,Integer idProducto);
java.util.List<VerificacionConsolidacion> findByIdOrden(Integer idOrden);
}
