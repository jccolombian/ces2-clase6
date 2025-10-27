package com.ces2.clase6.controllers;

import com.ces2.clase6.models.Comentario;
import com.ces2.clase6.models.Genero;
import com.ces2.clase6.models.Usuario;
import com.ces2.clase6.repositories.ComentarioRepositorio;
import com.ces2.clase6.services.ComentarioServicio;
import com.ces2.clase6.services.UsuarioServicio;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/comentario")
public class Controlador3 {

    private UsuarioServicio usuarioServicio;
    private ComentarioServicio comentarioServicio;

    List<Genero> genderOptions = List.of(Genero.values());

    String resultado = "";

    public Controlador3(UsuarioServicio usuarioServicio, ComentarioServicio comentarioServicio){
        this.usuarioServicio = usuarioServicio;
        this.comentarioServicio = comentarioServicio;
    }

    @GetMapping("/ingresar")
    public ModelAndView ingresarComentario(@RequestParam int id) {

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

            Integer comentarios = comentarioServicio.getTotalComentariosByUsuarioId(id);

            if (comentarios == 0) {
                resultado = "El usuario con id: " + id + " no ha ingresado comentarios";
            } else {
                resultado = "El usuario con id: " + id + " tiene " + comentarios +" comentarios";
            }

            Comentario comentario = new Comentario();
            comentario.setUsuario(usuario);

            modelAndView.setViewName("vista4");
            modelAndView.addObject("botonIngresar",true);
            modelAndView.addObject("editarYeliminar",false);
            modelAndView.addObject("resultado",resultado);
            modelAndView.addObject("comentario",comentario);
            modelAndView.addObject("usuarioId",id);
        }
        return modelAndView;
    }

    @PostMapping("/procesarComentario")
    public String procesarComentario(@RequestParam("accion") String accion,
                                     @RequestParam("id") int id,
                                     @RequestParam("usuarioId") int usuarioId,
                                     @Valid @ModelAttribute("comentario") Comentario comentario,
                                     BindingResult comentarioBindingResult,
                                     Model model) {

        if (comentarioBindingResult.hasErrors()) {
            for (FieldError error : comentarioBindingResult.getFieldErrors()) {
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
            Integer comentarios = comentarioServicio.getTotalComentariosByUsuarioId(usuarioId);

            if (comentarios == 0) {
                resultado = "El usuario con id: " + usuarioId + " no ha ingresado comentarios";
            } else {
                resultado = "El usuario con id: " + usuarioId + " tiene " + comentarios +" comentarios";
            }
            model.addAttribute("resultado",resultado);
            model.addAttribute("usuarioId",usuarioId);
            return "vista4";
        }

        if(accion.equals("editar")){
            resultado = comentarioServicio.actualizar(comentario, comentario.getId());
        } else if(accion.equals("eliminar")) {
            resultado = comentarioServicio.eliminar(usuarioId);
        } else if(accion.equals("ingresar")) {

            Optional<Usuario> usuarioOptional = usuarioServicio.buscar(usuarioId);
            Usuario usuario = usuarioOptional.orElse(new Usuario());

            comentario.setUsuario(usuario);

            int idComentario = comentarioServicio.crear(comentario);
            comentario.setId(idComentario);

            resultado = "Se ingreso un comentario con id: " + idComentario;
        }

        model.addAttribute("botonIngresar",true);
        model.addAttribute("editarYeliminar",false);
        model.addAttribute("resultado",resultado);
        model.addAttribute("usuarioId",usuarioId);
        Optional<Usuario> usuarioOptional = usuarioServicio.buscar(usuarioId);
        Usuario usuario = usuarioOptional.orElse(new Usuario());
        Comentario comentarioNuevo = new Comentario();
        comentarioNuevo.setUsuario(usuario);
        model.addAttribute("comentario", comentarioNuevo);
        return "vista4";
    }

    @GetMapping("/verComentarios")
    public String verComentarios(@RequestParam(defaultValue = "1") int page,
                                 @RequestParam(defaultValue = "3") int pageSize,
                                 @RequestParam("usuarioId") int usuarioId,
                                 Model model) {

        int pageIndex = page - 1;

        Page<Comentario> comentarios = comentarioServicio.paginateByUsuarioId(usuarioId, pageIndex, pageSize);

        model.addAttribute("comentarios", comentarios);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", comentarios.getTotalPages());
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("usuarioId", usuarioId);
        return "vista5";
    }

    @GetMapping("/buscarComentario")
    public String buscarComentario(@RequestParam("usuarioId") int usuarioId,
                                   @RequestParam("id") int id,
                                   Model model) {

        Optional<Comentario> optionalcomentario = comentarioServicio.findComentarioByIdAndUsuarioId(id, usuarioId);
        Comentario comentario = optionalcomentario.orElse(new Comentario());

        if (comentario.getId() == 0) {
            resultado = "El usuario con id: " + usuarioId + " no tiene un comentario con id: " + id;
        } else {
            resultado = "El usuario con id: " + usuarioId + " tiene un comentario con id: " + id;
        }
        model.addAttribute("botonIngresar",false);
        model.addAttribute("editarYeliminar",true);
        model.addAttribute("resultado",resultado);
        model.addAttribute("comentario",comentario);
        model.addAttribute("usuarioId",usuarioId);
        return "vista4";
    }

}
