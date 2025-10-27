package com.ces2.clase6.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name="comentario", schema = "clase6")
public class Comentario implements Serializable {

    @Id
    @GeneratedValue(
            strategy=GenerationType.SEQUENCE,
            generator="generador_comentario"
    )
    @SequenceGenerator(
            name = "generador_comentario",
            sequenceName="secuencia_comentario",
            allocationSize=1
    )
    @NotNull(message = "Id es obligatorio")
    @Min(value = 0, message = "Valor debe ser positivo")
    private Integer id = 0;

    @Column(name="titulo", nullable=false,  unique=false)
    @NotBlank(message = "Titulo es obligatorio")
    @Size(min = 20, max = 200, message = "Titulo de 20-200 letras")
    private String titulo;

    @Column(name="contenido", nullable=false,  unique=false)
    @NotBlank(message = "Contenido es obligatorio")
    @Size(min = 20, max = 200, message = "Contenido de 20-200 letras")
    private String contenido;

    @Column(name="fecha", nullable=false,  unique=false)
    @NotNull(message = "Fecha obligatoria")
    @FutureOrPresent(message = "Fecha debe ser hoy o en el futuro")
    private LocalDate fecha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuarioid", nullable = false)
    private Usuario usuario;

}
