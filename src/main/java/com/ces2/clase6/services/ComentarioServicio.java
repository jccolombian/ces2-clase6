package com.ces2.clase6.services;

import com.ces2.clase6.models.Comentario;
import com.ces2.clase6.models.Perfil;
import com.ces2.clase6.repositories.ComentarioRepositorio;
import com.ces2.clase6.repositories.UsuarioRepositorio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public class ComentarioServicio implements DAO<Comentario> {

    private ComentarioRepositorio comentarioRepositorio;

    public ComentarioServicio(ComentarioRepositorio comentarioRepositorio) {
        this.comentarioRepositorio = comentarioRepositorio;
    }

    @Override
    public List<Comentario> list() {
        return comentarioRepositorio.findAll();
    }

    @Override
    public Integer crear(Comentario comentario) {
        Comentario comentarioCreado = comentarioRepositorio.save(comentario);
        return comentarioCreado.getId();
    }

    @Override
    public Optional<Comentario> buscar(Integer id) {
        return comentarioRepositorio.findById(id);
    }

    @Override
    public String actualizar(Comentario comentario, Integer id) {

        String resultado = "";

        Optional<Comentario> optionalComentario = comentarioRepositorio.findById(id);

        if (optionalComentario.isPresent()) {
            Comentario existingComentario = optionalComentario.get();
            existingComentario.setTitulo(comentario.getTitulo());
            existingComentario.setContenido(comentario.getContenido());
            existingComentario.setFecha(comentario.getFecha());
            Comentario comentarioCreado = comentarioRepositorio.save(existingComentario);
            resultado = "Se actualizó el comentario con id: "+comentarioCreado.getId();
        } else {
            resultado = "No se encontro el comentario con id: "+id;
        }
        return resultado;
    }

    @Override
    public String eliminar(Integer id) {
        String resultado = "";

        Optional<Comentario> optionalComentario = comentarioRepositorio.buscarPorUsuario(id);

        if (optionalComentario.isPresent()) {
            Comentario comentario = optionalComentario.get();
            int idComentario = comentario.getId();
            comentarioRepositorio.deleteComentarioByIdAndUsuarioId(idComentario,id);
            resultado = "Se eliminó el comentario del Usuario con ID " + id;
        } else {
            resultado = "No se puedo eliminar el comentario del Usuario con ID " + id;
        }
        return resultado;
    }

    @Override
    public Integer getTotalElements() {
        return Math.toIntExact(comentarioRepositorio.count());
    }

    @Override
    public List<Comentario> myPagination(int pageNumber, int pageSize) {
        return List.of();
    }

    public Page<Comentario> paginateByUsuarioId(Integer usuarioId, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize);
        return comentarioRepositorio.findByUsuarioId(usuarioId,pageable);
    }

    public Optional<Comentario> buscarPorUsuarioId(Integer usuarioId){
        return comentarioRepositorio.buscarPorUsuario(usuarioId);
    }

    public Integer getTotalComentariosByUsuarioId(Integer usuarioId) {
        return comentarioRepositorio.getTotalComentariosByUsuarioId(usuarioId);
    }

    public Optional<Comentario> findComentarioByIdAndUsuarioId(Integer id, Integer usuarioId) {
        return comentarioRepositorio.findComentarioByIdAndUsuarioId(id, usuarioId);
    }
}
