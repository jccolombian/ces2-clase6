package com.ces2.clase6.repositories;

import com.ces2.clase6.models.Perfil;
import com.ces2.clase6.models.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface PerfilRepositorio extends JpaRepository<Perfil, Integer> {

    @Query("SELECT p FROM Perfil p WHERE p.usuario.id = :usuarioId")
    Optional<Perfil> buscarPorUsuario(@Param("usuarioId") Integer usuarioId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Perfil p WHERE p.id = :perfilId AND p.usuario.id = :usuarioId")
    void deletePerfilByIdAndUsuarioId(@Param("perfilId") Integer perfilId, @Param("usuarioId") Integer usuarioId);

}
