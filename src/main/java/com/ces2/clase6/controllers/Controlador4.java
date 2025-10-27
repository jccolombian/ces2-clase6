package com.ces2.clase6.controllers;

import com.ces2.clase6.models.Genero;
import com.ces2.clase6.models.Role;
import com.ces2.clase6.models.Usuario;
import com.ces2.clase6.services.RoleServicio;
import com.ces2.clase6.services.UsuarioServicio;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/role")
public class Controlador4 {

    private UsuarioServicio usuarioServicio;
    private RoleServicio roleServicio;

    String resultado = "";

    public Controlador4(UsuarioServicio usuarioServicio, RoleServicio roleServicio) {
        this.usuarioServicio = usuarioServicio;
        this.roleServicio = roleServicio;
    }

    @GetMapping("/peticion1")
    public String peticion1(@RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "3") int pageSize,
                            Model model){

        int pageIndex = page - 1;
        Page<Role> roles = roleServicio.getRolesPaginated(pageIndex, pageSize);

        model.addAttribute("botonIngresar",true);
        model.addAttribute("editarYeliminar",false);
        model.addAttribute("roles", roles);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", roles.getTotalPages());
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("role", new Role());
        return "vista6";
    }

    @PostMapping("/procesarRole")
    public String procesarRole(@RequestParam(defaultValue = "1") int page,
                               @RequestParam(defaultValue = "3") int pageSize,
                               @RequestParam("accion") String accion,
                               @RequestParam("id") int id,
                               @Valid @ModelAttribute("role") Role role,
                               BindingResult roleBindingResult,
                               Model model) {
        int pageIndex = page - 1;
        Page<Role> roles = roleServicio.getRolesPaginated(pageIndex, pageSize);

        if (roleBindingResult.hasErrors()) {
            for (FieldError error : roleBindingResult.getFieldErrors()) {
                System.out.println("Field: " + error.getField());
                System.out.println("Error message: " + error.getDefaultMessage());
            }
            if(accion.equals("ingresar")){
                model.addAttribute("botonIngresar",true);
                model.addAttribute("editarYeliminar",false);
            } else {
                model.addAttribute("botonIngresar",false);
                model.addAttribute("editarYeliminar",true);
            }

            model.addAttribute("roles", roles);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", roles.getTotalPages());
            model.addAttribute("pageSize", pageSize);
            return "vista6";
        }

        if(accion.equals("editar")){
            List<String> roleNames = roleServicio.findAllRoleNames();

            if (roleNames.contains(role.getNombre())) {
                resultado = "Ya existe el role: " + role.getNombre();
            } else {
                resultado = roleServicio.actualizar(role, id);
            }
        } else if(accion.equals("eliminar")) {
            resultado = roleServicio.eliminar(id);
        } else if(accion.equals("ingresar")) {

            List<String> roleNames = roleServicio.findAllRoleNames();
            System.out.println(role.getNombre());
            if (roleNames.contains(role.getNombre())) {
                resultado = "Ya existe el role: " + role.getNombre();
            } else {
                int idRole = roleServicio.crear(role);
                role.setId(idRole);
                resultado = "Se ingreso el role " + role.getNombre() + " con id: " + idRole;
            }
        }

        roles = roleServicio.getRolesPaginated(pageIndex, pageSize);

        model.addAttribute("roles", roles);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", roles.getTotalPages());
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("botonIngresar",true);
        model.addAttribute("editarYeliminar",false);
        model.addAttribute("resultado",resultado);
        Role roleNuevo = new Role();
        model.addAttribute("role", roleNuevo);
        return "vista6";
    }

    @PostMapping("/buscarRole")
    public String buscarRole(@RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "3") int pageSize,
                             @RequestParam("id") int id,
                             Model model) {
        resultado = "";

        Optional<Role> optionalRole = roleServicio.buscar(id);
        Role role = optionalRole.orElse(new Role());

        if (role.getId() == 0) {
            resultado = " No existe un role con id: " + id;
        } else {
            resultado = " Se encontro un role con id: " + id;
        }

        int pageIndex = page - 1;
        Page<Role> roles = roleServicio.getRolesPaginated(pageIndex, pageSize);

        model.addAttribute("roles", roles);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", roles.getTotalPages());
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("botonIngresar",false);
        model.addAttribute("editarYeliminar",true);
        model.addAttribute("resultado",resultado);
        model.addAttribute("role",role);
        return "vista6";
    }

    @GetMapping("/asignarRole")
    public ModelAndView asignarRole(@RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "3") int pageSize,
                                    @RequestParam("idUsuario") int idUsuario,
                                    Model model) {

        ModelAndView modelAndView = new ModelAndView();

        Optional<Usuario> usuarioOptional = usuarioServicio.buscar(idUsuario);

        if(usuarioOptional.isEmpty()){
            List<Genero> genderOptions = List.of(Genero.values());
            resultado = "No se encontró un usuario con id: " + idUsuario;
            modelAndView.setViewName("vista1");
            modelAndView.addObject("resultado",resultado);
            modelAndView.addObject("nuevoUsuario", new Usuario());
            modelAndView.addObject("genderOptions", genderOptions);
        } else {
            int pageIndex = page - 1;
            Page<Role> roles = roleServicio.getRolesPaginated(pageIndex, pageSize);
            Usuario usuario = usuarioOptional.get();
            Set<Role> rolesUsuario = usuario.getRoles();

            modelAndView.setViewName("vista7");
            modelAndView.addObject("rolesUsuario", new ArrayList<>(rolesUsuario));
            modelAndView.addObject("roles", roles);
            modelAndView.addObject("currentPage", page);
            modelAndView.addObject("totalPages", roles.getTotalPages());
            modelAndView.addObject("pageSize", pageSize);
            modelAndView.addObject("idUsuario", idUsuario);
            modelAndView.addObject("nombreUsuario", usuario.getNombre());
        }
        return modelAndView;
    }

    @PostMapping("/agregarRole")
    public String agregarRole(@RequestParam(defaultValue = "1") int page,
                              @RequestParam(defaultValue = "3") int pageSize,
                              @RequestParam("idUsuario") int idUsuario,
                              @RequestParam("idRole") int idRole,
                              Model model) {

        List<Role> rolesUsuario = new ArrayList<>();
        Optional<Usuario> usuarioOptional = usuarioServicio.buscar(idUsuario);
        Usuario usuario = new Usuario();

        if (usuarioOptional.isPresent()) {
            usuario = usuarioOptional.get();
            List<Integer> roleIds = usuario.getRoles().stream()
                    .map(Role::getId)
                    .toList();

            if (roleIds.contains(idRole)) {
                resultado = "El usuario con id: "+idUsuario+" ya tiene el role con id: "+idRole;
            } else {
                Optional<Role> optionalRole = roleServicio.buscar(idRole);

                if (optionalRole.isPresent()) {

                    Role role = optionalRole.get();
                    usuario.getRoles().add(role);
                    usuarioServicio.crear(usuario);

                    rolesUsuario = new ArrayList<>(usuario.getRoles());

                    resultado = "El usuario con id: "+idUsuario+" tiene un NUEVO role con id: "+idRole;
                } else {
                    resultado = "No existe un role con Id: "+idRole;
                }
            }
        } else {
            resultado = "No existe un usuario co ID: "+idUsuario;
        }

        int pageIndex = page - 1;
        Page<Role> roles = roleServicio.getRolesPaginated(pageIndex, pageSize);

        model.addAttribute("resultado", resultado);
        model.addAttribute("idUsuario", idUsuario);
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("rolesUsuario", rolesUsuario);
        model.addAttribute("roles", roles);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", roles.getTotalPages());
        model.addAttribute("pageSize", pageSize);
        return "vista7";
    }

    @PostMapping("/eliminarRole")
    public String eliminarRole(@RequestParam(defaultValue = "1") int page,
                               @RequestParam(defaultValue = "3") int pageSize,
                               @RequestParam("idUsuario") int idUsuario,
                               @RequestParam("idRole") int idRole,
                               Model model) {

        List<Role> rolesUsuario = new ArrayList<>();

        Optional<Usuario> usuarioOptional = usuarioServicio.buscar(idUsuario);
        Usuario usuario = new Usuario();

        if (usuarioOptional.isPresent()) {
            usuario = usuarioOptional.get();
            List<Integer> roleIds = usuario.getRoles().stream()
                    .map(Role::getId)
                    .toList();

            if (roleIds.contains(idRole)) {
                resultado = roleServicio.removeRoleFromUsuario(idUsuario, idRole);
            } else {
                resultado = "No se puede eliminar, El usuario con id: "+idUsuario+" NO tiene el role con id: "+idRole;
            }
            rolesUsuario = new ArrayList<>(usuario.getRoles());
        } else {
            resultado = "No existe un usuario co ID: "+idUsuario;
        }

        int pageIndex = page - 1;
        Page<Role> roles = roleServicio.getRolesPaginated(pageIndex, pageSize);

        model.addAttribute("resultado", resultado);
        model.addAttribute("idUsuario", idUsuario);
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("rolesUsuario", rolesUsuario);
        model.addAttribute("roles", roles);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", roles.getTotalPages());
        model.addAttribute("pageSize", pageSize);
        return "vista7";
    }

}

