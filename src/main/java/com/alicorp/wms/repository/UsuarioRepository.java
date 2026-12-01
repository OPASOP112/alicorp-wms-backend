package com.alicorp.wms.repository;

import com.alicorp.wms.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer>, JpaSpecificationExecutor<Usuario> {
    @Query(value = "SELECT COUNT(*) FROM usuario WHERE estado = true AND UPPER(REPLACE(rol, ' ', '_')) = 'ADMINISTRADOR'", nativeQuery = true)
    long countActiveAdministratorsForUpdate();

    Optional<Usuario> findByUsername(String username);
    Optional<Usuario> findByEmail(String email);
    Optional<Usuario> findByDni(String dni);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByDni(String dni);
}