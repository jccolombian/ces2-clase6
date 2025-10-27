package com.ces2.clase6.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name="usuario", schema = "clase6",
        uniqueConstraints = {
        @UniqueConstraint(
                name="email_unico",
                columnNames = "email"
        )
        })
public class Usuario implements Serializable {
    @Id
    @GeneratedValue(
            strategy=GenerationType.SEQUENCE,
            generator="generador_usuario"
            )
    @SequenceGenerator(
            name = "generador_usuario",
            sequenceName="secuencia_usuario",
            allocationSize=1
            )
    @NotNull(message = "Id es obligatorio")
    @Min(value = 0, message = "Valor debe ser positivo")
    private Integer id = 0;

    @Column(name="nombre", nullable=false,  unique=false)
    @NotBlank(message = "Nombre es obligatorio")
    @Size(min = 4, max = 80, message = "Nombre de 4-80 letras")
    private String nombre;

    @Column(name="email", nullable=false,  unique=true)
    @NotBlank(message = "Email es obligatorio")
    @Size(min = 12, max = 100, message = "Email de 12-100 letras")
    @Email(message = "Email debe ser válido")
    private String email;

    @Column(name="genero", nullable=false,  unique=false)
    @NotNull(message = "Genero es obligatorio")
    private Genero genero;

    @Column(name="ciudad", nullable=false,  unique=false)
    @NotBlank(message = "Ciudad es obligatoria")
    @Size(min = 4, max = 100, message = "Ciudad de 4-100 letras")
    private String ciudad;

    @OneToOne(mappedBy="usuario", cascade=CascadeType.ALL, orphanRemoval=true, fetch=FetchType.LAZY)
    private Perfil perfil;

    @OneToMany(mappedBy="usuario", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<Comentario> comentarios;

    @ManyToMany
    @JoinTable(
            name="usuario_role",
            joinColumns = @JoinColumn(name="usuario_id"),
            inverseJoinColumns = @JoinColumn(name="role_id")
    )
    private Set<Role> roles = new HashSet<>();
}
