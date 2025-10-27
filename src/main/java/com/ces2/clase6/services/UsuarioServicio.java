package com.ces2.clase6.services;

import com.ces2.clase6.models.Usuario;
import com.ces2.clase6.repositories.UsuarioRepositorio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioServicio implements DAO<Usuario>{

    private UsuarioRepositorio usuarioRepositorio;

    public UsuarioServicio(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }


    @Override
    public List<Usuario> list() {
        return usuarioRepositorio.findAll();
    }

    @Override
    public Integer crear(Usuario usuario) {
        Usuario usuarioCreado = usuarioRepositorio.save(usuario);
        return usuarioCreado.getId();
    }

    @Override
    public Optional<Usuario> buscar(Integer id) {
        return usuarioRepositorio.findById(id);
    }

    @Override
    public String actualizar(Usuario usuario, Integer id) {

        String resultado = "";

        Optional<Usuario> optionalUsuario = usuarioRepositorio.findById(id);

        if (optionalUsuario.isPresent()) {
            Usuario existingUsuario = optionalUsuario.get();
            existingUsuario.setCiudad(usuario.getCiudad());
            existingUsuario.setEmail(usuario.getEmail());
            existingUsuario.setGenero(usuario.getGenero());
            existingUsuario.setNombre(usuario.getNombre());
            Usuario usuarioCreado = usuarioRepositorio.save(existingUsuario);
            resultado = "Se actualizó el usuario con id: "+usuarioCreado.getId();
        } else {
            resultado = "No se encontro el usuario con id: "+id;
        }

        return resultado;
    }

    @Override
    public String eliminar(Integer id) {

        try {
            if (usuarioRepositorio.existsById(id)) {
                usuarioRepositorio.deleteById(id);
                return "Usuario con ID " + id + " fué eliminado exitosamente";
            } else {
                return "Usuario con ID " + id + " no pudo ser encontrado";
            }
        } catch (Exception e) {
            return "Error al intentar borrar usuario con ID " + id + ": " + e.getMessage();
        }
    }

    @Override
    public Integer getTotalElements() {
        return Math.toIntExact(usuarioRepositorio.count());
    }

    @Override
    public List<Usuario> myPagination(int pageNumber, int pageSize) {
        return List.of();
    }

    public Page<Usuario> getUsuariosPaginated(int pageNumber, int pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        return usuarioRepositorio.findAll(pageable);
    }
}
