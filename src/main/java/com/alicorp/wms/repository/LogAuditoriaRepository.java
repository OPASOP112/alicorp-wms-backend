package com.alicorp.wms.repository;

import com.alicorp.wms.entity.LogAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LogAuditoriaRepository extends JpaRepository<LogAuditoria, Integer> {
    List<LogAuditoria> findAllByOrderByFechaHoraDesc();
    List<LogAuditoria> findByEntidadAfectadaAndIdEntidadOrderByFechaHoraDesc(String entidadAfectada, Integer idEntidad);
}
