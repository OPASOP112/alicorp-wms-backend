package com.alicorp.wms.repository;

import com.alicorp.wms.entity.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface InventarioRepository extends JpaRepository<Inventario, Integer> {
    Optional<Inventario> findByProductoIdProducto(Integer idProducto);
    java.util.List<Inventario> findByProductoIdProductoIn(java.util.Collection<Integer> ids);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Inventario e where e.producto.idProducto = :id")
    Optional<Inventario> findForUpdate(@Param("id") Integer id);
}
