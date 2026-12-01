package com.alicorp.wms.repository;

import com.alicorp.wms.entity.Entrega;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EntregaRepository extends JpaRepository<Entrega, Integer> {
    Optional<Entrega> findByOrdenIdOrden(Integer idOrden);
    List<Entrega> findByRepartidorIdUsuario(Integer idRepartidor);
    List<Entrega> findByEstado(String estado);
}
