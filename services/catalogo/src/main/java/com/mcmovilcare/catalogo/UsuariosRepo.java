package com.mcmovilcare.catalogo;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface UsuariosRepo
        extends JpaRepository<UsuarioEntidad, String> {

    Optional<UsuarioEntidad> findByCorreoIgnoreCase(
            String correo);

    boolean existsByCorreoIgnoreCase(String correo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UsuarioEntidad u where u.usuario = :usuario")
    Optional<UsuarioEntidad> buscarParaRecuperacion(
            @Param("usuario") String usuario);
}