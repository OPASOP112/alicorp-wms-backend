package com.alicorp.wms.repository;

import com.alicorp.wms.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Integer>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Producto> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select p from Producto p where p.idProducto = :id")
    Optional<Producto> findForUpdate(@org.springframework.data.repository.query.Param("id") Integer id);
    Optional<Producto> findByCodigoGtin(String codigoGtin);
    boolean existsByCodigoGtin(String codigoGtin);
}
