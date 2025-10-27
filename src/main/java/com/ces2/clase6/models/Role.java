package com.ces2.clase6.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name="role", schema = "clase6",
        uniqueConstraints = {
                @UniqueConstraint(
                        name="nombre_unico",
                        columnNames = "nombre"
                )
        })
public class Role implements Serializable {

    @Id
    @GeneratedValue(
            strategy=GenerationType.SEQUENCE,
            generator="generador_role"
    )
    @SequenceGenerator(
            name = "generador_role",
            sequenceName="secuencia_role",
            allocationSize=1
    )
    @NotNull(message = "Id es obligatorio")
    @Min(value = 0, message = "Valor debe ser positivo")
    private Integer id = 0;

    @Column(name="nombre", nullable=false,  unique=true)
    @NotBlank(message = "Nombre es obligatorio")
    @Size(min = 4, max = 80, message = "Nombre de 4-80 letras")
    private String nombre;

    @ManyToMany(mappedBy = "roles")
    private Set<Usuario> usuarios = new HashSet<>();

}
