package com.ces2.clase6.controllers;

import com.ces2.clase6.models.Genero;
import com.ces2.clase6.models.Usuario;
import com.ces2.clase6.repositories.UsuarioRepositorio;
import com.ces2.clase6.services.UsuarioServicio;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
public class Controlador1 {

    private UsuarioServicio usuarioServicio;

    List<Genero> genderOptions = List.of(Genero.values());

    String resultado = "";

    public Controlador1(UsuarioServicio usuarioServicio){

        this.usuarioServicio = usuarioServicio;
    }

    @GetMapping("/peticion1")
    public String peticion1(Model model){
        resultado = "";
        model.addAttribute("botonIngresar",true);
        model.addAttribute("editarYeliminar",false);
        model.addAttribute("resultado",resultado);
        model.addAttribute("nuevoUsuario", new Usuario());
        model.addAttribute("genderOptions", genderOptions);
        return "vista1";
    }

    @PostMapping("/buscarUsuario")
    public String buscarUsuario(@RequestParam String id,
                                Model model){

        Optional<Usuario> usuarioOptional = usuarioServicio.buscar(Integer.valueOf(id));
        Usuario usuario = usuarioOptional.orElse(new Usuario());

        if(usuario.getNombre() == null){
            resultado = "No se encontró un usuario con id: " + id;
        } else {
            resultado = "Se encontró un usuario con nombre: " + usuario.getNombre();
        }
        model.addAttribute("botonIngresar",false);
        model.addAttribute("editarYeliminar",true);
        model.addAttribute("resultado",resultado);
        model.addAttribute("nuevoUsuario", usuario);
        model.addAttribute("genderOptions", genderOptions);
        return "vista1";
    }

    @PostMapping("/procesarUsuario")
    public String procesarUsuario(@RequestParam("accion") String accion,
                                  @RequestParam("id") String id,
                                  @Valid @ModelAttribute("nuevoUsuario") Usuario usuario,
                                  BindingResult usuarioBindingResult,
                                  Model model) {

        if (usuarioBindingResult.hasErrors()) {
            for (FieldError error : usuarioBindingResult.getFieldErrors()) {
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
            model.addAttribute("genderOptions", genderOptions);
            return "vista1";
        }

        if(accion.equals("editar")){
            resultado = usuarioServicio.actualizar(usuario, usuario.getId());
        } else if(accion.equals("eliminar")) {
            usuario.setId(Integer.parseInt(id));
            resultado = usuarioServicio.eliminar(usuario.getId());
        } else if(accion.equals("ingresar")) {
            int idUsuario = usuarioServicio.crear(usuario);
            usuario.setId(idUsuario);
            resultado = "Se ingreso un usuario con id: " + idUsuario;
        }

        model.addAttribute("botonIngresar",true);
        model.addAttribute("editarYeliminar",false);
        model.addAttribute("resultado",resultado);
        model.addAttribute("nuevoUsuario", new Usuario());
        model.addAttribute("genderOptions", genderOptions);
        return "vista1";
    }

    @GetMapping("/users")
    public String getUsers(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "3") int pageSize,
                           Model model) {

        int pageIndex = page - 1;

        Page<Usuario> users = usuarioServicio.getUsuariosPaginated(pageIndex, pageSize);

        model.addAttribute("users", users);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", users.getTotalPages());
        model.addAttribute("pageSize", pageSize);
        return "vista2";
    }

}
