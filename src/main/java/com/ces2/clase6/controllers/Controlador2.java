package com.ces2.clase6.controllers;

import com.ces2.clase6.models.Genero;
import com.ces2.clase6.models.Perfil;
import com.ces2.clase6.models.Usuario;
import com.ces2.clase6.repositories.PerfilRepositorio;
import com.ces2.clase6.repositories.UsuarioRepositorio;
import com.ces2.clase6.services.PerfilServicio;
import com.ces2.clase6.services.UsuarioServicio;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/perfil")
public class Controlador2 {

    private UsuarioServicio usuarioServicio;
    private PerfilServicio perfilServicio;

    List<Genero> genderOptions = List.of(Genero.values());

    String resultado = "";

    public Controlador2(UsuarioServicio usuarioServicio, PerfilServicio perfilServicio){
        this.usuarioServicio = usuarioServicio;
        this.perfilServicio = perfilServicio;
    }

    @GetMapping("/ingresar")
    public ModelAndView ingresarPerfil(@RequestParam int id) {

        ModelAndView modelAndView = new ModelAndView();

        Optional<Usuario> usuarioOptional = usuarioServicio.buscar(id);
        Usuario usuario = usuarioOptional.orElse(new Usuario());

        if(usuario.getNombre() == null){
            resultado = "No se encontró un usuario con id: " + id;
            modelAndView.setViewName("vista1");
            modelAndView.addObject("resultado",resultado);
            modelAndView.addObject("nuevoUsuario", new Usuario());
            modelAndView.addObject("genderOptions", genderOptions);
        } else {

            Optional<Perfil> perfilOptional = perfilServicio.buscarPorUsuarioId(id);
            Perfil perfil = perfilOptional.orElse(new Perfil());

            if (perfil.getId() == 0){
                resultado = "El usuario: " + usuario.getNombre() + " no tiene perfil";
                modelAndView.addObject("botonIngresar",true);
                modelAndView.addObject("editarYeliminar",false);
            } else {
                resultado = "El usuario: " + usuario.getNombre() + " tiene perfil " + perfil.getId();
                modelAndView.addObject("botonIngresar",false);
                modelAndView.addObject("editarYeliminar",true);
            }

            modelAndView.setViewName("vista3");
            modelAndView.addObject("resultado",resultado);
            modelAndView.addObject("usuarioid",id);
            modelAndView.addObject("perfil", perfil);
        }
        return modelAndView;
    }

    @PostMapping("/procesarPerfil")
    public String procesarPerfil(@RequestParam("accion") String accion,
                                 @RequestParam("id") int id,
                                 @RequestParam("usuarioid") int usuarioid,
                                 @Valid @ModelAttribute("perfil") Perfil perfil,
                                 BindingResult perfilBindingResult,
                                 Model model) {

        if (perfilBindingResult.hasErrors()) {
            for (FieldError error : perfilBindingResult.getFieldErrors()) {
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
            return "vista3";
        }

        if(accion.equals("editar")){
            resultado = perfilServicio.actualizar(perfil, id);
        } else if(accion.equals("eliminar")) {
            resultado = perfilServicio.eliminar(usuarioid);
        } else if(accion.equals("ingresar")) {
            Optional<Usuario> usuarioOptional = usuarioServicio.buscar(usuarioid);
            Usuario usuario = usuarioOptional.orElse(new Usuario());
            perfil.setUsuario(usuario); // obligatorio para que tenga el id del usuario
            int idPerfil = perfilServicio.crear(perfil);
            perfil.setId(idPerfil);
            usuario.setPerfil(perfil);
            resultado = "Se ingreso el perfil con id: " + idPerfil + " para "+usuario.getNombre();
        }

        model.addAttribute("botonIngresar",true);
        model.addAttribute("editarYeliminar",false);
        model.addAttribute("resultado",resultado);
        model.addAttribute("usuarioid",usuarioid);
        model.addAttribute("perfil", new Perfil());
        return "vista3";
    }

}
