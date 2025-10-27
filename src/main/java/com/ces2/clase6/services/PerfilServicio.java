package com.ces2.clase6.services;

import com.ces2.clase6.models.Perfil;
import com.ces2.clase6.repositories.PerfilRepositorio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
@Service
public class PerfilServicio  implements DAO<Perfil>{

    private PerfilRepositorio perfilRepositorio;

    public PerfilServicio(PerfilRepositorio perfilRepositorio) {
        this.perfilRepositorio = perfilRepositorio;
    }

    @Override
    public List<Perfil> list() {
        return perfilRepositorio.findAll();
    }

    @Override
    public Integer crear(Perfil perfil) {
        Perfil perfilCreado = perfilRepositorio.save(perfil);
        return perfilCreado.getId();
    }

    @Override
    public Optional<Perfil> buscar(Integer id) {
        return perfilRepositorio.findById(id);
    }

    @Override
    public String actualizar(Perfil perfil, Integer id) {

        String resultado = "";

        Optional<Perfil> optionalPerfil = perfilRepositorio.findById(id);

        if (optionalPerfil.isPresent()) {
            Perfil existingPerfil = optionalPerfil.get();
            existingPerfil.setBio(perfil.getBio());
            existingPerfil.setImagen(perfil.getImagen());
            Perfil perfilCreado = perfilRepositorio.save(existingPerfil);
            resultado = "Se actualizó el perfil con id: "+perfilCreado.getId();
        } else {
            resultado = "No se encontro el perfil con id: "+id;
        }
        return resultado;
    }

    @Transactional
    @Override
    public String eliminar(Integer id) {

        String resultado = "";

        Optional<Perfil> optionalPerfil = perfilRepositorio.buscarPorUsuario(id);

        if (optionalPerfil.isPresent()) {
            Perfil perfil = optionalPerfil.get();
            int idPerfil = perfil.getId();
            perfilRepositorio.deletePerfilByIdAndUsuarioId(idPerfil,id);
            resultado = "Se eliminó el perfil del Usuario con ID " + id;
        } else {
            resultado = "No se puedo eliminar el perfil del Usuario con ID " + id;
        }
        return resultado;
    }

    @Override
    public Integer getTotalElements() {
        return Math.toIntExact(perfilRepositorio.count());
    }

    @Override
    public List<Perfil> myPagination(int pageNumber, int pageSize) {
        return List.of();
    }

    public Page<Perfil> getUsuariosPaginated(int pageNumber, int pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        return perfilRepositorio.findAll(pageable);
    }

    public Optional<Perfil> buscarPorUsuarioId(Integer usuarioId){
        return perfilRepositorio.buscarPorUsuario(usuarioId);
    }

}
