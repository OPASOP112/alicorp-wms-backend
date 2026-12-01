package com.alicorp.wms.repository;

import com.alicorp.wms.entity.SesionRevocada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public interface SesionRevocadaRepository extends JpaRepository<SesionRevocada, String> {
    @Transactional
    default void revoke(String hash, long expiry) {
        if (!existsById(hash)) {
            save(new SesionRevocada(hash, expiry));
        }
    }

    long deleteByExpiraEnLessThan(long now);
}