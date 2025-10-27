package com.ces2.clase6.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.io.Serializable;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name="perfil", schema = "clase6")
public class Perfil implements Serializable {
    @Id
    @GeneratedValue(
            strategy=GenerationType.SEQUENCE,
            generator="generador_perfil"
    )
    @SequenceGenerator(
            name = "generador_perfil",
            sequenceName="secuencia_perfil",
            allocationSize=1
    )
    @NotNull(message = "Id es obligatorio")
    @Min(value = 0, message = "Valor debe ser positivo")
    private Integer id = 0;

    @Column(name="bio", nullable=false,  unique=false)
    @NotBlank(message = "Biografía es obligatoria")
    @Size(min = 20, max = 200, message = "Biografía de 20-200 letras")
    private String bio;

    @Column(name="imagen", nullable=false,  unique=false)
    @NotBlank(message = "Link es obligatorio")
    @Size(min = 10, max = 120, message = "Link de 10-120 letras")
    private String imagen;

    // eliminar el campo usuarioid ya que quedaría duplicado

    // Puede acceder al usuarioid a través de perfil.getUsuario().getId() si es necesario

    // @JoinColumn ya maneja la asignación de clave externa

    @OneToOne
    @JoinColumn(name="usuarioid", referencedColumnName="id")
    private Usuario usuario;

}
