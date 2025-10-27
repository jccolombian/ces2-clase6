package com.ces2.clase6.repositories;

import com.ces2.clase6.models.Comentario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface ComentarioRepositorio extends JpaRepository<Comentario, Integer> {

    @Query("SELECT c FROM Comentario c WHERE c.usuario.id = :usuarioId")
    Optional<Comentario> buscarPorUsuario(@Param("usuarioId") Integer usuarioId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Comentario c WHERE c.id = :comentarioId AND c.usuario.id = :usuarioId")
    void deleteComentarioByIdAndUsuarioId(@Param("comentarioId") Integer comentarioId, @Param("usuarioId") Integer usuarioId);

    @Query("SELECT COUNT(c) FROM Comentario c WHERE c.usuario.id = :usuarioId")
    Integer getTotalComentariosByUsuarioId(@Param("usuarioId") Integer usuarioId);

    Page<Comentario> findByUsuarioId(Integer usuarioId, Pageable pageable);

    @Query("SELECT c FROM Comentario c WHERE c.id = :id AND c.usuario.id = :usuarioId")
    Optional<Comentario> findComentarioByIdAndUsuarioId(@Param("id") Integer id, @Param("usuarioId") Integer usuarioId);

}
