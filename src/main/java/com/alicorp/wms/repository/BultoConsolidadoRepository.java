package com.alicorp.wms.repository;

import com.alicorp.wms.entity.BultoConsolidado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BultoConsolidadoRepository extends JpaRepository<BultoConsolidado, Integer> {
    Optional<BultoConsolidado> findByCodigoBulto(String codigoBulto);
    boolean existsByCodigoBulto(String codigoBulto);
    List<BultoConsolidado> findByOrdenIdOrden(Integer idOrden);
}
