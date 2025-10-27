package com.ces2.clase6.services;

import com.ces2.clase6.models.Role;
import com.ces2.clase6.models.Usuario;
import com.ces2.clase6.repositories.RoleRepositorio;
import com.ces2.clase6.repositories.UsuarioRepositorio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RoleServicio  implements DAO<Role> {

    private RoleRepositorio roleRepositorio;
    private UsuarioRepositorio usuarioRepositorio;

    public RoleServicio(RoleRepositorio roleRepositorio, UsuarioRepositorio usuarioRepositorio) {
        this.roleRepositorio = roleRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @Override
    public List<Role> list() {
        return roleRepositorio.findAll();
    }

    @Override
    public Integer crear(Role role) {
        Role roleCreado = roleRepositorio.save(role);
        return roleCreado.getId();
    }

    @Override
    public Optional<Role> buscar(Integer id) {
        return roleRepositorio.findById(id);
    }

    @Override
    public String actualizar(Role role, Integer id) {

        String resultado = "";

        Optional<Role> optionalRole = roleRepositorio.findById(id);

        if (optionalRole.isPresent()) {
            Role existingRole = optionalRole.get();
            existingRole.setNombre(role.getNombre());
            Role roleCreado = roleRepositorio.save(existingRole);
            resultado = "Se actualizó el role con id: "+roleCreado.getId();
        } else {
            resultado = "No se encontro el role con id: "+id;
        }
        return resultado;
    }


    public String removeRoleFromUsuario(Integer idUsuario, Integer idRole) {

        String resultado = "";
        Optional<Usuario> optionalusuario = usuarioRepositorio.findById(idUsuario);

        if (optionalusuario.isPresent()) {

            Usuario existingUsuario = optionalusuario.get();
            existingUsuario.getRoles()
                    .removeIf(r -> r.getId().equals(idRole));
            usuarioRepositorio.save(existingUsuario);
            resultado = "Del usuario "+existingUsuario.getNombre()+" se elimino el role con id: " + idRole;
        } else {
            resultado = "No se pudo del usuario eliminar el role con id: " + idRole;
        }
        return resultado;
    }

    @Override
    public String eliminar(Integer id) {

        String resultado = "";
        Optional<Role> optionalRole = roleRepositorio.findById(id);

        if (optionalRole.isPresent()) {
            Role existingRole = optionalRole.get();
            existingRole.getUsuarios()
                    .forEach(usuario -> usuario.getRoles().remove(existingRole));
            roleRepositorio.deleteById(id);
            resultado = "Se elimino el role con id: " + id;
        } else {
            resultado = "No se pudo eliminar el role con id: " + id;
        }
        return resultado;
    }

    @Override
    public Integer getTotalElements() {
        return Math.toIntExact(roleRepositorio.count());
    }

    @Override
    public List<Role> myPagination(int pageNumber, int pageSize) {
        return List.of();
    }

    public Page<Role> getRolesPaginated(int pageNumber, int pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        return roleRepositorio.findAll(pageable);
    }

    public List<String> findAllRoleNames() {
        return roleRepositorio.findAllRoleNames();
    }
}
