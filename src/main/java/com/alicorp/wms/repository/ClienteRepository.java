package com.alicorp.wms.repository;

import com.alicorp.wms.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Integer>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Cliente> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select c from Cliente c where c.idCliente = :id")
    Optional<Cliente> findForUpdate(@org.springframework.data.repository.query.Param("id") Integer id);
    Optional<Cliente> findByRuc(String ruc);
    Optional<Cliente> findByDni(String dni);
    List<Cliente> findByNombreContainingIgnoreCaseOrRazonSocialContainingIgnoreCase(String nombre, String razonSocial);
    boolean existsByRuc(String ruc);
    boolean existsByDni(String dni);
}
